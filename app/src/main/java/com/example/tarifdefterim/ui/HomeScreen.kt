package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Category
import com.example.tarifdefterim.data.RecipeStore
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.LocalAppColors
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioLight
import com.example.tarifdefterim.ui.theme.PistachioPale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Ana sayfada bir kartın neyi açtığı: bir çeşit, favoriler ya da çeşidi olmayanlar. */
sealed interface Collection {
    data class Of(val category: Category) : Collection
    data object Favorites : Collection
    data object Uncategorized : Collection
}

private val GridSidePadding = 20.dp

private data class HomeTile(val title: String, val emoji: String, val count: Int, val target: Collection)

@Composable
fun HomeScreen(
    store: RecipeStore,
    backup: BackupActions,
    onOpen: (Collection) -> Unit,
    onSearch: () -> Unit,
    onAdd: () -> Unit,
    onOpenRecipe: (Long) -> Unit,
    onOpenTrash: () -> Unit,
    onPantry: () -> Unit,
) {
    val recipes = store.recipes
    val tiles = buildList {
        Category.entries.forEach { add(HomeTile(it.label, it.emoji, store.count(it), Collection.Of(it))) }
        add(HomeTile("Favoriler", "⭐", recipes.count { it.favorite }, Collection.Favorites))
        val other = store.count(null)
        if (other > 0) add(HomeTile("Diğer", "🍴", other, Collection.Uncategorized))
    }

    Box(Modifier.fillMaxSize().background(Paper)) {
        if (!store.isLoaded) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
            return@Box
        }

        // Geniş ekranda (tablet) hava durumu kartı dairenin sağındaki boşluğa, dar ekranda altına gelir.
        val wide = LocalConfiguration.current.screenWidthDp >= 780
        val weather: @Composable (Modifier) -> Unit = { m ->
            WeatherCard(
                recipes = recipes,
                onOpenCategory = { onOpen(Collection.Of(it)) },
                onOpenRecipe = onOpenRecipe,
                modifier = m,
            )
        }

        val compact = LocalConfiguration.current.screenWidthDp < 600
        LazyVerticalGrid(
            // Telefonda iki sütun, tablette dört.
            columns = GridCells.Adaptive(minSize = if (compact) 140.dp else 170.dp),
            contentPadding = PaddingValues(start = GridSidePadding, end = GridSidePadding, bottom = 120.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CategoryCircleHeader(
                    store = store,
                    backup = backup,
                    onOpen = onOpen,
                    onSearch = onSearch,
                    onPantry = onPantry,
                    onOpenTrash = onOpenTrash,
                    weather = if (wide) weather else null,
                )
            }

            if (!wide) {
                item(span = { GridItemSpan(maxLineSpan) }) { weather(Modifier.fillMaxWidth()) }
            }

            if (recipes.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    InfoCard(
                        text = "Daha önce yedek aldıysan tariflerini geri getirebilirsin.",
                        action = "Yedekten geri yükle",
                        onAction = backup.restore,
                    )
                }
            } else if (store.backupUri == null || store.backupError) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    InfoCard(
                        text = if (store.backupError) {
                            "Yedek dosyasına yazılamadı. Uygulamayı yeniden yüklediysen yedek dosyanı tekrar seç."
                        } else {
                            "Uygulamayı silsen bile tariflerin kaybolmasın: tabletine bir yedek dosyası oluştur."
                        },
                        action = if (store.backupError) "Yedek dosyası seç" else "Yedek oluştur",
                        onAction = if (store.backupError) backup.restore else backup.chooseBackupFile,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Text("Tarifler", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "  (${recipes.size})",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    val trashCount = store.trash.size
                    TextButton(onClick = onOpenTrash) {
                        Text(
                            if (trashCount > 0) "🗑️ $trashCount" else "🗑️",
                            fontSize = 20.sp,
                            color = Ink,
                        )
                    }
                    IconButton(onClick = onAdd) { Text("+", fontSize = 34.sp, color = Ink) }
                }
            }

            items(tiles, key = { it.title }) { tile ->
                CategoryTile(tile, onClick = { onOpen(tile.target) })
            }
        }
    }
}

