package com.example.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalInkDreamsRepository
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@Composable
internal fun AccountBackupDialog(
    userId: String,
    isCloudConnected: Boolean,
    repository: LocalInkDreamsRepository,
    onManualCloudSync: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isBusy by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isBusy = true
        errorMsg = null
        statusMsg = null
        scope.launch {
            val res = repository.exportBackupJson(userId)
            res.onSuccess { json ->
                val writeOk = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                            out.flush()
                        } ?: throw IllegalStateException("Dosya açılamadı.")
                    }
                }
                writeOk.onSuccess {
                    statusMsg = "Yedek dosyası kaydedildi. Para, envanter, mobilyalar, duvarlar ve kitapların güvende."
                }.onFailure { err ->
                    errorMsg = "Dosya kaydedilemedi: ${err.localizedMessage ?: "Bilinmeyen hata"}"
                }
            }.onFailure { err ->
                errorMsg = err.localizedMessage ?: "Yedek oluşturulamadı."
            }
            isBusy = false
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isBusy = true
        errorMsg = null
        statusMsg = null
        scope.launch {
            val readRes = runCatching {
                withContext(Dispatchers.IO) {
                    val maxBytes = 2 * 1024 * 1024
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val buffer = ByteArrayOutputStream()
                        val chunk = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = input.read(chunk)
                            if (read == -1) break
                            total += read
                            if (total > maxBytes) {
                                throw IllegalArgumentException("Yedek dosyası izin verilen boyutu (2 MB) aşıyor.")
                            }
                            buffer.write(chunk, 0, read)
                        }
                        buffer.toString("UTF-8")
                    } ?: throw IllegalStateException("Dosya okunamadı.")
                }
            }
            readRes.onSuccess { rawJson ->
                val importRes = repository.importBackupJson(userId, rawJson)
                importRes.onSuccess { summary ->
                    statusMsg = "Geri yükleme tamamlandı! Bakiye: ${summary.restoredMoney} ₺, " +
                        "Eşya: ${summary.inventoryMerged}, Mobilya: ${summary.furnitureRestored}, " +
                        "Duvar: ${summary.wallsRestored}, Kitap: ${summary.manuscriptsRestored}."
                }.onFailure { err ->
                    errorMsg = err.localizedMessage ?: "Yedek doğrulanamadı."
                }
            }.onFailure { err ->
                errorMsg = err.localizedMessage ?: "Dosya okunamadı."
            }
            isBusy = false
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = InkNavyDeep,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Backup,
                    contentDescription = null,
                    tint = BrassGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Yedekleme & Geri Yükle",
                    color = BrassGold,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Güncelleme, silip yeniden yükleme veya telefon değiştirme durumlarında paran, satın aldığın eşyalar, mobilyalar, duvarlar ve kitapların kaybolmaması için yedek alabilirsin.",
                    color = ParchmentLight.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodySmall
                )
                Surface(
                    color = MarmaraTeal.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, MarmaraTeal.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isCloudConnected) {
                            "Bulut yedekleme aktif: Google hesabınla paran, envanterin ve evin Firebase Firestore'a otomatik yedeklenir."
                        } else {
                            "Yerel hesap kullanıyorsun: Android otomatik yedeği açık. Ek güvence için aşağıdan dosya yedeği alabilirsin."
                        },
                        color = ParchmentLight.copy(alpha = 0.90f),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                if (statusMsg != null) {
                    Surface(
                        color = MarmaraTeal.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusMsg!!,
                            color = ParchmentLight,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
                if (errorMsg != null) {
                    Surface(
                        color = Terracotta.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg!!,
                            color = ParchmentLight,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                if (isCloudConnected && onManualCloudSync != null) {
                    Button(
                        onClick = {
                            errorMsg = null
                            onManualCloudSync()
                            statusMsg = "Bulut yedekleme başlatıldı (para, envanter, mobilyalar ve duvarlar eşitleniyor)."
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarmaraTeal,
                            contentColor = ParchmentLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("backup_cloud_sync_button")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buluta Şimdi Yedekle", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        exportLauncher.launch("ink_and_dreams_yedek.json")
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = InkNavyDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("backup_export_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = InkNavyDeep, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yedek Dosyası Oluştur", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("backup_import_button")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yedekten Geri Yükle", color = BrassGold, fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = "Yedek dosyası şifre veya kurtarma kodu içermez ve bütünlük kontrolü (SHA-256) ile korunur.",
                    color = ParchmentLight.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isBusy,
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Kapat", color = ParchmentLight)
            }
        }
    )
}
