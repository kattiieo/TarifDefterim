package com.example.tarifdefterim.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.data.Container
import com.example.tarifdefterim.data.DrinkEntry
import com.example.tarifdefterim.data.RecipeStore
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.PistachioDark
import com.example.tarifdefterim.ui.theme.PistachioLight
import com.example.tarifdefterim.ui.theme.Sky
import com.example.tarifdefterim.ui.theme.SkyDeep
import com.example.tarifdefterim.ui.theme.SkyLight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.Instant
import java.time.ZoneId

@Composable
fun WaterScreen(store: RecipeStore) {
    val today = LocalDate.now().toString()
    val drinks = store.drinksOn(today)
    val total = drinks.sumOf { it.ml }
    val goal = store.waterGoalMl
    var customOpen by rememberSaveable { mutableStateOf(false) }
    var goalOpen by rememberSaveable { mutableStateOf(false) }
    val compact = LocalConfiguration.current.screenWidthDp < 600

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Column(Modifier.widthIn(max = 900.dp).align(Alignment.CenterHorizontally)) {
            Spacer(Modifier.height(20.dp))
            Text("Su Takibi", style = MaterialTheme.typography.headlineMedium)
            Text(dayTitle(LocalDate.now()), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))

            // Bugünkü toplam
            Row(verticalAlignment = Alignment.Bottom) {
                Text(glasses(total), style = MaterialTheme.typography.displaySmall.copy(fontSize = if (compact) 34.sp else 42.sp))
                Spacer(Modifier.width(12.dp))
                Text(
                    "${formatMl(total)} / ${formatMl(goal)}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Text(
                when {
                    total >= goal -> "Bugünkü hedefine ulaştın! 🎉"
                    else -> "Hedefe ${glasses(goal - total)} (${formatMl(goal - total)}) kaldı"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = PistachioDark,
            )
            TextButton(onClick = { goalOpen = true }) { Text("Günlük hedef: ${formatMl(goal)}  ✎", color = PistachioDark) }
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 14.dp else 32.dp)) {
                // Şişe, sütun genişliğine sığacak ama 560 dp'yi geçmeyecek boyutta çizilir.
                BoxWithConstraints(Modifier.weight(if (compact) 0.9f else 1f), contentAlignment = Alignment.TopCenter) {
                    val bottleHeight = minOf(maxWidth / 0.46f, 560.dp)
                    WaterBottle(
                        totalMl = total,
                        goalMl = goal,
                        modifier = Modifier
                            .height(bottleHeight)
                            .width(bottleHeight * 0.46f),
                    )
                }
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Ne kadar içtin?", style = MaterialTheme.typography.titleMedium)
                    Container.entries.forEach { c ->
                        ContainerCard(
                            emoji = c.emoji,
                            title = if (c == Container.GLASS) "1 Bardak" else c.label,
                            subtitle = formatMl(c.ml),
                            onClick = { store.addDrink(today, c.ml, c.label) },
                        )
                    }
                    ContainerCard(
                        emoji = "✏️",
                        title = "Başka miktar",
                        subtitle = "ml olarak yaz",
                        onClick = { customOpen = true },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Bugün içtiklerin", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            if (drinks.isEmpty()) {
                Text(
                    "Henüz bir şey eklemedin. Yukarıdan bir bardağa dokun.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            drinks.asReversed().forEach { DrinkRow(it, onDelete = { store.deleteDrink(it.id) }) }
            Spacer(Modifier.height(110.dp)) // alt menünün altında kalmasın
        }
    }

    if (customOpen) {
        NumberDialog(
            title = "Kaç ml içtin?",
            initial = "",
            onDismiss = { customOpen = false },
            onConfirm = { ml ->
                if (ml in 1..5000) store.addDrink(today, ml, null)
                customOpen = false
            },
        )
    }
    if (goalOpen) {
        NumberDialog(
            title = "Günlük su hedefi (ml)",
            initial = goal.toString(),
            onDismiss = { goalOpen = false },
            onConfirm = { ml ->
                store.setWaterGoal(ml)
                goalOpen = false
            },
        )
    }
}

@Composable
private fun ContainerCard(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SkyLight)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(emoji, fontSize = 28.sp)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PlusButton(color = Sky, onClick = onClick, size = 40)
    }
}

