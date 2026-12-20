package lt.vilniustech.gsk.mkdfs_23.rusne.data

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import lt.vilniustech.gsk.mkdfs_23.rusne.R

sealed interface UiText {
    data class Res(@param:StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
    data class Raw(val value: String) : UiText

    val raw: String get() = (this as? Raw)?.value.orEmpty()
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Res -> stringResource(id, *args.toTypedArray())
    is UiText.Raw -> value
}

fun String.asUiText(): UiText = UiText.Raw(this)

enum class CvSection(@param:StringRes val titleRes: Int) {
    EDUCATION(R.string.cv_education),
    EXPERIENCE(R.string.cv_experience),
    SKILLS(R.string.cv_skills),
    LANGUAGES(R.string.cv_languages),
}

data class CvEntry(
    val id: String,
    val section: CvSection,
    val title: UiText,
    val subtitle: UiText = UiText.Raw(""),
    val period: UiText = UiText.Raw(""),
    val description: UiText = UiText.Raw(""),
    val userAdded: Boolean = false,
)

enum class MediaType { IMAGE, VIDEO }

data class Media(val uri: String, val type: MediaType)

// Portfolio skiltys: žaidimai, web projektai ir programėlės (kaip svetainėje)
enum class ProjectCategory(@param:StringRes val titleRes: Int) {
    GAME(R.string.portfolio_games),
    WEB(R.string.portfolio_web),
    APP(R.string.portfolio_apps),
}

data class GallerySection(val title: UiText, val items: List<Media>)

data class Project(
    val id: String,
    val title: UiText,
    val shortDesc: UiText,
    val fullDesc: UiText,
    val genre: UiText,
    val year: String,
    val levels: String = "",
    val titleImage: String = "",
    val titleImageHeight: Int = 110,
    val cover: String = "",
    val video: String = "",
    val gallery: List<GallerySection> = emptyList(),
    val userAdded: Boolean = false,
    // Papildoma informacija (kaip svetainėje): tipas ne žaidimams (pvz. web
    // platforma), projektas (savarankiškas / komandinis), rolė ir įrankiai
    val kind: UiText = UiText.Raw(""),
    val team: UiText = UiText.Raw(""),
    val role: UiText = UiText.Raw(""),
    val tools: String = "",
    // Nuotrauka projekto puslapio viršuje, kai nėra video (kitaip – cover)
    val heroImage: String = "",
    val category: ProjectCategory = ProjectCategory.GAME,
) {
    val coverOrFirstImage: String
        get() = cover.ifBlank {
            gallery.flatMap { it.items }.firstOrNull { it.type == MediaType.IMAGE }?.uri.orEmpty()
        }
}