@Composable
private fun CategoryCircleHeader(
    store: RecipeStore,
    backup: BackupActions,
    onOpen: (Collection) -> Unit,
    onSearch: () -> Unit,
    onPantry: () -> Unit,
    onOpenTrash: () -> Unit,
    weather: (@Composable (Modifier) -> Unit)?,
) {
    var menuOpen by remember { mutableStateOf(false) }
    // Telefonda daire ve yazılar biraz küçülür ki ekrana sığsın.
    val compact = LocalConfiguration.current.screenWidthDp < 600
    val headerHeight = if (compact) 370.dp else 430.dp
    val circleSize = if (compact) 560.dp else 650.dp
    val circleOffsetX = if (compact) (-190).dp else (-190).dp
    val circleOffsetY = if (compact) (-215).dp else (-220).dp
    val rowFont = if (compact) 20.sp else 23.sp
    val labelWidth = if (compact) 180.dp else 215.dp

    // Grid'in yan boşluğunu yok sayıp ekranın kenarına kadar uzansın.
    Box(
        Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val extra = (GridSidePadding * 2).roundToPx()
                val width = constraints.maxWidth + extra
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
            }
            .height(headerHeight)
            .clipToBounds(),
    ) {
        FoodDoodles(
            modifier = Modifier.fillMaxSize().padding(start = if (compact) 250.dp else 300.dp, top = 72.dp),
            seed = 3,
            alpha = 0.4f,
            size = 28.sp,
        )
        // Büyük fıstık yeşili daire
        Box(
            Modifier
                .offset(x = circleOffsetX, y = circleOffsetY)
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .requiredSize(circleSize)
                .clip(CircleShape)
                .background(Pistachio),
        )
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 28.dp, top = 24.dp),
        ) {
            val rowStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = rowFont, lineHeight = rowFont * 1.3f)
            Category.entries.forEach { c ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpen(Collection.Of(c)) }
                        .padding(vertical = 6.dp, horizontal = 6.dp),
                ) {
                    Text(c.label, style = rowStyle, modifier = Modifier.width(labelWidth))
                    Text(
                        "${store.count(c)}",
                        style = rowStyle.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
        if (weather != null) {
            weather(
                Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 64.dp, end = GridSidePadding + 8.dp)
                    .width(310.dp),
            )
        }
        Row(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 8.dp, top = 4.dp),
        ) {
            val roundButton = Modifier.padding(4.dp).clip(CircleShape).background(Paper)
            // Açık / koyu görünüm arasında hızlı geçiş
            val isDark = LocalAppColors.current.isDark
            IconButton(
                onClick = { store.setTheme(if (isDark) RecipeStore.THEME_LIGHT else RecipeStore.THEME_DARK) },
                modifier = roundButton,
            ) { Text(if (isDark) "☀️" else "🌙", fontSize = 22.sp) }
            IconButton(onClick = onPantry, modifier = roundButton) { Text("🥕", fontSize = 22.sp) }
            IconButton(onClick = onSearch, modifier = roundButton) { Text("🔍", fontSize = 22.sp) }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = roundButton) {
                    Text("⋮", fontSize = 26.sp, color = Ink)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("🗑️ Çöp kutusu" + store.trash.size.let { if (it > 0) " ($it)" else "" }) },
                        onClick = { menuOpen = false; onOpenTrash() },
                    )
                    DropdownMenuItem(
                        text = { Text(if (store.backupUri == null) "Yedek dosyası oluştur" else "Yedek dosyasını değiştir") },
                        onClick = { menuOpen = false; backup.chooseBackupFile() },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Görünüm: " + when (store.themeMode) {
                                    RecipeStore.THEME_LIGHT -> "Açık"
                                    RecipeStore.THEME_DARK -> "Koyu"
                                    else -> "Telefona göre"
                                },
                            )
                        },
                        // Telefona göre → Açık → Koyu → Telefona göre
                        onClick = { store.setTheme((store.themeMode + 1) % 3) },
                    )
                    DropdownMenuItem(
                        text = { Text("Yedekten geri yükle") },
                        onClick = { menuOpen = false; backup.restore() },
                    )
                    if (store.backupUri != null) {
                        DropdownMenuItem(
                            text = { Text("Otomatik yedeği kapat") },
                            onClick = { menuOpen = false; store.turnOffBackup() },
                        )
                    }
                    val last = store.lastBackupAt
                    DropdownMenuItem(
                        enabled = false,
                        onClick = {},
                        text = {
                            Text(
                                when {
                                    store.backupUri == null -> "Otomatik yedek kapalı"
                                    store.backupError -> "Son yedek başarısız"
                                    last != null -> "Son yedek: " +
                                        SimpleDateFormat("d MMM HH:mm", Locale.forLanguageTag("tr")).format(Date(last))
                                    else -> "Otomatik yedek açık"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(tile: HomeTile, onClick: () -> Unit) {
    Box(
        Modifier
            .aspectRatio(1.1f)
            .clip(RoundedCornerShape(18.dp))
            .background(PistachioLight)
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(tile.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, lineHeight = 26.sp))
            Text(
                if (tile.count == 0) "Henüz yok" else "${tile.count} tarif",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Büyük, kenardan taşan simge — örnekteki çizimlerin yerinde
        Text(
            tile.emoji,
            fontSize = 72.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 12.dp),
        )
    }
}

@Composable
private fun InfoCard(text: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PistachioPale)
            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 4.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.size(2.dp))
        TextButton(onClick = onAction, modifier = Modifier.align(Alignment.End)) {
            Text(action, color = PistachioDark)
        }
    }
}
