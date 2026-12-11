package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Recipe
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioDark

@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAte: () -> Unit,
    onRate: (Int) -> Unit,
    onCook: () -> Unit,
    onAddToShopping: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState()),
    ) {
        // Fıstık yeşili başlık alanı
        Column(
            Modifier
                .fillMaxWidth()
                .background(Pistachio, RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .statusBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack)
                Box(Modifier.weight(1f))
                IconButton(onClick = onToggleFavorite) { FavoriteStar(recipe.favorite) }
                TextButton(onClick = onEdit) { Text("Düzenle", color = Ink) }
                TextButton(onClick = onDelete) { Text("🗑️ Sil", color = Ink) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(recipe.title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                Text(recipe.category?.emoji ?: "🍴", fontSize = 48.sp, modifier = Modifier.padding(start = 12.dp))
            }
            val info = recipeInfo(recipe)
            if (info.isNotEmpty()) {
                Text(info, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
            }
            // Dokunarak puan ver
            StarRating(
                rating = recipe.rating,
                size = 30.sp,
                onRate = onRate,
                modifier = Modifier.padding(start = 12.dp, top = 8.dp),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
            ) {
                if (recipe.steps.isNotEmpty()) {
                    // Öne çıkan ana düğme
                    Text(
                        "👩‍🍳  Pişirmeye başla",
                        style = MaterialTheme.typography.labelLarge,
                        color = Paper,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PistachioDark)
                            .clickable(onClick = onCook)
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
                if (recipe.ingredients.isNotEmpty()) ActionPill("🛒  Listeye ekle", onAddToShopping)
                ActionPill("🍽️  Bugün yedim", onAte)
            }
        }

        // Tablette çok geniş satırlar okunaksız olmasın diye içerik ortalanıp sınırlanır.
        Column(
            Modifier
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Section("Malzemeler")
            if (recipe.ingredients.isEmpty()) {
                EmptyNote("Malzeme eklenmemiş.")
            } else {
                recipe.ingredients.forEach { ListLine(marker = "•", text = it) }
            }

            Section("Hazırlanışı")
            if (recipe.steps.isEmpty()) {
                EmptyNote("Adım eklenmemiş.")
            } else {
                recipe.steps.forEachIndexed { i, step -> ListLine(marker = "${i + 1}.", text = step) }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

}

@Composable
private fun ActionPill(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Paper)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    )
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(20.dp))
    Text(title, style = MaterialTheme.typography.titleLarge, color = PistachioDark)
    HorizontalDivider(Modifier.padding(top = 6.dp, bottom = 10.dp))
}

@Composable
private fun ListLine(marker: String, text: String) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Text(marker, modifier = Modifier.width(30.dp), style = MaterialTheme.typography.bodyLarge, color = PistachioDark)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun EmptyNote(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
