package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.em
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.BarlowCondensed
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import lt.vilniustech.gsk.mkdfs_23.rusne.MainViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import lt.vilniustech.gsk.mkdfs_23.rusne.data.GallerySection
import lt.vilniustech.gsk.mkdfs_23.rusne.data.MediaType
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Project
import lt.vilniustech.gsk.mkdfs_23.rusne.data.asString
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.BebasNeue
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.GradEnd
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.GradStart
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red

@Composable
fun ProjectScreen(
    vm: MainViewModel,
    projectId: String,
    wide: Boolean,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val projects by vm.projects.collectAsStateWithLifecycle()
    val project = projects.firstOrNull { it.id == projectId } ?: return
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0.7f to GradStart, 1f to GradEnd))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                // Apačios įtrauka (navigacijos juosta) – ne čia, o puslapio gale
                // (ProjectGallery), kad turinys ir sprite'as eitų iki ekrano krašto
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
                )
                .verticalScroll(rememberScrollState()),
        ) {
            Box(Modifier.fillMaxWidth()) {
                Sprite(
                    DefaultContent.SPRITE_PROJECT_TOP,
                    Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxWidth(if (wide) 0.45f else 0.9f),
                )
                Column {
                    TopRow(
                        project = project,
                        onBack = onBack,
                        onLanguage = vm::toggleLanguage,
                        onEdit = { onEdit(project.id) },
                        onDelete = { confirmDelete = true },
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Red.copy(alpha = 0.7f))
                    )
                    Column(
                        Modifier
                            .align(Alignment.CenterHorizontally)
                            .widthIn(max = 1000.dp)
                            .padding(horizontal = 24.dp)
                    ) {
                        ProjectHeader(project, wide)
                    }
                }
            }
            ProjectGallery(project.gallery, wide)
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.delete_confirm_title),
            text = stringResource(R.string.delete_project_confirm),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = {
                vm.deleteProject(project.id)
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun TopRow(
    project: Project,
    onBack: () -> Unit,
    onLanguage: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SvgArrowButton(onBack, stringResource(R.string.back), back = true)
        Spacer(Modifier.weight(1f))
        if (project.userAdded) {
            IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, stringResource(R.string.edit)) }
            IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, stringResource(R.string.project_delete)) }
        }
        LanguageButton(onLanguage)
    }
}

@Composable
private fun ColumnScope.ProjectHeader(project: Project, wide: Boolean) {
    val title = project.title.asString()

    Spacer(Modifier.height(24.dp))
    if (project.titleImage.isNotBlank()) {
        SvgImage(
            project.titleImage,
            Modifier
                .fillMaxWidth()
                .height((if (wide) project.titleImageHeight * 1.4f else project.titleImageHeight.toFloat()).dp),
        )
    } else {
        Text(title.uppercase(), style = MaterialTheme.typography.displayMedium)
    }
    Spacer(Modifier.height(20.dp))

    val frame = Modifier
        .fillMaxWidth()
        .border(1.dp, Red.copy(alpha = 0.3f))
    when {
        project.video.isNotBlank() -> VideoPlayer(project.video, frame)
        project.heroImage.isNotBlank() -> NetImage(project.heroImage, title, frame)
        project.coverOrFirstImage.isNotBlank() ->
            NetImage(project.coverOrFirstImage, title, frame, placeholderAspect = 3f / 4f)
    }
    Spacer(Modifier.height(24.dp))
    RedDivider()
    Spacer(Modifier.height(20.dp))

    ProjectInfo(project)
    Spacer(Modifier.height(20.dp))

    project.fullDesc.asString().split("\n").filter { it.isNotBlank() }.forEach { paragraph ->
        Text(
            paragraph.trim(),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.padding(bottom = 14.dp),
        )
    }
}

// Projekto informacija kaip svetainėje: trumpi faktai vienoje eilutėje,
// atskirti raudonomis vertikaliomis linijomis; po raudona linija – rolė ir
// įrankiai, kiekvienas savo eilutėje. Tušti laukai nerodomi
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectInfo(project: Project) {
    val main = listOf(
        stringResource(R.string.label_kind) to project.kind.asString(),
        stringResource(R.string.label_genre) to project.genre.asString(),
        stringResource(R.string.label_year) to project.year,
        stringResource(R.string.label_levels) to project.levels,
        stringResource(R.string.label_team) to project.team.asString(),
    ).filter { it.second.isNotBlank() }
    val extra = listOf(
        stringResource(R.string.label_role) to project.role.asString(),
        stringResource(R.string.label_tools) to project.tools,
    ).filter { it.second.isNotBlank() }

    // Faktai turi tilpti vienoje eilutėje: jei netelpa, šriftas mažinamas iki
    // MIN_INFO_SP. Jei netelpa ir tada – paliekamas įprastas dydis ir eilutė keliama
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val maxW = constraints.maxWidth
        val fontSize = remember(main, maxW) {
            fun rowWidth(sp: Int): Int = with(density) {
                main.withIndex().sumOf { (i, item) ->
                    val label = measurer.measure(item.first.uppercase(), labelStyle(sp.sp)).size.width
                    val value = measurer.measure(item.second.uppercase(), valueStyle(sp.sp)).size.width
                    val pad = (if (i > 0) 14.dp.roundToPx() + 1.dp.roundToPx() else 0) +
                        (if (i < main.lastIndex) 14.dp.roundToPx() else 0)
                    maxOf(label, value) + pad
                }
            }
            (INFO_SP downTo MIN_INFO_SP).firstOrNull { rowWidth(it) <= maxW } ?: INFO_SP
        }.sp

        FlowRow(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            main.forEachIndexed { i, (label, value) ->
                Row(Modifier.height(IntrinsicSize.Min)) {
                    if (i > 0) {
                        Box(
                            Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Red.copy(alpha = 0.6f))
                        )
                    }
                    Column(
                        Modifier.padding(
                            start = if (i > 0) 14.dp else 0.dp,
                            end = if (i < main.lastIndex) 14.dp else 0.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        InfoLabel(label, fontSize)
                        InfoValue(value, fontSize = fontSize)
                    }
                }
            }
        }
    }
    if (extra.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        RedDivider()
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            extra.forEach { (label, value) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(96.dp)) { InfoLabel(label) }
                    InfoValue(value, Modifier.weight(1f))
                }
            }
        }
    }
}

