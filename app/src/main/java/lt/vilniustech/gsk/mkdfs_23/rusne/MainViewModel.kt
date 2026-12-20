package lt.vilniustech.gsk.mkdfs_23.rusne

import android.app.Application
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.FileProvider
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvEntry
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Project
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Repository
import java.io.File
import java.util.Locale

class MainViewModel(
    app: Application,
    private val savedState: SavedStateHandle,
) : AndroidViewModel(app) {
    private val repo = Repository(app)
    private val photoDir = File(app.filesDir, "photos")

    val cv: StateFlow<List<CvEntry>> = repo.userCv
        .map { DefaultContent.cv + it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DefaultContent.cv)

    val projects: StateFlow<List<Project>> = repo.userProjects
        .map { DefaultContent.projects + it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DefaultContent.projects)

    val profilePhoto: StateFlow<File?> = repo.profilePhoto
        .map { name -> name?.let { File(photoDir, it) }?.takeIf { it.exists() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun deleteCv(id: String) {
        viewModelScope.launch { repo.deleteCv(id) }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch { repo.deleteProject(id) }
    }

    fun createPhotoUri(): Uri {
        photoDir.mkdirs()
        val file = File(photoDir, "profile_${System.currentTimeMillis()}.jpg")
        savedState[KEY_PENDING_PHOTO] = file.name
        val app = getApplication<Application>()
        return FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
    }

    fun onPhotoResult(success: Boolean) {
        val pending = savedState.get<String>(KEY_PENDING_PHOTO) ?: return
        savedState.remove<String>(KEY_PENDING_PHOTO)
        val file = File(photoDir, pending)
        if (!success || !file.exists() || file.length() == 0L) {
            file.delete()
            return
        }
        viewModelScope.launch { replaceProfilePhoto(pending) }
    }

    fun setProfilePhotoFromGallery(source: Uri) {
        viewModelScope.launch {
            val name = "profile_${System.currentTimeMillis()}.jpg"
            val copied = withContext(Dispatchers.IO) {
                runCatching {
                    photoDir.mkdirs()
                    val file = File(photoDir, name)
                    getApplication<Application>().contentResolver.openInputStream(source)!!.use { input ->
                        file.outputStream().use { input.copyTo(it) }
                    }
                    file.length() > 0
                }.getOrDefault(false)
            }
            if (copied) replaceProfilePhoto(name) else File(photoDir, name).delete()
        }
    }

    private suspend fun replaceProfilePhoto(name: String) {
        val old = repo.profilePhoto.first()
        repo.setProfilePhoto(name)
        if (old != null && old != name) File(photoDir, old).delete()
    }

    fun resetProfilePhoto() {
        viewModelScope.launch {
            val old = repo.profilePhoto.first()
            repo.setProfilePhoto(null)
            old?.let { File(photoDir, it).delete() }
        }
    }

    fun toggleLanguage() {
        val current = AppCompatDelegate.getApplicationLocales()
            .takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
        val next = if (current.language == "lt") "en" else "lt"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }

    private companion object {
        const val KEY_PENDING_PHOTO = "pending_photo"
    }
}
