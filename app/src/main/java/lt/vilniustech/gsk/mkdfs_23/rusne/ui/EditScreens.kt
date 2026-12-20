package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import lt.vilniustech.gsk.mkdfs_23.rusne.CvEditViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.ProjectEditViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvSection
import lt.vilniustech.gsk.mkdfs_23.rusne.data.MediaType
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red

@Composable
private fun FormSection(title: String, hint: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .cornerFrame(length = 16.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(title)
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        content()
    }
}

@Composable
private fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = (error ?: hint)?.let { { Text(it) } },
        singleLine = minLines == 1,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(
            capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
            keyboardType = keyboardType,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun FormScaffold(
    title: String,
    onBack: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(title, onLanguage = null, onBack = onBack) {
                TextButton(onClick = onSave, enabled = saveEnabled) { Text(stringResource(R.string.save).uppercase()) }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
                Button(
                    onClick = onSave,
                    enabled = saveEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Red),
                ) { Text(stringResource(R.string.save).uppercase()) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun CvEditScreen(onBack: () -> Unit, form: CvEditViewModel = viewModel()) {
    var triedSave by rememberSaveable { mutableStateOf(false) }
    val titleError = if (triedSave && form.title.isBlank()) stringResource(R.string.required_field) else null
    val present = stringResource(R.string.present)
    val section = form.section

    val screenTitle = when {
        !form.isNew -> R.string.cv_edit
        section == CvSection.EDUCATION -> R.string.cv_add_education
        section == CvSection.EXPERIENCE -> R.string.cv_add_experience
        section == CvSection.SKILLS -> R.string.cv_add_skill
        else -> R.string.cv_add_language
    }

    FormScaffold(
        title = stringResource(screenTitle),
        onBack = onBack,
        onSave = {
            triedSave = true
            if (form.title.isNotBlank()) form.save(present, onBack)
        },
    ) {
        FormSection(stringResource(section.titleRes)) {
            when (section) {
                CvSection.EDUCATION -> {
                    Field(form.title, { form.title = it }, stringResource(R.string.field_institution), error = titleError)
                    Field(form.subtitle, { form.subtitle = it }, stringResource(R.string.field_programme))
                }
                CvSection.EXPERIENCE -> {
                    Field(form.title, { form.title = it }, stringResource(R.string.field_position), error = titleError)
                    Field(form.subtitle, { form.subtitle = it }, stringResource(R.string.field_organisation))
                }
                CvSection.SKILLS -> {
                    Field(form.title, { form.title = it }, stringResource(R.string.field_skill), error = titleError)
                    Field(
                        form.subtitle, { form.subtitle = it }, stringResource(R.string.field_tools),
                        hint = stringResource(R.string.field_tools_hint),
                    )
                }
                CvSection.LANGUAGES -> {
                    Field(form.title, { form.title = it }, stringResource(R.string.field_language), error = titleError)
                }
            }
        }

        when (section) {
            CvSection.EDUCATION, CvSection.EXPERIENCE -> FormSection(stringResource(R.string.form_period)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Field(
                        form.from, { form.from = it.take(7) }, stringResource(R.string.field_from),
                        modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number,
                    )
                    Field(
                        form.to, { form.to = it.take(7) }, stringResource(R.string.field_to),
                        modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number,
                        hint = stringResource(R.string.field_to_hint),
                    )
                }
            }
            CvSection.SKILLS -> FormSection(stringResource(R.string.field_level)) {
                LevelChips(
                    options = listOf(R.string.level_basic, R.string.level_intermediate, R.string.level_advanced),
                    selected = form.level,
                    onSelect = { form.level = it },
                )
            }
            CvSection.LANGUAGES -> FormSection(stringResource(R.string.field_level)) {
                LevelChips(
                    options = listOf(R.string.level_native),
                    extra = listOf("C2", "C1", "B2", "B1", "A2", "A1"),
                    selected = form.subtitle,
                    onSelect = { form.subtitle = it },
                )
            }
        }

        if (section == CvSection.EDUCATION || section == CvSection.EXPERIENCE) {
            FormSection(stringResource(R.string.form_description)) {
                Field(form.description, { form.description = it }, stringResource(R.string.field_description), minLines = 4)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LevelChips(
    options: List<Int>,
    selected: String,
    onSelect: (String) -> Unit,
    extra: List<String> = emptyList(),
) {
    val labels = options.map { stringResource(it) } + extra
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.forEach { label ->
            FilterChip(
                selected = label == selected,
                onClick = { onSelect(if (label == selected) "" else label) },
                label = { Text(label) },
            )
        }
    }
}

@Composable
fun ProjectEditScreen(onBack: () -> Unit, form: ProjectEditViewModel = viewModel()) {
    val context = LocalContext.current
    var triedSave by rememberSaveable { mutableStateOf(false) }
    val titleError = if (triedSave && form.title.isBlank()) stringResource(R.string.required_field) else null
    var linkTarget by rememberSaveable { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> uri?.let(form::importCover) }
    val videoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> uri?.let(form::importVideo) }
    val galleryPicker = rememberLauncherForActivityResult(PickMultipleVisualMedia(20)) { uris ->
        uris.forEach { uri -> form.importGallery(uri, context.mediaTypeOf(uri)) }
    }

    FormScaffold(
        title = stringResource(if (form.isNew) R.string.project_new else R.string.project_edit),
        onBack = onBack,
        saveEnabled = form.importing == 0,
        onSave = {
            triedSave = true
            if (form.title.isNotBlank()) form.save(onBack)
        },
    ) {
        if (form.importing > 0) {
            Column {
                Text(stringResource(R.string.importing), style = MaterialTheme.typography.bodySmall)
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = Red)
            }
        }

        FormSection(stringResource(R.string.form_basic)) {
            Field(form.title, { form.title = it }, stringResource(R.string.field_title), error = titleError)
            Field(form.genre, { form.genre = it }, stringResource(R.string.field_genre))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Field(
                    form.year, { form.year = it.filter(Char::isDigit).take(4) }, stringResource(R.string.field_year),
                    modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number,
                )
                Field(
                    form.levels, { form.levels = it.filter(Char::isDigit).take(2) }, stringResource(R.string.field_levels),
                    modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number,
                )
            }
        }

        FormSection(stringResource(R.string.form_description)) {
            Field(
                form.shortDesc, { form.shortDesc = it }, stringResource(R.string.field_short_desc),
                hint = stringResource(R.string.field_short_desc_hint), minLines = 2,
            )
            Field(
                form.fullDesc, { form.fullDesc = it }, stringResource(R.string.field_full_desc),
                hint = stringResource(R.string.field_full_desc_hint), minLines = 5,
            )
        }

        FormSection(stringResource(R.string.form_cover), stringResource(R.string.form_cover_hint)) {
            if (form.cover.isNotBlank()) {
                RemovableMedia(onRemove = { form.cover = "" }) {
                    NetImage(form.cover, null, placeholderAspect = 3f / 4f)
                }
            }
            MediaButtons(
                pickIcon = Icons.Outlined.PhotoLibrary,
                onPick = { coverPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                onLink = { linkTarget = "cover" },
            )
        }

        FormSection(stringResource(R.string.form_video), stringResource(R.string.form_video_hint)) {
            if (form.video.isNotBlank()) {
                RemovableMedia(onRemove = { form.video = "" }) { VideoPlayer(form.video) }
            }
            MediaButtons(
                pickIcon = Icons.Outlined.VideoLibrary,
                onPick = { videoPicker.launch(PickVisualMediaRequest(PickVisualMedia.VideoOnly)) },
                onLink = { linkTarget = "video" },
            )
        }

        FormSection(stringResource(R.string.gallery), stringResource(R.string.form_gallery_hint)) {
            form.gallery.forEachIndexed { index, item ->
                GalleryRow(
                    uri = item.media.uri,
                    type = item.media.type,
                    caption = item.caption,
                    onCaption = { form.setCaption(index, it) },
                    onUp = if (index > 0) ({ form.move(index, -1) }) else null,
                    onDown = if (index < form.gallery.lastIndex) ({ form.move(index, 1) }) else null,
                    onRemove = { form.removeGallery(index) },
                )
            }
            MediaButtons(
                pickIcon = Icons.Outlined.AddPhotoAlternate,
                pickLabel = stringResource(R.string.add_media),
                onPick = { galleryPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageAndVideo)) },
                onLink = { linkTarget = "gallery" },
            )
        }
    }

    linkTarget?.let { target ->
        LinkDialog(
            askType = target == "gallery",
            onDismiss = { linkTarget = null },
            onAdd = { url, type ->
                when (target) {
                    "cover" -> form.cover = url.trim()
                    "video" -> form.video = url.trim()
                    else -> form.addGalleryUrl(url, type)
                }
            },
        )
    }
}

private fun android.content.Context.mediaTypeOf(uri: Uri): MediaType =
    if (contentResolver.getType(uri)?.startsWith("video") == true) MediaType.VIDEO else MediaType.IMAGE

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MediaButtons(
    pickIcon: ImageVector,
    onPick: () -> Unit,
    onLink: () -> Unit,
    pickLabel: String = stringResource(R.string.pick_from_phone),
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onPick,
            shape = RectangleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Red),
        ) {
            Icon(pickIcon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(pickLabel)
        }
        OutlinedButton(onClick = onLink, shape = RectangleShape) {
            Icon(Icons.Outlined.Link, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.add_link))
        }
    }
}