private const val INFO_SP = 18
private const val MIN_INFO_SP = 14

private fun labelStyle(size: TextUnit) =
    TextStyle(fontFamily = BebasNeue, fontSize = size, letterSpacing = 0.14.em)

private fun valueStyle(size: TextUnit) = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = FontWeight.Light,
    fontSize = size,
    letterSpacing = 0.06.em,
    color = Color.White.copy(alpha = 0.75f),
)

@Composable
private fun InfoLabel(text: String, fontSize: TextUnit = INFO_SP.sp) {
    Text(text.uppercase(), style = labelStyle(fontSize), softWrap = false)
}

@Composable
private fun InfoValue(text: String, modifier: Modifier = Modifier, fontSize: TextUnit = INFO_SP.sp) {
    Text(text.uppercase(), modifier = modifier, style = valueStyle(fontSize))
}

@Composable
private fun ProjectGallery(sections: List<GallerySection>, wide: Boolean) {
    Box(Modifier.fillMaxWidth()) {
        Sprite(
            DefaultContent.SPRITE_CORNER,
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(if (wide) 0.55f else 1f),
        )
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 1000.dp)
                .padding(horizontal = 24.dp)
        ) {
            if (sections.isNotEmpty()) GalleryPager(sections)
            Spacer(Modifier.height(if (wide) 90.dp else 56.dp))
            // Vieta po navigacijos juosta: sprite'as baigiasi ties ekrano kraštu
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing))
        }
    }
}

@Composable
private fun ColumnScope.GalleryPager(sections: List<GallerySection>) {
    val pager = rememberPagerState { sections.size }

    Spacer(Modifier.height(24.dp))
    Text(stringResource(R.string.gallery).uppercase(), style = MaterialTheme.typography.displaySmall)
    Spacer(Modifier.height(8.dp))
    RedDivider()
    Spacer(Modifier.height(16.dp))

    HorizontalPager(
        state = pager,
        pageSpacing = 24.dp,
        verticalAlignment = Alignment.Top,
    ) { page ->
        GalleryPanel(sections[page], page, sections.size)
    }

    val progress by remember(pager, sections.size) {
        derivedStateOf {
            if (sections.size <= 1) 1f else
                ((pager.currentPage + pager.currentPageOffsetFraction) / (sections.size - 1)).coerceIn(0f, 1f)
        }
    }
    Spacer(Modifier.height(20.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(Red.copy(alpha = 0.15f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress)
                .height(3.dp)
                .background(Red)
        )
    }
    if (sections.size > 1) {
        ScrollHint(
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 12.dp)
                .graphicsLayer { alpha = if (pager.currentPage < sections.lastIndex) 1f else 0f }
        )
    }
}

@Composable
private fun GalleryPanel(section: GallerySection, index: Int, total: Int) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                section.title.asString().uppercase(),
                fontFamily = BebasNeue,
                fontSize = 34.sp,
                letterSpacing = 1.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text("%02d".format(index + 1), fontFamily = BebasNeue, fontSize = 18.sp)
            Text(
                "  /  %02d".format(total),
                fontFamily = BebasNeue,
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.3f),
            )
        }
        val title = section.title.asString()
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(GalleryBackground)
                .cornerFrame(28.dp)
        ) {
            if (section.items.size > 1) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    section.items.chunked(2).forEach { row ->
                        Row(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            row.forEach { media ->
                                FittedMedia(media.uri, media.type, title, Modifier.weight(1f).fillMaxHeight())
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                val media = section.items.first()
                FittedMedia(media.uri, media.type, title, Modifier.fillMaxSize())
            }
        }
    }
}

private val GalleryBackground = Color(0xFF080B1A)

@Composable
private fun FittedMedia(uri: String, type: MediaType, title: String, modifier: Modifier) {
    when (type) {
        MediaType.IMAGE -> NetImage(uri, title, modifier, contentScale = ContentScale.Fit)
        MediaType.VIDEO -> VideoPlayer(uri, modifier, fit = true)
    }
}

@Composable
private fun ScrollHint(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "hint")
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            val shift by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(600, delayMillis = i * 180), RepeatMode.Reverse),
                label = "arrow$i",
            )
            Canvas(
                Modifier
                    .size(20.dp, 14.dp)
                    .graphicsLayer {
                        translationX = shift * 5.dp.toPx()
                        alpha = 0.4f + shift * 0.6f
                    }
            ) {
                val w = size.width
                val h = size.height
                val stroke = 1.8.dp.toPx()
                drawLine(Red, Offset(1f, h / 2), Offset(w * 0.75f, h / 2), stroke, StrokeCap.Round)
                drawLine(Red, Offset(w * 0.5f, 2f), Offset(w * 0.8f, h / 2), stroke, StrokeCap.Round)
                drawLine(Red, Offset(w * 0.5f, h - 2f), Offset(w * 0.8f, h / 2), stroke, StrokeCap.Round)
            }
        }
    }
}
