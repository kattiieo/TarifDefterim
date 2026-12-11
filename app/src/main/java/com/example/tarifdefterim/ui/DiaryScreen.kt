package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.CommonDrinks
import com.example.tarifdefterim.data.CommonFoods
import com.example.tarifdefterim.ui.theme.Aqua
import com.example.tarifdefterim.ui.theme.AquaDeep
import com.example.tarifdefterim.ui.theme.Butter
import com.example.tarifdefterim.ui.theme.ButterDeep
import com.example.tarifdefterim.ui.theme.Peach
import com.example.tarifdefterim.ui.theme.PeachDeep
import com.example.tarifdefterim.data.Container
import com.example.tarifdefterim.data.FoodEntry
import com.example.tarifdefterim.data.Meal
import com.example.tarifdefterim.data.RecipeStore
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.Lavender
import com.example.tarifdefterim.ui.theme.LavenderDeep
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.PistachioDeep
import com.example.tarifdefterim.ui.theme.PistachioLight
import com.example.tarifdefterim.ui.theme.Sky
import com.example.tarifdefterim.ui.theme.SkyDeep
import com.example.tarifdefterim.ui.theme.SkyLight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TurkishLocale: Locale = Locale.forLanguageTag("tr")

/** "Bugün, 11 Aralık" / "Dün, 10 Aralık" / "9 Aralık Salı" */
fun dayTitle(date: LocalDate): String {
    val today = LocalDate.now()
    val dayMonth = date.format(DateTimeFormatter.ofPattern("d MMMM", TurkishLocale))
    return when (date) {
        today -> "Bugün, $dayMonth"
        today.minusDays(1) -> "Dün, $dayMonth"
        else -> date.format(DateTimeFormatter.ofPattern("d MMMM EEEE", TurkishLocale))
    }
}

fun formatMl(ml: Int): String = String.format(TurkishLocale, "%,d ml", ml)

/** Kaç bardak ettiğini yarımlık hassasiyetle yazar: "6 bardak", "4,5 bardak". */
fun glasses(ml: Int): String {
    val halves = Math.round(ml * 2.0 / Container.GLASS.ml).toInt()
    val text = if (halves % 2 == 0) "${halves / 2}" else "${halves / 2},5"
    return "$text bardak"
}

@Composable
fun DiaryScreen(
    store: RecipeStore,
    onOpenWater: () -> Unit,
    onOpenRecipe: (Long) -> Unit,
) {
    var dayOffset by rememberSaveable { mutableStateOf(0L) }
    val date = LocalDate.now().plusDays(dayOffset)
    val dateKey = date.toString()
    var addingTo by rememberSaveable { mutableStateOf<Meal?>(null) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }

    val foods = store.foodsOn(dateKey)
    val waterMl = store.drinksOn(dateKey).sumOf { it.ml }

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Column(
            Modifier
                .widthIn(max = 900.dp)
                .align(Alignment.CenterHorizontally),
        ) {
            Spacer(Modifier.height(20.dp))
            Text("Merhaba 👋", style = MaterialTheme.typography.bodyLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    dayTitle(date),
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                RoundIconButton("‹", onClick = { dayOffset-- })
                Spacer(Modifier.size(8.dp))
                RoundIconButton("›", enabled = dayOffset < 0, onClick = { dayOffset++ })
            }
            Spacer(Modifier.height(20.dp))

            // Örnek tasarımdaki gibi iki sütun: solda su, içecekler ve atıştırmalık; sağda ana öğünler.
            // Her öğün kendi tonunda ayrı bir kutu.
            @Composable
            fun Tile(meal: Meal, background: Color, accent: Color) = MealTile(
                meal = meal,
                background = background,
                accent = accent,
                foods = foods,
                onAdd = { addingTo = meal },
                onEntryClick = { deleting = it.id },
                onRecipeClick = onOpenRecipe,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    WaterTile(
                        waterMl = waterMl,
                        goalMl = store.waterGoalMl,
                        onClick = onOpenWater,
                        onAddGlass = { store.addDrink(dateKey, Container.GLASS.ml, Container.GLASS.label) },
                    )
                    Tile(Meal.DRINKS, Aqua, AquaDeep)
                    Tile(Meal.SNACK, Lavender, LavenderDeep)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Tile(Meal.BREAKFAST, Butter, ButterDeep)
                    Tile(Meal.LUNCH, PistachioLight, PistachioDeep)
                    Tile(Meal.DINNER, Peach, PeachDeep)
                }
            }
            Spacer(Modifier.height(110.dp)) // alt menünün altında kalmasın
        }
    }

    addingTo?.let { meal ->
        AddFoodDialog(
            meal = meal,
            store = store,
            onDismiss = { addingTo = null },
            onAdd = { name, recipeId ->
                store.addFood(dateKey, meal, name, recipeId)
                addingTo = null
            },
        )
    }

    deleting?.let { id ->
        val entry = store.foods.firstOrNull { it.id == id }
        if (entry == null) {
            deleting = null
        } else {
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text(entry.name) },
                text = { Text("${entry.meal.label} listesinden çıkarılsın mı?") },
                confirmButton = {
                    TextButton(onClick = { store.deleteFood(id); deleting = null }) { Text("Çıkar") }
                },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text("Vazgeç") } },
            )
        }
    }
}

