package com.example.tarifdefterim.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.tarifdefterim.data.Category
import com.example.tarifdefterim.data.Recipe
import com.example.tarifdefterim.data.Weather
import com.example.tarifdefterim.data.WeatherService
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioPale
import kotlinx.coroutines.launch
import java.util.Calendar

/** Ekranlar arasında gidip gelince her seferinde yeniden indirilmesin diye son sonuç burada tutulur. */
private object WeatherCache {
    var weather by mutableStateOf<Weather?>(null)
    var loading by mutableStateOf(false)
    var failed by mutableStateOf(false)
    var fetchedAt = 0L
}

private const val REFRESH_MS = 30 * 60 * 1000L

@Composable
fun WeatherCard(
    recipes: List<Recipe>,
    onOpenCategory: (Category) -> Unit,
    onOpenRecipe: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }

    fun refresh(force: Boolean = false) {
        if (WeatherCache.loading) return
        if (!force && WeatherCache.weather != null && System.currentTimeMillis() - WeatherCache.fetchedAt < REFRESH_MS) return
        WeatherCache.loading = true
        scope.launch {
            WeatherService.fetch(context)
                .onSuccess {
                    WeatherCache.weather = it
                    WeatherCache.failed = false
                    WeatherCache.fetchedAt = System.currentTimeMillis()
                }
                .onFailure { WeatherCache.failed = true }
            WeatherCache.loading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) refresh(force = true)
    }

    LaunchedEffect(hasPermission) { if (hasPermission) refresh() }

    Column(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(PistachioPale)
            .padding(20.dp),
    ) {
        val weather = WeatherCache.weather
        when {
            !hasPermission -> {
                Text("🌤️  Bugün ne pişirsem?", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Havaya göre yemek önerisi için yaklaşık konumuna izin ver.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = { permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }) {
                    Text("Konum izni ver", color = PistachioDark)
                }
            }

            weather == null && WeatherCache.loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = PistachioDark)
                    Text("  Hava durumuna bakılıyor…", style = MaterialTheme.typography.bodyLarge)
                }
            }

            weather == null -> {
                Text("🌤️  Hava durumu alınamadı", style = MaterialTheme.typography.titleMedium)
                Text(
                    "İnternet ve konumun açık olduğundan emin ol.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = { refresh(force = true) }) { Text("Tekrar dene", color = PistachioDark) }
            }

            else -> WeatherContent(weather, recipes, onOpenCategory, onOpenRecipe)
        }
    }
}

@Composable
private fun WeatherContent(
    weather: Weather,
    recipes: List<Recipe>,
    onOpenCategory: (Category) -> Unit,
    onOpenRecipe: (Long) -> Unit,
) {
    val suggestion = WeatherService.suggest(weather)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(WeatherService.emoji(weather), fontSize = 52.sp)
        Column(Modifier.padding(start = 14.dp)) {
            Text(
                "${weather.temperature}°",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, lineHeight = 48.sp),
            )
            Text(
                listOfNotNull(weather.city, WeatherService.description(weather.code).ifEmpty { null }).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    Text(suggestion.message, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal), color = Ink)
    Spacer(Modifier.height(8.dp))

    // Kullanıcının kendi tariflerinden, gün boyu aynı kalan bir öneri (favoriler önce).
    val candidates = recipes.filter { it.category == suggestion.category }
        .sortedWith(compareByDescending<Recipe> { it.favorite }.thenBy { it.title.lowercase() })
    val pick = candidates.takeIf { it.isNotEmpty() }
        ?.let { it[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % it.size] }

    if (pick != null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable { onOpenRecipe(pick.id) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(suggestion.category.emoji, fontSize = 24.sp)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text("Senin tariflerinden", style = MaterialTheme.typography.labelMedium, color = PistachioDark)
                Text(pick.title, style = MaterialTheme.typography.titleMedium)
            }
            Text("→", fontSize = 20.sp)
        }
    } else {
        TextButton(onClick = { onOpenCategory(suggestion.category) }) {
            Text("${suggestion.category.title} bölümüne git  →", color = PistachioDark)
        }
    }
}
