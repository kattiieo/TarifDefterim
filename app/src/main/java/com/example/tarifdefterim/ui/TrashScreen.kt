package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Recipe
import com.example.tarifdefterim.data.RecipeStore
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioPale
import java.util.concurrent.TimeUnit

/** Silinen tarifler: geri al ya da kalıcı sil. 30 gün sonra kendiliğinden silinir. */
@Composable
fun TrashScreen(store: RecipeStore, onBack: () -> Unit) {
    val items = store.trash
    var confirmEmpty by rememberSaveable { mutableStateOf(false) }
    var confirmDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize().background(Paper)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Pistachio, RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .statusBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Box(Modifier.weight(1f))
                if (items.isNotEmpty()) {
                    TextButton(onClick = { confirmEmpty = true }) { Text("Çöpü boşalt", color = Ink) }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp)) {
                Text("Çöp Kutusu", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                Text("🗑️", fontSize = 44.sp, modifier = Modifier.padding(end = 16.dp))
            }
            Text(
                "Silinen tarifler ${RecipeStore.TRASH_DAYS} gün burada kalır, sonra kendiliğinden silinir.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp),
            )
        }

        if (items.isEmpty()) {
            EmptyMessage("Çöp kutusu boş.", Modifier.fillMaxSize())
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            ) {
                items(items, key = { it.id }) { recipe ->
                    TrashCard(
                        recipe = recipe,
                        onRestore = { store.restoreFromTrash(recipe.id) },
                        onDeleteForever = { confirmDeleteId = recipe.id },
                    )
                }
            }
        }
    }

    if (confirmEmpty) {
        AlertDialog(
            onDismissRequest = { confirmEmpty = false },
            title = { Text("Çöp kutusu boşaltılsın mı?") },
            text = { Text("${items.size} tarif kalıcı olarak silinecek. Bu geri alınamaz.") },
            confirmButton = {
                TextButton(onClick = { store.emptyTrash(); confirmEmpty = false }) { Text("Kalıcı olarak sil") }
            },
            dismissButton = { TextButton(onClick = { confirmEmpty = false }) { Text("Vazgeç") } },
        )
    }

    confirmDeleteId?.let { id ->
        val recipe = items.firstOrNull { it.id == id }
        if (recipe == null) {
            confirmDeleteId = null
        } else {
            AlertDialog(
                onDismissRequest = { confirmDeleteId = null },
                title = { Text("Kalıcı olarak silinsin mi?") },
                text = { Text("\"${recipe.title}\" tamamen silinecek. Bu geri alınamaz.") },
                confirmButton = {
                    TextButton(onClick = { store.deleteForever(id); confirmDeleteId = null }) { Text("Kalıcı olarak sil") }
                },
                dismissButton = { TextButton(onClick = { confirmDeleteId = null }) { Text("Vazgeç") } },
            )
        }
    }
}

@Composable
private fun TrashCard(recipe: Recipe, onRestore: () -> Unit, onDeleteForever: () -> Unit) {
    val daysAgo = recipe.deletedAt?.let {
        TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - it).toInt()
    } ?: 0
    val daysLeft = (RecipeStore.TRASH_DAYS - daysAgo).coerceAtLeast(0)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PistachioPale)
            .padding(start = 18.dp, top = 14.dp, end = 8.dp, bottom = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(recipe.category?.emoji ?: "🍴", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
            Column(Modifier.weight(1f)) {
                Text(recipe.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    (if (daysAgo == 0) "Bugün silindi" else "$daysAgo gün önce silindi") + " · $daysLeft gün kaldı",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(Modifier.align(Alignment.End)) {
            TextButton(onClick = onDeleteForever) {
                Text("Kalıcı sil", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onRestore) { Text("↩ Geri al", color = PistachioDark) }
        }
    }
}
