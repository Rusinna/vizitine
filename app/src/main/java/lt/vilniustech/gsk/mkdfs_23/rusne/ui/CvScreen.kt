package lt.vilniustech.gsk.mkdfs_23.rusne.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import lt.vilniustech.gsk.mkdfs_23.rusne.MainViewModel
import lt.vilniustech.gsk.mkdfs_23.rusne.R
import lt.vilniustech.gsk.mkdfs_23.rusne.data.DefaultContent
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvEntry
import lt.vilniustech.gsk.mkdfs_23.rusne.data.CvSection
import lt.vilniustech.gsk.mkdfs_23.rusne.data.asString
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.MonitorBg
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Red
import lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme.Teal

@Composable
fun CvScreen(
    vm: MainViewModel,
    wide: Boolean,
    onBack: () -> Unit,
    onAdd: (CvSection) -> Unit,
    onEdit: (String) -> Unit,
) {
    val entries by vm.cv.collectAsStateWithLifecycle()
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }

    SpriteBackground(
        listOf(SpritePlacement(DefaultContent.SPRITE_BOTTOM, Alignment.BottomEnd, if (wide) 0.5f else 1f))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AppTopBar(stringResource(R.string.cv_title), vm::toggleLanguage, onBack) },
        ) { padding ->
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CvSection.entries.forEach { section ->
                    item(key = "header_${section.name}", span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            Modifier.padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionTitle(stringResource(section.titleRes), Modifier.weight(1f))
                            OutlinedButton(onClick = { onAdd(section) }, shape = RectangleShape) {
                                Icon(Icons.Outlined.Add, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.add).uppercase(), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    items(entries.filter { it.section == section }, key = { it.id }) { entry ->
                        CvCard(entry, onEdit = { onEdit(entry.id) }, onDelete = { deleteId = entry.id })
                    }
                }
            }
        }
    }

    deleteId?.let { id ->
        ConfirmDialog(
            title = stringResource(R.string.delete_confirm_title),
            text = stringResource(R.string.delete_cv_confirm),
            confirmLabel = stringResource(R.string.delete),
            onConfirm = { vm.deleteCv(id) },
            onDismiss = { deleteId = null },
        )
    }
}

@Composable
private fun CvCard(entry: CvEntry, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .cornerFrame(length = 14.dp),
        shape = RectangleShape,
        colors = CardDefaults.cardColors(containerColor = MonitorBg.copy(alpha = 0.88f)),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                val period = entry.period.asString()
                if (period.isNotBlank()) {
                    Text(period, style = MaterialTheme.typography.labelLarge.copy(color = Teal))
                }
                Text(entry.title.asString(), style = MaterialTheme.typography.titleMedium)
                val subtitle = entry.subtitle.asString()
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val description = entry.description.asString()
                if (description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(description, style = MaterialTheme.typography.bodyMedium)
                }
                if (entry.userAdded) {
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.added_by_you), style = MaterialTheme.typography.labelSmall, color = Red)
                }
            }
            if (entry.userAdded) {
                IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, stringResource(R.string.edit)) }
                IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, stringResource(R.string.delete)) }
            }
        }
    }
}
