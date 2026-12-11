package com.example.tarifdefterim.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.tarifdefterim.data.RecipeStore
import kotlinx.coroutines.launch

class BackupActions(
    /** Tablette bir yedek dosyası oluşturur; sonraki her değişiklik oraya da yazılır. */
    val chooseBackupFile: () -> Unit,
    /** Daha önce alınmış bir yedek dosyasından tarifleri geri yükler. */
    val restore: () -> Unit,
)

@Composable
fun rememberBackupActions(store: RecipeStore, onRestored: () -> Unit = {}): BackupActions {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val createLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            store.setBackupFile(uri)
            Toast.makeText(context, "Otomatik yedek açıldı", Toast.LENGTH_SHORT).show()
        }
    }

    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                store.restoreFrom(uri)
                    .onSuccess { count ->
                        Toast.makeText(context, "$count tarif geri yüklendi", Toast.LENGTH_SHORT).show()
                        onRestored()
                    }
                    .onFailure {
                        Toast.makeText(context, "Bu dosya okunamadı. Tarif Defterim yedeği mi?", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    return remember(createLauncher, openLauncher) {
        BackupActions(
            chooseBackupFile = { createLauncher.launch("TarifDefterim-yedek.json") },
            restore = { openLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) },
        )
    }
}
