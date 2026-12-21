package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import lt.vilniustech.gsk.mkdfs_23.rusne.MainViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import coil3.compose.AsyncImage
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Dark
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.GradStart
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.MonitorBorder
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    vm: MainViewModel,
    wide: Boolean,
    onCv: () -> Unit,
    onPortfolio: () -> Unit,
    onContact: () -> Unit,
) {
    val context = LocalContext.current
    val photo by vm.profilePhoto.collectAsStateWithLifecycle()
    var confirmReset by rememberSaveable { mutableStateOf(false) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        vm.onPhotoResult(ok)
    }
    val takePhoto: () -> Unit = {
        try {
            camera.launch(vm.createPhotoUri())
        } catch (e: ActivityNotFoundException) {
            vm.onPhotoResult(false)
            Toast.makeText(context, R.string.camera_unavailable, Toast.LENGTH_SHORT).show()
        }
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::setProfilePhotoFromGallery)
    }
    val pickPhoto: () -> Unit = {
        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    val onReset: (() -> Unit)? = if (photo != null) ({ confirmReset = true }) else null

    var aspect by remember(photo) { mutableFloatStateOf(DefaultContent.PROFILE_ASPECT) }
    val profilePhoto: @Composable (Modifier) -> Unit = { modifier ->
        ProfilePhoto(photo, takePhoto, pickPhoto, onReset, modifier, onAspect = { aspect = it })
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = "", onLanguage = vm::toggleLanguage) },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0.6f to Dark, 1f to GradStart))
                .padding(padding)
        ) {
            val viewportHeight = maxHeight
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                Box {
                    SpriteLayer(
                        listOf(
                            SpritePlacement(DefaultContent.SPRITE_HOME, Alignment.CenterEnd, if (wide) 0.5f else 1f, alpha = 0.55f, softEdges = wide),
                        ),
                        Modifier.matchParentSize(),
                    )
                    Column(Modifier.padding(horizontal = if (wide) 32.dp else 24.dp)) {
                        if (wide) {
                            PhotoBesideInfo(
                                photoAspect = aspect,
                                gap = 32.dp,
                                photo = { profilePhoto(Modifier) },
                                info = {
                                    Column(Modifier.padding(top = 8.dp)) {
                                        HeroName(large = false)
                                        Spacer(Modifier.height(16.dp))
                                        IntroDetails()
                                        Spacer(Modifier.height(24.dp))
                                        MainButtons(onCv, onPortfolio, onContact, stacked = false)
                                    }
                                },
                            )
                        } else {
                            Column(Modifier.height(viewportHeight)) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    profilePhoto(Modifier.aspectRatio(aspect))
                                }
                                Spacer(Modifier.height(10.dp))
                                HeroName(large = true)
                                Spacer(Modifier.height(4.dp))
                            }
                            IntroDetails()
                            Spacer(Modifier.height(24.dp))
                            MainButtons(onCv, onPortfolio, onContact, stacked = true)
                        }
                        Spacer(Modifier.height(40.dp))
                        About()
                        Spacer(Modifier.height(48.dp))
                    }
                }
            }
        }
    }

    if (confirmReset) {
        ConfirmDialog(
            title = stringResource(R.string.reset_photo),
            text = stringResource(R.string.reset_photo_confirm),
            confirmLabel = stringResource(R.string.restore),
            onConfirm = vm::resetProfilePhoto,
            onDismiss = { confirmReset = false },
        )
    }
}

@Composable
private fun PhotoBesideInfo(
    photoAspect: Float,
    gap: Dp,
    photo: @Composable () -> Unit,
    info: @Composable () -> Unit,
) {
    SubcomposeLayout { constraints ->
        val gapPx = gap.roundToPx()
        val total = constraints.maxWidth - gapPx
        val minInfo = (total * 0.45f).roundToInt()
        val maxInfo = (total * 0.75f).roundToInt()

        var infoWidth = (total * 0.6f).roundToInt()
        var infoPlaceable = subcompose("info0", info).first()
            .measure(Constraints(minWidth = infoWidth, maxWidth = infoWidth))
        repeat(2) { pass ->
            val wanted = total - (infoPlaceable.height * photoAspect).roundToInt()
            infoWidth = wanted.coerceIn(minInfo, maxInfo)
            infoPlaceable = subcompose("info${pass + 1}", info).first()
                .measure(Constraints(minWidth = infoWidth, maxWidth = infoWidth))
        }

        val photoArea = total - infoWidth
        var photoHeight = infoPlaceable.height
        var photoWidth = (photoHeight * photoAspect).roundToInt()
        if (photoWidth > photoArea) {
            photoWidth = photoArea
            photoHeight = (photoWidth / photoAspect).roundToInt()
        }
        val photoPlaceable = subcompose("photo", photo).first().measure(Constraints.fixed(photoWidth, photoHeight))
        layout(constraints.maxWidth, max(infoPlaceable.height, photoHeight)) {
            photoPlaceable.place(photoArea - photoWidth, 0)
            infoPlaceable.place(photoArea + gapPx, 0)
        }
    }
}

