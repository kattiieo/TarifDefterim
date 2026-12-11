package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.Pistachio

enum class Tab(val label: String, val emoji: String) {
    RECIPES("Tarifler", "📖"),
    DIARY("Günlük", "📝"),
    WATER("Su", "💧"),
    SHOPPING("Liste", "🛒"),
}

/** Örnek tasarımdaki gibi altta yüzen, yuvarlak köşeli menü. */
@Composable
fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = Paper,
        shadowElevation = 10.dp,
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
            .widthIn(max = 560.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(8.dp),
        ) {
            Tab.entries.forEach { tab ->
                val isSelected = tab == selected
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isSelected) Pistachio else Color.Transparent)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                ) {
                    Text(tab.emoji, fontSize = 20.sp)
                    Text(tab.label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp))
                }
            }
        }
    }
}