@Composable
private fun DrinkRow(entry: DrinkEntry, onDelete: () -> Unit) {
    val time = Instant.ofEpochMilli(entry.time).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("HH:mm"))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SkyLight.copy(alpha = 0.6f))
            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
    ) {
        Text(time, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            entry.label?.let { if (it == Container.GLASS.label) "1 Bardak" else it } ?: "Su",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(start = 14.dp),
        )
        Text(formatMl(entry.ml), style = MaterialTheme.typography.bodyLarge)
        Text(
            "×",
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(start = 6.dp)
                .clip(CircleShape)
                .clickable(onClick = onDelete)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

/** Örnek tasarımdaki gibi dolan şişe; çizgiler hedefin dörtte biri aralıklarla. */
@Composable
private fun WaterBottle(totalMl: Int, goalMl: Int, modifier: Modifier = Modifier) {
    val fraction by animateFloatAsState(
        targetValue = (totalMl.toFloat() / goalMl).coerceIn(0f, 1.08f),
        animationSpec = tween(700),
        label = "water",
    )
    // Gövdenin düz kısmı: yüksekliğin %28'inden dibe kadar. Hedef bu aralığa yayılır.
    val fillTop = 0.28f
    val bodyColor = SkyLight
    val waterColor = Sky
    val capColor = SkyDeep
    BoxWithConstraints(modifier) {
        val h = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val hh = size.height
            val neckL = w * 0.30f
            val neckR = w * 0.70f
            val bodyL = w * 0.03f
            val bodyR = w * 0.97f
            val r = w * 0.16f
            val neckTop = hh * 0.085f
            val bottle = Path().apply {
                moveTo(neckL, neckTop)
                lineTo(neckL, hh * 0.13f)
                cubicTo(neckL, hh * 0.19f, bodyL, hh * 0.18f, bodyL, hh * 0.27f)
                lineTo(bodyL, hh - r)
                quadraticTo(bodyL, hh, bodyL + r, hh)
                lineTo(bodyR - r, hh)
                quadraticTo(bodyR, hh, bodyR, hh - r)
                lineTo(bodyR, hh * 0.27f)
                cubicTo(bodyR, hh * 0.18f, neckR, hh * 0.19f, neckR, hh * 0.13f)
                lineTo(neckR, neckTop)
                close()
            }
            drawPath(bottle, bodyColor)
            val waterTop = hh - fraction * (hh * (1f - fillTop))
            clipPath(bottle) {
                drawRect(waterColor, topLeft = Offset(0f, waterTop), size = Size(w, hh - waterTop))
            }
            // Kapak
            val capW = w * 0.46f
            drawRoundRect(
                capColor,
                topLeft = Offset((w - capW) / 2f, 0f),
                size = Size(capW, neckTop + 6f),
                cornerRadius = CornerRadius(14f, 14f),
            )
            // Ölçü çizgileri
            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { f ->
                val y = hh - f * (hh * (1f - fillTop))
                drawLine(
                    color = capColor.copy(alpha = 0.45f),
                    start = Offset(w * 0.40f, y),
                    end = Offset(w * 0.88f, y),
                    strokeWidth = 3f,
                    pathEffect = dash,
                )
            }
        }
        // Çizgi etiketleri
        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { f ->
            val y = h * (1f - f * (1f - fillTop))
            Text(
                formatMl((goalMl * f).toInt()),
                fontSize = 11.sp,
                modifier = Modifier
                    .offset(x = maxWidth * 0.07f, y = y - 11.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PistachioLight)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun NumberDialog(title: String, initial: String, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    val value = text.toIntOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { v -> text = v.filter(Char::isDigit).take(4) },
                suffix = { Text("ml") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(onClick = { value?.let(onConfirm) }, enabled = value != null && value > 0) { Text("Tamam") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}