@Composable
private fun ProfilePhoto(
    photo: java.io.File?,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onReset: (() -> Unit)?,
    modifier: Modifier,
    onAspect: (Float) -> Unit,
) {
    Box(modifier.cornerFrame(length = 28.dp)) {
        val description = stringResource(R.string.profile_photo)
        val imageModifier = Modifier.fillMaxSize()
        NetImage(
            photo ?: DefaultContent.PROFILE, description, imageModifier,
            contentScale = ContentScale.Crop, onAspect = onAspect,
        )
        Row(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (onReset != null) {
                FilledIconButton(
                    onClick = onReset,
                    modifier = Modifier.size(52.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MonitorBorder),
                ) {
                    Icon(Icons.Outlined.SettingsBackupRestore, stringResource(R.string.reset_photo))
                }
            }
            FilledIconButton(
                onClick = onGallery,
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MonitorBorder),
            ) {
                Icon(Icons.Outlined.PhotoLibrary, stringResource(R.string.pick_photo))
            }
            FilledIconButton(
                onClick = onCamera,
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Red),
            ) {
                Icon(Icons.Outlined.CameraAlt, stringResource(R.string.take_photo))
            }
        }
    }
}

@Composable
private fun HeroName(large: Boolean) {
    val base = MaterialTheme.typography.displayLarge.copy(
        lineHeight = 0.86.em,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Bottom, LineHeightStyle.Trim.Both),
    )
    val firstMax = if (large) 128.sp else 96.sp
    val lastMax = if (large) 84.sp else 64.sp
    val overlap = if (large) 26.dp else 18.dp
    Column(Modifier.fillMaxWidth()) {
        NameLine(stringResource(R.string.name_first), base.copy(color = Color.White), firstMax)
        NameLine(
            stringResource(R.string.name_last), base.copy(color = Red), lastMax,
            Modifier.layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val shift = overlap.roundToPx()
                layout(placeable.width, (placeable.height - shift).coerceAtLeast(0)) {
                    placeable.place(0, -shift)
                }
            },
        )
    }
}

@Composable
private fun NameLine(
    text: String,
    style: TextStyle,
    maxSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
) {
    BasicText(
        text,
        modifier = modifier,
        style = style,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 28.sp, maxFontSize = maxSize),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IntroDetails() {
    val context = LocalContext.current
    val email = stringResource(R.string.email_address)
    val linkedIn = stringResource(R.string.linkedin_url)
    val gitHub = stringResource(R.string.github_url)

    Column(Modifier.fillMaxWidth()) {
        val specs = listOf(R.string.spec_1, R.string.spec_2).map { stringResource(it).uppercase() }
        BasicText(
            text = buildAnnotatedString {
                specs.forEachIndexed { i, spec ->
                    if (i != 0) {
                        append("  ")
                        appendInlineContent("star", "✦")
                        append("  ")
                    }
                    append(spec)
                }
            },
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 21.sp, color = Color.White),
            maxLines = 1,
            inlineContent = mapOf(
                "star" to InlineTextContent(Placeholder(0.65.em, 0.7.em, PlaceholderVerticalAlign.TextCenter)) {
                    AsyncImage(DefaultContent.STAR, null, Modifier.fillMaxSize())
                }
            ),
            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 21.sp),
        )
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.hero_desc), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(14.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ContactLink(Icons.Outlined.Email, email) { context.openEmail(email) }
            ContactLink(Icons.Outlined.Link, stringResource(R.string.linkedin)) { context.openUrl(linkedIn) }
            ContactLink(Icons.Outlined.Code, stringResource(R.string.github)) { context.openUrl(gitHub) }
        }
    }
}

@Composable
private fun ContactLink(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = Red)
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
            color = Color.White,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainButtons(onCv: () -> Unit, onPortfolio: () -> Unit, onContact: () -> Unit, stacked: Boolean) {
    val buttonModifier = if (stacked) Modifier.fillMaxWidth() else Modifier
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FilledAction(R.string.btn_cv, Icons.Outlined.Description, onCv, buttonModifier)
        FilledAction(R.string.btn_portfolio, Icons.Outlined.GridView, onPortfolio, buttonModifier)
        OutlinedButton(
            onClick = onContact,
            modifier = buttonModifier.height(52.dp),
            shape = RectangleShape,
        ) {
            Icon(Icons.AutoMirrored.Outlined.Send, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.btn_contact).uppercase())
        }
    }
}

@Composable
private fun FilledAction(label: Int, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Red),
    ) {
        Icon(icon, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(label).uppercase())
    }
}

@Composable
private fun About() {
    Column(Modifier.fillMaxWidth()) {
        SectionTitle(stringResource(R.string.about_title))
        Text(stringResource(R.string.about_text), style = MaterialTheme.typography.bodyLarge)
    }
}

fun Context.openEmail(address: String, subject: String? = null, body: String? = null): Boolean {
    val query = listOfNotNull(
        subject?.let { "subject=" + Uri.encode(it) },
        body?.let { "body=" + Uri.encode(it) },
    ).joinToString("&")
    val mailto = ("mailto:" + Uri.encode(address, "@") + if (query.isNotEmpty()) "?$query" else "").toUri()

    val intent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
        body?.let { putExtra(Intent.EXTRA_TEXT, it) }
        selector = Intent(Intent.ACTION_SENDTO, mailto)
    }
    return try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_SHORT).show()
        false
    }
}

fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
    }
}
