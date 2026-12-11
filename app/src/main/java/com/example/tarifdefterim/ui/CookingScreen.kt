package com.example.tarifdefterim.ui

import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Recipe
import com.example.tarifdefterim.ui.theme.ButterDeep
import com.example.tarifdefterim.ui.theme.Ink
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioLight
import com.example.tarifdefterim.ui.theme.PistachioPale
import kotlinx.coroutines.delay

/** Adımda geçen süreleri bulur: "25-30 dakika" → [25, 30], "1 saat" → [60]. */
internal fun findMinutes(step: String): List<Int> {
    val range = Regex("""(\d+)\s*(?:-|–|ile)\s*(\d+)\s*(dakika|dk|saat)""", RegexOption.IGNORE_CASE)
    val single = Regex("""(\d+)\s*(dakika|dk|saat)""", RegexOption.IGNORE_CASE)
    fun toMin(n: String, unit: String) = n.toInt() * if (unit.lowercase().startsWith("saat")) 60 else 1
    val found = mutableListOf<Int>()
    var rest = step
    range.findAll(step).forEach { m ->
        found += toMin(m.groupValues[1], m.groupValues[3])
        found += toMin(m.groupValues[2], m.groupValues[3])
        rest = rest.replace(m.value, " ")
    }
    single.findAll(rest).forEach { m -> found += toMin(m.groupValues[1], m.groupValues[2]) }
    return found.filter { it in 1..600 }.distinct()
}

private fun formatClock(ms: Long): String {
    val total = (ms.coerceAtLeast(0) + 999) / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

/** Tarifi büyük yazıyla adım adım gösterir; ekran kararmaz, süreli adımlarda zamanlayıcı kurulur. */
@Composable
fun CookingScreen(recipe: Recipe, onClose: () -> Unit) {
    val steps = recipe.steps
    var index by rememberSaveable { mutableStateOf(0) } // steps.size = "afiyet olsun" sayfası
    var showIngredients by rememberSaveable { mutableStateOf(false) }

    // Zamanlayıcı: bitiş anı tutulur, böylece ekran dönse de süre doğru kalır.
    var timerEnd by rememberSaveable { mutableStateOf<Long?>(null) }
    var timerLabel by rememberSaveable { mutableStateOf("") }
    var ringing by rememberSaveable { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Pişirirken ekran kararmasın.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val context = LocalContext.current
    val ringtone: Ringtone? = remember {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        RingtoneManager.getRingtone(context, uri)?.apply {
            audioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) isLooping = true
        }
    }
    DisposableEffect(Unit) { onDispose { ringtone?.stop() } }

    LaunchedEffect(timerEnd) {
        val end = timerEnd ?: return@LaunchedEffect
        while (true) {
            now = System.currentTimeMillis()
            if (now >= end) {
                timerEnd = null
                ringing = true
                break
            }
            delay(250)
        }
    }
    LaunchedEffect(ringing) {
        if (ringing) ringtone?.play() else ringtone?.stop()
    }

    val compact = LocalConfiguration.current.screenWidthDp < 600
    val finished = index >= steps.size

    Column(Modifier.fillMaxSize().background(Paper)) {
        // Üst bar
        Column(
            Modifier
                .fillMaxWidth()
                .background(Pistachio, RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .statusBarsPadding()
                .padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onClose) { Text("✕  Kapat", color = Ink, fontSize = 17.sp) }
                Box(Modifier.weight(1f))
                if (recipe.ingredients.isNotEmpty()) {
                    TextButton(onClick = { showIngredients = true }) { Text("🥕 Malzemeler", color = Ink, fontSize = 17.sp) }
                }
            }
            Text(
                recipe.title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            // Adım ilerleme çubuğu
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
            ) {
                steps.indices.forEach { i ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (i <= index) PistachioDark else PistachioPale)
                            .clickable { index = i },
                    )
                }
            }
        }

        // Çalışan zamanlayıcı
        val end = timerEnd
        if (end != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp)
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(20.dp))
                    .background(ButterDeep.copy(alpha = 0.35f))
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            ) {
                Text("⏱", fontSize = 26.sp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(
                        formatClock(end - now),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(timerLabel, style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = { timerEnd = end + 60_000 }) { Text("+1 dk", color = Ink) }
                TextButton(onClick = { timerEnd = null }) { Text("Durdur", color = Ink) }
            }
        }

        // Adım metni
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 760.dp),
            ) {
                if (finished) {
                    Text("🎉", fontSize = 80.sp)
                    Text(
                        "Afiyet olsun!",
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    Text(
                        "Beğendiysen tarif sayfasından yıldız vermeyi unutma.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                } else {
                    Text(
                        "Adım ${index + 1} / ${steps.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = PistachioDark,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        steps[index],
                        fontSize = if (compact) 24.sp else 32.sp,
                        lineHeight = if (compact) 34.sp else 46.sp,
                        textAlign = TextAlign.Center,
                        color = Ink,
                    )
                    val minutes = findMinutes(steps[index])
                    if (minutes.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 28.dp),
                        ) {
                            minutes.forEach { m ->
                                Text(
                                    "⏱  $m dk zamanlayıcı",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(PistachioLight)
                                        .clickable {
                                            timerLabel = "Adım ${index + 1} · $m dakika"
                                            now = System.currentTimeMillis()
                                            timerEnd = now + m * 60_000L
                                        }
                                        .padding(horizontal = 22.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Alt düğmeler
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
        ) {
            BigButton(
                text = "‹  Önceki",
                enabled = index > 0,
                background = PistachioPale,
                textColor = Ink,
                modifier = Modifier.weight(1f),
                onClick = { index-- },
            )
            if (finished) {
                BigButton("Kapat", true, PistachioDark, Paper, Modifier.weight(1f), onClose)
            } else {
                BigButton(
                    text = if (index == steps.lastIndex) "Bitti  ✓" else "Sonraki  ›",
                    enabled = true,
                    background = PistachioDark,
                    textColor = Paper,
                    modifier = Modifier.weight(1f),
                    onClick = { index++ },
                )
            }
        }
    }

    if (showIngredients) {
        AlertDialog(
            onDismissRequest = { showIngredients = false },
            title = { Text("Malzemeler") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    recipe.ingredients.forEach {
                        Text("•  $it", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showIngredients = false }) { Text("Tamam") } },
        )
    }

    if (ringing) {
        AlertDialog(
            onDismissRequest = { ringing = false },
            icon = { Text("⏰", fontSize = 44.sp) },
            title = { Text("Süre doldu!") },
            text = { Text(timerLabel) },
            confirmButton = { TextButton(onClick = { ringing = false }) { Text("Tamam") } },
        )
    }
}

@Composable
private fun BigButton(
    text: String,
    enabled: Boolean,
    background: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(if (enabled) background else background.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Text(
            text,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) textColor else textColor.copy(alpha = 0.5f),
        )
    }
}
