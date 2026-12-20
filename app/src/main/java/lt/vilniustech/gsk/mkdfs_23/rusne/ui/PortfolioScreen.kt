package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import lt.vilniustech.gsk.mkdfs_23.rusne.data.ProjectCategory
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import lt.vilniustech.gsk.mkdfs_23.rusne.MainViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import lt.vilniustech.gsk.mkdfs_23.rusne.data.Project
import lt.vilniustech.gsk.mkdfs_23.rusne.data.asString
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.BebasNeue
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red

@Composable
fun PortfolioScreen(
    vm: MainViewModel,
    wide: Boolean,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onAdd: () -> Unit,
) {
    val projects by vm.projects.collectAsStateWithLifecycle()

    SpriteBackground(
        listOf(SpritePlacement(DefaultContent.SPRITE_BOTTOM, Alignment.BottomEnd, if (wide) 0.5f else 1f))
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { AppTopBar(stringResource(R.string.portfolio_title), vm::toggleLanguage, onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Outlined.Add, null) },
                text = { Text(stringResource(R.string.portfolio_add)) },
                containerColor = Red,
            )
        },
    ) { padding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(minSize = 300.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 96.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
        ) {
            // Skiltys kaip svetainėje: žaidimai ir web projektai (tuščia nerodoma)
            ProjectCategory.entries.forEach { category ->
                val list = projects.filter { it.category == category }
                if (list.isEmpty()) return@forEach
                item(key = "header_${category.name}", span = StaggeredGridItemSpan.FullLine) {
                    SectionTitle(stringResource(category.titleRes), Modifier.padding(top = 8.dp))
                }
                items(list, key = { it.id }) { project ->
                    ProjectCard(project, onClick = { onOpen(project.id) })
                }
            }
        }
    }
    }
}

private const val CARD_ASPECT = 1000f / 1414f
private val CardBackground = Color(0xFF080B1A)

@Composable
private fun ProjectCard(project: Project, onClick: () -> Unit) {
    val title = project.title.asString()
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(CARD_ASPECT)
            .background(CardBackground)
            .border(1.dp, Red.copy(alpha = 0.4f))
            .clickable(onClick = onClick)
            .cornerFrame(length = 30.dp)
    ) {
        NetImage(
            project.coverOrFirstImage,
            title,
            Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
            alignment = Alignment.TopCenter,
        )

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.35f to Color(0xB3080B1A),
                        1f to Color(0xE6080B1A),
                    )
                )
                .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 20.dp)
        ) {
            Text(
                listOf(project.genre.asString().ifBlank { project.kind.asString() }, project.year).filter { it.isNotBlank() }
                    .joinToString(" · ").uppercase(),
                fontFamily = BebasNeue,
                fontSize = 14.sp,
                letterSpacing = 2.sp,
                color = Red,
            )
            Text(title.uppercase(), style = MaterialTheme.typography.headlineMedium)
            val desc = project.shortDesc.asString()
            if (desc.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.35f))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    desc,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraLight),
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (project.userAdded) {
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.added_by_you), style = MaterialTheme.typography.labelSmall, color = Red)
            }
        }
    }
}
