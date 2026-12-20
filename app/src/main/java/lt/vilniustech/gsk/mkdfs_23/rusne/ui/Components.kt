package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.BarlowCondensed
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.BebasNeue
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Media
import lt.vilniustech.gsk.mkdfs_23.rusne.data.MediaType
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red

fun Modifier.cornerFrame(length: Dp = 22.dp, stroke: Dp = 2.dp, color: Color = Red) = drawWithContent {
    drawContent()
    val l = length.toPx()
    val s = stroke.toPx()
    val h = s / 2
    drawLine(color, Offset(h, h), Offset(l, h), s, StrokeCap.Square)
    drawLine(color, Offset(h, h), Offset(h, l), s, StrokeCap.Square)
    drawLine(color, Offset(size.width - h, size.height - h), Offset(size.width - l, size.height - h), s, StrokeCap.Square)
    drawLine(color, Offset(size.width - h, size.height - h), Offset(size.width - h, size.height - l), s, StrokeCap.Square)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onLanguage: (() -> Unit)?,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = { Text(title.uppercase(), style = MaterialTheme.typography.headlineSmall) },
        navigationIcon = {
            if (onBack != null) SvgArrowButton(onBack, stringResource(R.string.back), back = true)
        },
        actions = {
            actions()
            if (onLanguage != null) LanguageButton(onLanguage)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
    )
}

@Composable
fun LanguageButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(
            Icons.Outlined.Language,
            contentDescription = stringResource(R.string.lang_switch),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.lang_code))
    }
}

@Composable
fun SvgArrowButton(onClick: () -> Unit, contentDescription: String, back: Boolean, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(56.dp)) {
        val fallback = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowBack)
        AsyncImage(
            model = DefaultContent.ARROW,
            contentDescription = contentDescription,
            placeholder = fallback,
            error = fallback,
            colorFilter = null,
            modifier = Modifier
                .size(40.dp)
                .scale(scaleX = if (back) -1f else 1f, scaleY = 1f),
        )
    }
}

@Composable
fun Sprite(url: String, modifier: Modifier = Modifier, alpha: Float = 1f) {
    AsyncImage(url, null, modifier, contentScale = ContentScale.FillWidth, alpha = alpha)
}

data class SpritePlacement(
    val url: String,
    val alignment: Alignment,
    val width: Float,
    val offset: Float = 0f,
    val alpha: Float = 1f,
    val softEdges: Boolean = false,
)

@Composable
fun SpriteLayer(sprites: List<SpritePlacement>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val height = maxHeight
        sprites.forEach { s ->
            Sprite(
                s.url,
                Modifier
                    .align(s.alignment)
                    .offset(y = height * s.offset)
                    .fillMaxWidth(s.width)
                    .then(if (s.softEdges) Modifier.softEdges() else Modifier),
                s.alpha,
            )
        }
    }
}

private fun Modifier.softEdges() = graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(
            Brush.horizontalGradient(0f to Color.Transparent, 0.25f to Color.Black, 0.85f to Color.Black, 1f to Color.Transparent),
            blendMode = BlendMode.DstIn,
        )
        drawRect(
            Brush.verticalGradient(0f to Color.Transparent, 0.15f to Color.Black, 0.8f to Color.Black, 1f to Color.Transparent),
            blendMode = BlendMode.DstIn,
        )
    }

@Composable
fun SpriteBackground(sprites: List<SpritePlacement>, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SpriteLayer(sprites, Modifier.matchParentSize())
        content()
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(3.dp)
                .height(28.dp)
                .background(Red)
        )
        Spacer(Modifier.width(12.dp))
        Text(text.uppercase(), style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun RedDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier, thickness = 1.dp, color = Red.copy(alpha = 0.6f))
}

@Composable
fun InfoGrid(items: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
        items.filter { it.second.isNotBlank() }.forEach { (label, value) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label.uppercase(), fontFamily = BebasNeue, fontSize = 18.sp, letterSpacing = 0.14.em)
                Text(
                    value.uppercase(),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Light,
                    fontSize = 18.sp,
                    letterSpacing = 0.06.em,
                    color = Color.White.copy(alpha = 0.75f),
                )
            }
        }
    }
}

@Composable
fun MediaView(media: Media, contentDescription: String?, modifier: Modifier = Modifier) {
    when (media.type) {
        MediaType.IMAGE -> NetImage(media.uri, contentDescription, modifier)
        MediaType.VIDEO -> VideoPlayer(media.uri, modifier)
    }
}

@Composable
fun NetImage(
    url: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholderAspect: Float = 16f / 9f,
    contentScale: ContentScale = ContentScale.FillWidth,
    alignment: Alignment = Alignment.Center,
    onAspect: (Float) -> Unit = {},
) {
    val naturalHeight = contentScale == ContentScale.FillWidth
    val placeholder = if (naturalHeight) {
        Modifier
            .fillMaxWidth()
            .aspectRatio(placeholderAspect)
    } else {
        Modifier.fillMaxSize()
    }
    if (url == null || (url is String && url.isBlank())) {
        MediaState(modifier.then(placeholder), Icons.Outlined.Image, stringResource(R.string.no_image))
        return
    }
    var attempt by remember(url) { mutableIntStateOf(0) }
    key(url, attempt) {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = contentDescription,
            modifier = if (naturalHeight) modifier.fillMaxWidth() else modifier,
            contentScale = contentScale,
            alignment = alignment,
            onSuccess = { state ->
                val size = state.painter.intrinsicSize
                if (size.width > 0f && size.height > 0f) onAspect(size.width / size.height)
            },
            loading = {
                MediaState(placeholder, Icons.Outlined.Image, stringResource(R.string.image_loading)) {
                    LinearProgressIndicator(Modifier.width(96.dp), color = Red)
                }
            },
            error = {
                MediaState(placeholder, Icons.Outlined.BrokenImage, stringResource(R.string.image_error)) {
                    RetryButton { attempt++ }
                }
            },
        )
    }
}

@Composable
fun SvgImage(
    url: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.CenterStart,
) {
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale,
        alignment = alignment,
    )
}

@Composable
fun RetryButton(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Icon(Icons.Outlined.Refresh, null, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(R.string.retry))
    }
}

@Composable
fun MediaState(
    modifier: Modifier,
    icon: ImageVector,
    text: String,
    background: Color = MaterialTheme.colorScheme.surfaceVariant,
    extra: @Composable () -> Unit = {},
) {
    Box(modifier.background(background), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, null, Modifier.size(40.dp), tint = Red.copy(alpha = 0.8f))
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            extra()
        }
    }
}

val VideoIcon: ImageVector get() = Icons.Outlined.Movie

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm()
                onDismiss()
            }) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