@Composable
private fun WaterTile(waterMl: Int, goalMl: Int, onClick: () -> Unit, onAddGlass: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(SkyLight)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        TilePill("💧 Su")
        Spacer(Modifier.height(14.dp))
        Text(glasses(waterMl), style = MaterialTheme.typography.headlineSmall)
        Text(
            "${formatMl(waterMl)} / ${formatMl(goalMl)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { (waterMl.toFloat() / goalMl).coerceIn(0f, 1f) },
            color = SkyDeep,
            trackColor = Paper,
            strokeCap = StrokeCap.Round,
            modifier = Modifier.fillMaxWidth().height(8.dp),
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("+1 bardak", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            PlusButton(color = Sky, onClick = onAddGlass)
        }
    }
}

@Composable
private fun MealTile(
    meal: Meal,
    background: Color,
    accent: Color,
    foods: List<FoodEntry>,
    onAdd: () -> Unit,
    onEntryClick: (FoodEntry) -> Unit,
    onRecipeClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        run {
            TilePill("${meal.emoji} ${meal.label}")
            val items = foods.filter { it.meal == meal }
            Column(Modifier.heightIn(min = 40.dp).padding(horizontal = 4.dp)) {
                if (items.isEmpty()) {
                    Text(
                        "Henüz bir şey eklenmedi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items.forEach { entry ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (entry.recipeId != null) onRecipeClick(entry.recipeId) else onEntryClick(entry)
                            }
                            .padding(vertical = 4.dp),
                    ) {
                        Text("•  ", color = accent, style = MaterialTheme.typography.bodyLarge)
                        Text(entry.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(
                            "×",
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onEntryClick(entry) }
                                .padding(horizontal = 8.dp),
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                PlusButton(color = accent, onClick = onAdd)
            }
        }
    }
}

@Composable
fun TilePill(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Paper.copy(alpha = 0.75f))
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

@Composable
fun PlusButton(color: Color, onClick: () -> Unit, size: Int = 48) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text("+", fontSize = 26.sp, color = Ink)
    }
}

@Composable
fun RoundIconButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (enabled) PistachioLight else PistachioLight.copy(alpha = 0.35f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 24.sp, color = if (enabled) Ink else Ink.copy(alpha = 0.3f))
    }
}

/** Öğüne yiyecek ekleme: yaz ya da tariflerinden / sık yenenlerden birine dokun. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFoodDialog(
    meal: Meal,
    store: RecipeStore,
    onDismiss: () -> Unit,
    onAdd: (name: String, recipeId: Long?) -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    val q = text.trim()
    val isDrinks = meal == Meal.DRINKS
    val recipeMatches = store.recipes
        .filter { !isDrinks || it.category == com.example.tarifdefterim.data.Category.DRINK }
        .filter { q.isEmpty() || it.title.contains(q, ignoreCase = true) }
        .sortedWith(compareByDescending<com.example.tarifdefterim.data.Recipe> { Meal.guess(it.category) == meal }.thenBy { it.title })
        .take(8)
    val commonMatches = (if (isDrinks) CommonDrinks else CommonFoods)
        .filter { q.isEmpty() || it.contains(q, ignoreCase = true) }
        .filter { name -> recipeMatches.none { it.title.equals(name, ignoreCase = true) } }
        .take(if (q.isEmpty()) 14 else 10)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${meal.emoji} ${meal.label}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(if (isDrinks) "Ne içtin?" else "Ne yedin?") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (q.isNotEmpty()) onAdd(q, null) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (recipeMatches.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("Tariflerinden", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        recipeMatches.forEach { r ->
                            SuggestionChip(
                                onClick = { onAdd(r.title, r.id) },
                                label = { Text("${r.category?.emoji ?: "🍴"} ${r.title}") },
                            )
                        }
                    }
                }
                if (commonMatches.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(if (isDrinks) "Sık içilenler" else "Sık yenenler", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        commonMatches.forEach { name ->
                            SuggestionChip(onClick = { onAdd(name, null) }, label = { Text(name) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(q, null) }, enabled = q.isNotEmpty()) { Text("Ekle") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}
