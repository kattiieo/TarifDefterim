package com.example.tarifdefterim.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Category
import com.example.tarifdefterim.data.Recipe

/**
 * [initial] null ise yeni tarif oluşturulur; yeni tarifte [defaultCategory] önceden seçili gelir.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeEditScreen(
    initial: Recipe?,
    defaultCategory: Category?,
    onBack: () -> Unit,
    onSave: (Recipe) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(initial?.title ?: "") }
    var category by rememberSaveable { mutableStateOf(if (initial != null) initial.category else defaultCategory) }
    var minutes by rememberSaveable { mutableStateOf(initial?.minutes?.toString() ?: "") }
    var servings by rememberSaveable { mutableStateOf(initial?.servings?.toString() ?: "") }
    var ingredients by rememberSaveable { mutableStateOf(initial?.ingredients?.joinToString("\n") ?: "") }
    var steps by rememberSaveable { mutableStateOf(initial?.steps?.joinToString("\n") ?: "") }
    var rating by rememberSaveable { mutableStateOf(initial?.rating) }

    val canSave = title.isNotBlank() && category != null

    fun save() {
        val base = initial ?: Recipe(title = "")
        onSave(
            base.copy(
                title = title.trim(),
                category = category,
                minutes = minutes.trim().toIntOrNull(),
                servings = servings.trim().toIntOrNull(),
                ingredients = ingredients.toLines(),
                steps = steps.toLines(),
                rating = rating,
            ),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initial == null) "Yeni Tarif" else "Tarifi Düzenle") },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    TextButton(onClick = ::save, enabled = canSave) { Text("Kaydet") }
                },
            )
        },
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tarif adı *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = if (category == null) "Yemek çeşidi seç *" else "Yemek çeşidi",
                style = MaterialTheme.typography.titleSmall,
                color = if (category == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Category.entries.forEach { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(c.title) },
                    )
                }
            }
            Text("Puanın", style = MaterialTheme.typography.titleSmall)
            StarRating(
                rating = rating,
                size = 32.sp,
                onRate = { stars -> rating = if (rating == stars) null else stars },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { v -> minutes = v.filter(Char::isDigit).take(4) },
                    label = { Text("Süre (dk)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = servings,
                    onValueChange = { v -> servings = v.filter(Char::isDigit).take(3) },
                    label = { Text("Kaç kişilik") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                label = { Text("Malzemeler") },
                supportingText = { Text("Her satıra bir malzeme yaz") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
            )
            OutlinedTextField(
                value = steps,
                onValueChange = { steps = it },
                label = { Text("Hazırlanışı") },
                supportingText = { Text("Her satıra bir adım yaz") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
            )
        }
    }
}

private fun String.toLines(): List<String> = lines().map { it.trim() }.filter { it.isNotEmpty() }
