package com.example.tarifdefterim.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tarifdefterim.ui.theme.Paper
import com.example.tarifdefterim.ui.theme.PistachioDark

@Composable
fun WelcomeScreen(onStart: () -> Unit, onRestore: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(Modifier.padding(start = 40.dp, end = 40.dp, top = 72.dp)) {
            Text("Kişisel\nTarif\nDefterin", style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, lineHeight = 52.sp))
            Spacer(Modifier.height(16.dp))
            Text(
                "Tariflerini düzenli ve\nhep elinin altında sakla",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 28.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Yazı ile düğme arasındaki boşluğu yiyecek deseni doldurur.
        FoodDoodles(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            seed = 11,
            alpha = 0.6f,
            size = 34.sp,
        )
        PistachioButton(
            text = "Hadi Başlayalım",
            onClick = onStart,
            modifier = Modifier
                .padding(horizontal = 40.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally),
        )
        TextButton(onClick = onRestore, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp)) {
            Text("Yedekten geri yükle", color = PistachioDark)
        }
    }
}
