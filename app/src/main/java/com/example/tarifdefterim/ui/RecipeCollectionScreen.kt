package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.FilterChip
import com.example.tarifdefterim.data.Recipe
import com.example.tarifdefterim.data.normalizedTr
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioPale

/** Bir çeşidin (ya da favorilerin) tarif listesi. */
@Composable
fun RecipeCollectionScreen(
    title: String,
    emoji: String,
    recipes: List<Recipe>,
    showCategory: Boolean,
    emptyText: String,
    onBack: () -> Unit,
    onRecipeClick: (Long) -> Unit,
    onAdd: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Paper)) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Pistachio, RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .statusBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 20.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BackButton(onBack)
                    Box(Modifier.weight(1f))
                    IconButton(onClick = onAdd) { Text("+", fontSize = 34.sp, color = Ink) }
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                    Text(emoji, fontSize = 44.sp, modifier = Modifier.padding(end = 16.dp))
                }
                Text(
                    "${recipes.size} tarif",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 16.dp),
                )
            }
        }
        RecipeGrid(
            recipes = recipes.sortedBy { it.title.lowercase() },
            showCategory = showCategory,
            emptyText = emptyText,
            onRecipeClick = onRecipeClick,
            onToggleFavorite = onToggleFavorite,
            onDelete = onDelete,
        )
    }
}

/** Bir tarif ve elimizdeki malzemelerden hangilerinin onda geçtiği. */
private data class PantryMatch(val recipe: Recipe, val matched: List<String>)

/** "havuç, patates" gibi yazılanları tek tek malzemelere ayırır. */
private fun pantryTerms(text: String): List<String> = text
    .split(Regex("[,;\\n]+|\\s+"))
    .map { it.normalizedTr() }
    .filter { it.length >= 2 && it != "ve" && it != "ile" }
    .distinct()

/** Malzeme satırında terim geçiyor mu? "patatesi", "havuçlar" gibi ekleri de yakalar. */
private fun ingredientHas(line: String, term: String): Boolean {
    val l = line.normalizedTr()
    // "un" gibi kısa kelimeler başka kelimelerin içinde yanlış eşleşmesin.
    if (term.length >= 3 && l.contains(term)) return true
    val stem = if (term.length >= 6) term.dropLast(2) else term
    return l.split(Regex("[^\\p{L}]+")).any { word -> word.startsWith(stem) || (word.length >= 4 && term.startsWith(word)) }
}

/** Tüm tariflerde arama: tarif adına göre ya da "evde ne var?" (malzemelere göre). */
@Composable
fun SearchScreen(
    recipes: List<Recipe>,
    onBack: () -> Unit,
    onRecipeClick: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    startInPantry: Boolean = false,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var pantryMode by rememberSaveable { mutableStateOf(startInPantry) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    val results = if (query.isBlank()) emptyList() else recipes
        .filter { r ->
            r.title.contains(query, ignoreCase = true) ||
                r.ingredients.any { it.contains(query, ignoreCase = true) }
        }
        .sortedBy { it.title.lowercase() }

    val terms = pantryTerms(query)
    val pantryResults = if (!pantryMode || terms.isEmpty()) emptyList() else recipes
        .map { r -> PantryMatch(r, terms.filter { t -> r.ingredients.any { ingredientHas(it, t) } }) }
        .filter { it.matched.isNotEmpty() }
        // En çok malzemesi tutan üstte; eşitse malzemesi az (kolay) olan önce.
        .sortedWith(compareByDescending<PantryMatch> { it.matched.size }.thenBy { it.recipe.ingredients.size }.thenBy { it.recipe.title })

    Column(Modifier.fillMaxSize().background(Paper).imePadding()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.statusBarsPadding().padding(start = 4.dp, end = 16.dp, top = 8.dp),
        ) {
            BackButton(onBack)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (pantryMode) "Evdeki malzemeler (ör. havuç, patates)" else "Tarif veya malzeme ara") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = PistachioPale,
                    focusedContainerColor = PistachioPale,
                ),
                modifier = Modifier.weight(1f).focusRequester(focus),
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 60.dp, end = 16.dp, top = 10.dp),
        ) {
            FilterChip(
                selected = !pantryMode,
                onClick = { pantryMode = false },
                label = { Text("🔍  Tarif ara") },
            )
            FilterChip(
                selected = pantryMode,
                onClick = { pantryMode = true },
                label = { Text("🥕  Evde ne var?") },
            )
        }
        if (!pantryMode) {
            RecipeGrid(
                recipes = results,
                showCategory = true,
                emptyText = if (query.isBlank()) "Aramak istediğin tarifi ya da\nmalzemeyi yaz (ör. \"un\", \"mercimek\")" else "Aramana uyan tarif bulunamadı.",
                onRecipeClick = onRecipeClick,
                onToggleFavorite = onToggleFavorite,
                onDelete = onDelete,
            )
        } else if (pantryResults.isEmpty()) {
            EmptyMessage(
                if (terms.isEmpty()) "Evde olan malzemeleri yaz,\nonlarla yapabileceğin tarifleri göstereyim.\n(ör. \"havuç, patates, soğan\")"
                else "Bu malzemelerle eşleşen tarif bulunamadı.",
                Modifier.fillMaxSize(),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 320.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            ) {
                items(pantryResults, key = { it.recipe.id }) { match ->
                    Column {
                        val all = match.matched.size == terms.size
                        Text(
                            (if (all) "✓ Hepsi var: " else "✓ ${match.matched.size}/${terms.size}: ") +
                                match.matched.joinToString(", "),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (all) PistachioDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp),
                        )
                        RecipeCard(
                            recipe = match.recipe,
                            onClick = { onRecipeClick(match.recipe.id) },
                            onToggleFavorite = { onToggleFavorite(match.recipe.id) },
                            showCategory = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeGrid(
    recipes: List<Recipe>,
    showCategory: Boolean,
    emptyText: String,
    onRecipeClick: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    if (recipes.isEmpty()) {
        EmptyMessage(emptyText, Modifier.fillMaxSize())
        return
    }
    // Telefonda tek sütun, tablette yan yana iki-üç sütun.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
        items(recipes, key = { it.id }) { recipe ->
            RecipeCard(
                recipe = recipe,
                onClick = { onRecipeClick(recipe.id) },
                onToggleFavorite = { onToggleFavorite(recipe.id) },
                showCategory = showCategory,
                onDelete = { onDelete(recipe.id) },
            )
        }
    }
}