@Composable
private fun RemovableMedia(onRemove: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        content()
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f)),
        ) { Icon(Icons.Outlined.Close, stringResource(R.string.remove)) }
    }
}

@Composable
private fun GalleryRow(
    uri: String,
    type: MediaType,
    caption: String,
    onCaption: (String) -> Unit,
    onUp: (() -> Unit)?,
    onDown: (() -> Unit)?,
    onRemove: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            if (type == MediaType.IMAGE) {
                AsyncImage(uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Icon(VideoIcon, stringResource(R.string.media_video), tint = Red)
            }
        }
        OutlinedTextField(
            value = caption,
            onValueChange = onCaption,
            label = { Text(stringResource(R.string.field_caption)) },
            placeholder = { Text(stringResource(R.string.field_caption_hint)) },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        Column {
            IconButton(onClick = { onUp?.invoke() }, enabled = onUp != null, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Outlined.KeyboardArrowUp, stringResource(R.string.move_up))
            }
            IconButton(onClick = { onDown?.invoke() }, enabled = onDown != null, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Outlined.KeyboardArrowDown, stringResource(R.string.move_down))
            }
        }
        IconButton(onClick = onRemove) { Icon(Icons.Outlined.Close, stringResource(R.string.remove)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinkDialog(askType: Boolean, onDismiss: () -> Unit, onAdd: (String, MediaType) -> Unit) {
    var url by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(MediaType.IMAGE) }
    val valid = url.trim().startsWith("http://") || url.trim().startsWith("https://")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_link), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (askType) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(type == MediaType.IMAGE, { type = MediaType.IMAGE }, { Text(stringResource(R.string.media_image)) })
                        FilterChip(type == MediaType.VIDEO, { type = MediaType.VIDEO }, { Text(stringResource(R.string.media_video)) })
                    }
                }
                Field(url, { url = it }, stringResource(R.string.field_url), keyboardType = KeyboardType.Uri)
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onAdd(url, type)
                onDismiss()
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
