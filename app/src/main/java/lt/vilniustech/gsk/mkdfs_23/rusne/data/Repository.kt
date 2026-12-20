package lt.vilniustech.gsk.mkdfs_23.rusne.data

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "vizitine")

class Repository(context: Context) {
    private val context = context.applicationContext
    private val mediaDir = File(this.context.filesDir, "media")

    private object Keys {
        val CV = stringPreferencesKey("cv_entries")
        val PROJECTS = stringPreferencesKey("projects")
        val PHOTO = stringPreferencesKey("profile_photo")
    }

    val userCv: Flow<List<CvEntry>> = context.dataStore.data.map { decodeCv(it[Keys.CV]) }

    val userProjects: Flow<List<Project>> = context.dataStore.data.map { decodeProjects(it[Keys.PROJECTS]) }

    val profilePhoto: Flow<String?> = context.dataStore.data.map { it[Keys.PHOTO] }

    suspend fun getCv(id: String): CvEntry? = userCv.first().firstOrNull { it.id == id }

    suspend fun getProject(id: String): Project? = userProjects.first().firstOrNull { it.id == id }

    suspend fun saveCv(entry: CvEntry) = updateCv { list -> list.upsert(entry) { it.id } }

    suspend fun deleteCv(id: String) = updateCv { list -> list.filterNot { it.id == id } }

    suspend fun saveProject(project: Project) {
        val old = getProject(project.id)
        updateProjects { list -> list.upsert(project) { it.id } }
        old?.let { deleteMedia(it.mediaUris() - project.mediaUris().toSet()) }
    }

    suspend fun deleteProject(id: String) {
        val old = getProject(id)
        updateProjects { list -> list.filterNot { it.id == id } }
        old?.let { deleteMedia(it.mediaUris()) }
    }

    suspend fun setProfilePhoto(fileName: String?) {
        context.dataStore.edit {
            if (fileName == null) it.remove(Keys.PHOTO) else it[Keys.PHOTO] = fileName
        }
    }

    suspend fun importMedia(source: Uri, type: MediaType): String = withContext(Dispatchers.IO) {
        mediaDir.mkdirs()
        val ext = if (type == MediaType.VIDEO) "mp4" else "jpg"
        val file = File(mediaDir, "${UUID.randomUUID()}.$ext")
        context.contentResolver.openInputStream(source)!!.use { input ->
            file.outputStream().use { input.copyTo(it) }
        }
        Uri.fromFile(file).toString()
    }

    fun deleteMedia(uris: Collection<String>) {
        uris.forEach { uri ->
            val path = uri.toUri().takeIf { it.scheme == "file" }?.path ?: return@forEach
            val file = File(path)
            if (file.parentFile == mediaDir) file.delete()
        }
    }

    private fun Project.mediaUris(): List<String> =
        listOf(cover, video) + gallery.flatMap { s -> s.items.map { it.uri } }

    private fun <T> List<T>.upsert(item: T, id: (T) -> String): List<T> =
        if (any { id(it) == id(item) }) map { if (id(it) == id(item)) item else it } else this + item

    private suspend fun updateCv(change: (List<CvEntry>) -> List<CvEntry>) {
        context.dataStore.edit { it[Keys.CV] = encodeCv(change(decodeCv(it[Keys.CV]))) }
    }

    private suspend fun updateProjects(change: (List<Project>) -> List<Project>) {
        context.dataStore.edit { it[Keys.PROJECTS] = encodeProjects(change(decodeProjects(it[Keys.PROJECTS]))) }
    }

    private fun encodeCv(list: List<CvEntry>): String = JSONArray().apply {
        list.forEach { e ->
            put(
                JSONObject()
                    .put("id", e.id)
                    .put("section", e.section.name)
                    .put("title", e.title.raw)
                    .put("subtitle", e.subtitle.raw)
                    .put("period", e.period.raw)
                    .put("description", e.description.raw)
            )
        }
    }.toString()

    private fun decodeCv(json: String?): List<CvEntry> {
        if (json.isNullOrBlank()) return emptyList()
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            CvEntry(
                id = o.getString("id"),
                section = runCatching { CvSection.valueOf(o.getString("section")) }
                    .getOrDefault(CvSection.EXPERIENCE),
                title = o.optString("title").asUiText(),
                subtitle = o.optString("subtitle").asUiText(),
                period = o.optString("period").asUiText(),
                description = o.optString("description").asUiText(),
                userAdded = true,
            )
        }
    }

    private fun encodeProjects(list: List<Project>): String = JSONArray().apply {
        list.forEach { p ->
            val gallery = JSONArray()
            p.gallery.forEach { section ->
                val items = JSONArray()
                section.items.forEach { m -> items.put(JSONObject().put("uri", m.uri).put("type", m.type.name)) }
                gallery.put(JSONObject().put("title", section.title.raw).put("items", items))
            }
            put(
                JSONObject()
                    .put("id", p.id)
                    .put("title", p.title.raw)
                    .put("shortDesc", p.shortDesc.raw)
                    .put("fullDesc", p.fullDesc.raw)
                    .put("genre", p.genre.raw)
                    .put("year", p.year)
                    .put("levels", p.levels)
                    .put("cover", p.cover)
                    .put("video", p.video)
                    .put("gallery", gallery)
            )
        }
    }.toString()

    private fun decodeProjects(json: String?): List<Project> {
        if (json.isNullOrBlank()) return emptyList()
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val galleryJson = o.optJSONArray("gallery") ?: JSONArray()
            val gallery = List(galleryJson.length()) { g ->
                val s = galleryJson.getJSONObject(g)
                val items = s.optJSONArray("items") ?: JSONArray()
                GallerySection(
                    title = s.optString("title").asUiText(),
                    items = List(items.length()) { k ->
                        val m = items.getJSONObject(k)
                        Media(
                            m.getString("uri"),
                            runCatching { MediaType.valueOf(m.getString("type")) }.getOrDefault(MediaType.IMAGE),
                        )
                    },
                )
            }
            val fullDesc = o.optString("fullDesc", o.optString("description"))
            Project(
                id = o.getString("id"),
                title = o.optString("title").asUiText(),
                shortDesc = o.optString("shortDesc", fullDesc).asUiText(),
                fullDesc = fullDesc.asUiText(),
                genre = o.optString("genre").asUiText(),
                year = o.optString("year"),
                levels = o.optString("levels"),
                cover = o.optString("cover", o.optString("coverUrl")),
                video = o.optString("video"),
                gallery = gallery,
                userAdded = true,
            )
        }
    }
}
