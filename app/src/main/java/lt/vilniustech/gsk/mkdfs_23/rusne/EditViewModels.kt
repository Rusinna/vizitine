package lt.vilniustech.gsk.mkdfs_23.rusne

import android.app.Application
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvEntry
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvSection
import lt.vilniustech.gsk.mkdfs_23.rusne.data.GallerySection
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Media
import lt.vilniustech.gsk.mkdfs_23.rusne.data.MediaType
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Project
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Repository
import lt.vilniustech.gsk.mkdfs_23.rusne.data.asUiText
import java.util.UUID

private fun SavedStateHandle.editId(): String? = get<String>("id")?.takeIf { it != "new" }

class CvEditViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {
    private val repo = Repository(app)
    private val editId = savedState.editId()
    val isNew = editId == null

    var section by mutableStateOf(
        runCatching { CvSection.valueOf(savedState.get<String>("section").orEmpty()) }
            .getOrDefault(CvSection.EXPERIENCE)
    )
        private set
    var title by mutableStateOf("")
    var subtitle by mutableStateOf("")
    var from by mutableStateOf("")
    var to by mutableStateOf("")
    var level by mutableStateOf("")
    var description by mutableStateOf("")

    init {
        if (editId != null) viewModelScope.launch {
            repo.getCv(editId)?.let { e ->
                section = e.section
                title = e.title.raw
                subtitle = e.subtitle.raw
                description = e.description.raw
                if (e.section == CvSection.SKILLS) {
                    level = e.period.raw
                } else {
                    val parts = e.period.raw.split("–").map { it.trim() }
                    from = parts.getOrElse(0) { "" }
                    to = parts.getOrElse(1) { "" }
                }
            }
        }
    }

    private fun period(present: String): String {
        val f = from.trim()
        val t = to.trim()
        return when {
            f.isBlank() -> t
            t.isBlank() -> "$f – $present"
            f == t -> f
            else -> "$f – $t"
        }
    }

    fun save(present: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.saveCv(
                CvEntry(
                    id = editId ?: UUID.randomUUID().toString(),
                    section = section,
                    title = title.trim().asUiText(),
                    subtitle = subtitle.trim().asUiText(),
                    period = when (section) {
                        CvSection.SKILLS -> level.trim()
                        CvSection.LANGUAGES -> ""
                        else -> period(present)
                    }.asUiText(),
                    description = description.trim().asUiText(),
                    userAdded = true,
                )
            )
            onDone()
        }
    }
}

data class GalleryDraft(val key: String = UUID.randomUUID().toString(), val media: Media, val caption: String = "")

class ProjectEditViewModel(app: Application, savedState: SavedStateHandle) : AndroidViewModel(app) {
    private val repo = Repository(app)
    private val editId = savedState.editId()
    val isNew = editId == null

    var title by mutableStateOf("")
    var genre by mutableStateOf("")
    var year by mutableStateOf("")
    var levels by mutableStateOf("")
    var shortDesc by mutableStateOf("")
    var fullDesc by mutableStateOf("")
    var cover by mutableStateOf("")
    var video by mutableStateOf("")
    val gallery = mutableStateListOf<GalleryDraft>()

    var importing by mutableIntStateOf(0)
        private set

    private val importedHere = mutableListOf<String>()
    private var saved = false

    init {
        if (editId != null) viewModelScope.launch {
            repo.getProject(editId)?.let { p ->
                title = p.title.raw
                genre = p.genre.raw
                year = p.year
                levels = p.levels
                shortDesc = p.shortDesc.raw
                fullDesc = p.fullDesc.raw
                cover = p.cover
                video = p.video
                gallery.addAll(p.gallery.flatMap { s -> s.items.map { GalleryDraft(media = it, caption = s.title.raw) } })
            }
        }
    }

    fun importCover(uri: Uri) = import(uri, MediaType.IMAGE) { cover = it }

    fun importVideo(uri: Uri) = import(uri, MediaType.VIDEO) { video = it }

    fun importGallery(uri: Uri, type: MediaType) = import(uri, type) { copied ->
        gallery.add(GalleryDraft(media = Media(copied, type)))
    }

    fun addGalleryUrl(url: String, type: MediaType) {
        gallery.add(GalleryDraft(media = Media(url.trim(), type)))
    }

    fun setCaption(index: Int, caption: String) {
        gallery[index] = gallery[index].copy(caption = caption)
    }

    fun move(index: Int, by: Int) {
        val target = index + by
        if (target !in gallery.indices) return
        val item = gallery.removeAt(index)
        gallery.add(target, item)
    }

    fun removeGallery(index: Int) {
        gallery.removeAt(index)
    }

    private fun import(uri: Uri, type: MediaType, onCopied: (String) -> Unit) {
        importing++
        viewModelScope.launch {
            try {
                val copied = repo.importMedia(uri, type)
                importedHere += copied
                onCopied(copied)
            } catch (e: Exception) {
                Log.w("ProjectEdit", "Nepavyko nukopijuoti $uri", e)
                Toast.makeText(getApplication(), R.string.import_failed, Toast.LENGTH_SHORT).show()
            } finally {
                importing--
            }
        }
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.saveProject(
                Project(
                    id = editId ?: UUID.randomUUID().toString(),
                    title = title.trim().asUiText(),
                    shortDesc = shortDesc.trim().ifBlank { fullDesc.trim() }.asUiText(),
                    fullDesc = fullDesc.trim().asUiText(),
                    genre = genre.trim().asUiText(),
                    year = year.trim(),
                    levels = levels.trim(),
                    cover = cover.trim(),
                    video = video.trim(),
                    gallery = gallery.map { GallerySection(it.caption.trim().asUiText(), listOf(it.media)) },
                    userAdded = true,
                )
            )
            saved = true
            val used = (listOf(cover, video) + gallery.map { it.media.uri }).toSet()
            repo.deleteMedia(importedHere.filterNot { it in used })
            onDone()
        }
    }

    override fun onCleared() {
        if (!saved) repo.deleteMedia(importedHere)
    }
}
