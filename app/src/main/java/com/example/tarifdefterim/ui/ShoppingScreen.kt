package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.RecipeStore
import com.example.tarifdefterim.data.ShoppingItem
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioPale

/** Markette tik atılan alışveriş listesi. */
@Composable
fun ShoppingScreen(store: RecipeStore) {
    val toBuy = store.shopping.filterNot { it.checked }
    val bought = store.shopping.filter { it.checked }
    var newText by rememberSaveable { mutableStateOf("") }
    var confirmClear by rememberSaveable { mutableStateOf(false) }

    fun addTyped() {
        store.addShoppingItem(newText)
        newText = ""
    }

    Column(Modifier.fillMaxSize().background(Paper).imePadding()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Pistachio, RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .statusBarsPadding()
                .padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Alışveriş Listesi", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        when {
                            store.shopping.isEmpty() -> "Liste boş"
                            toBuy.isEmpty() -> "Hepsi alındı 🎉"
                            else -> "${toBuy.size} şey alınacak"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Text("🛒", fontSize = 44.sp, modifier = Modifier.padding(end = 12.dp))
            }
            if (store.shopping.isNotEmpty()) {
                Row(Modifier.padding(top = 4.dp)) {
                    if (bought.isNotEmpty()) {
                        TextButton(onClick = store::clearCheckedShopping) { Text("Alınanları temizle", color = Ink) }
                    }
                    TextButton(onClick = { confirmClear = true }) { Text("Listeyi sil", color = Ink) }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().align(Alignment.CenterHorizontally),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newText,
                        onValueChange = { newText = it },
                        placeholder = { Text("Listeye ekle (ör. ekmek)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { addTyped() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = PistachioPale,
                            focusedContainerColor = PistachioPale,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = ::addTyped,
                        enabled = newText.isNotBlank(),
                        modifier = Modifier.padding(start = 8.dp).clip(CircleShape).background(Pistachio),
                    ) { Text("+", fontSize = 28.sp, color = Ink) }
                }
            }

            if (store.shopping.isEmpty()) {
                item {
                    Text(
                        "Bir tarifin sayfasındaki \"🛒 Listeye ekle\" ile malzemeleri buraya ekleyebilir " +
                            "ya da yukarıdan kendin yazabilirsin.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 24.dp, start = 8.dp, end = 8.dp),
                    )
                }
            }

            items(toBuy, key = { it.id }) { item ->
                ShoppingRow(item, onToggle = { store.toggleShopping(item.id) }, onDelete = { store.deleteShopping(item.id) })
            }

            if (bought.isNotEmpty()) {
                item {
                    Text(
                        "Alındı (${bought.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = PistachioDark,
                        modifier = Modifier.padding(top = 16.dp, start = 4.dp),
                    )
                }
                items(bought, key = { it.id }) { item ->
                    ShoppingRow(item, onToggle = { store.toggleShopping(item.id) }, onDelete = { store.deleteShopping(item.id) })
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Liste silinsin mi?") },
            text = { Text("Listedeki ${store.shopping.size} satırın hepsi silinecek.") },
            confirmButton = {
                TextButton(onClick = { store.clearAllShopping(); confirmClear = false }) { Text("Sil") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Vazgeç") } },
        )
    }
}

@Composable
private fun ShoppingRow(item: ShoppingItem, onToggle: () -> Unit, onDelete: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (item.checked) Paper else PistachioPale)
            .clickable(onClick = onToggle)
            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
    ) {
        // Yuvarlak tik kutusu
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (item.checked) PistachioDark else Paper)
                .border(2.dp, PistachioDark, CircleShape),
        ) {
            if (item.checked) Text("✓", color = Paper, fontSize = 16.sp)
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(
                item.text,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant else Ink,
            )
            item.recipeTitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onDelete) {
            Text("✕", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
