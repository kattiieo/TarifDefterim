package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Recipe
import com.example.tarifdefterim.ui.theme.ButterDeep
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioPale
import kotlin.random.Random

private val DoodleFoods = listOf(
    "🥕", "🧀", "🍅", "🥑", "🐟", "🍋", "🌿", "🥦", "🍄", "🍞", "🥚", "🧄", "🍓", "🥐", "🌶️", "🍆", "🥔", "🍗",
)

/** Örnek tasarımdaki çizim desenine benzeyen, soluk ve dağınık yiyecek süslemesi. */
@Composable
fun FoodDoodles(
    modifier: Modifier = Modifier,
    /** Her simgeye ayrılan kare alan; ekran büyüdükçe simge sayısı artar. */
    cell: Dp = 74.dp,
    seed: Int = 7,
    alpha: Float = 0.32f,
    size: TextUnit = 30.sp,
) {
    BoxWithConstraints(modifier) {
        val columns = (maxWidth / cell).toInt().coerceAtLeast(2)
        val rows = (maxHeight / cell).toInt().coerceAtLeast(1)
        val items = remember(columns, rows, seed) {
            val rnd = Random(seed)
            List(columns * rows) { i ->
                Doodle(
                    col = i % columns,
                    row = i / columns,
                    jitterX = rnd.nextFloat() * 0.5f,
                    jitterY = rnd.nextFloat() * 0.5f,
                    angle = rnd.nextInt(-35, 35).toFloat(),
                    emoji = DoodleFoods[rnd.nextInt(DoodleFoods.size)],
                )
            }
        }
        val cellW = maxWidth / columns
        val cellH = maxHeight / rows
        items.forEach { d ->
            Text(
                d.emoji,
                fontSize = size,
                modifier = Modifier
                    .offset(x = cellW * (d.col + d.jitterX), y = cellH * (d.row + d.jitterY))
                    .rotate(d.angle)
                    .alpha(alpha),
            )
        }
    }
}

private data class Doodle(
    val col: Int,
    val row: Int,
    val jitterX: Float,
    val jitterY: Float,
    val angle: Float,
    val emoji: String,
)

@Composable
fun PistachioButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Pistachio, contentColor = Ink),
        modifier = modifier.height(60.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp))
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    showCategory: Boolean,
    onDelete: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PistachioPale)
            .clickable(onClick = onClick)
            .padding(start = 18.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
    ) {
        Text(recipe.category?.emoji ?: "🍴", fontSize = 30.sp, modifier = Modifier.padding(end = 14.dp))
        Column(Modifier.weight(1f)) {
            Text(recipe.title, style = MaterialTheme.typography.titleMedium)
            val info = recipeInfo(recipe, includeCategory = showCategory)
            if (info.isNotEmpty()) {
                Text(info, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (recipe.rating != null) StarRating(recipe.rating, size = 15.sp)
        }
        IconButton(onClick = onToggleFavorite) { FavoriteStar(recipe.favorite) }
        if (onDelete != null) {
            IconButton(onClick = onDelete) { Text("🗑️", fontSize = 20.sp) }
        }
    }
}

@Composable
fun FavoriteStar(favorite: Boolean) {
    Text(
        // Favori yıldızı yeşil; puan yıldızları sarı, böylece karışmıyor.
        text = if (favorite) "★" else "☆",
        fontSize = 26.sp,
        color = if (favorite) PistachioDark else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * 1-5 yıldız. [onRate] verilirse yıldızlara dokunularak puan verilir
 * (aynı yıldıza tekrar dokunmak puanı kaldırır).
 */
@Composable
fun StarRating(
    rating: Int?,
    modifier: Modifier = Modifier,
    size: TextUnit = 18.sp,
    onRate: ((Int) -> Unit)? = null,
) {
    val filled = ButterDeep
    val empty = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            val on = rating != null && i <= rating
            Text(
                if (on) "★" else "☆",
                fontSize = size,
                color = if (on) filled else empty,
                modifier = if (onRate != null) {
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onRate(i) }
                        .padding(horizontal = 3.dp)
                } else {
                    Modifier
                },
            )
        }
    }
}

@Composable
fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) { Text("←", fontSize = 24.sp) }
}

/** Ortada gösterilen boş durum yazısı. */
@Composable
fun EmptyMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier.padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

fun recipeInfo(recipe: Recipe, includeCategory: Boolean = true): String = listOfNotNull(
    if (includeCategory) recipe.category?.title else null,
    recipe.minutes?.let { "$it dk" },
    recipe.servings?.let { "$it kişilik" },
).joinToString(" · ")
