package com.example.ui.panels

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun CloudWriterInviteCard(
    writerCode: String,
    penName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var copiedNotice by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Yazar Kodun (Arkadaşına Gönder)",
                style = MaterialTheme.typography.labelLarge,
                color = InkNavy
            )
            Text(
                text = writerCode,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MarmaraTeal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Ink & Dreams Yazar Kodu", writerCode))
                        copiedNotice = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_writer_code_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Yazar kodunu kopyala",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (copiedNotice) "Kopyalandı ✓" else "Kopyala")
                }
                Button(
                    onClick = {
                        val shareText = "Ink & Dreams'te Kadıköy–Moda'da birlikte yazalım! " +
                            "Yazar adım: $penName\n" +
                            "Yazar Kodum: $writerCode\n" +
                            "Moda Meydanı · Sosyal > Yazarlar sekmesinden kodumu yazarak beni arkadaş ekleyebilirsin."
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "Arkadaşını Davet Et"))
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_writer_invite_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Davet paylaş",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Davet Paylaş")
                }
            }
        }
    }
}

@Composable
fun AddFriendByCodeCard(
    isCloudConnected: Boolean,
    onSendFriendRequestByCode: (String, (Result<String>) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var codeInput by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Yazar Kodu veya Mahlas ile Ekle",
                style = MaterialTheme.typography.titleSmall,
                color = InkNavy
            )
            Text(
                text = if (isCloudConnected) {
                    "Farklı şehirdeki arkadaşının yazar kodunu yapıştırıp doğrudan arkadaşlık isteği gönder."
                } else {
                    "Çevrimiçi kodla ekleme için girişte Google ile bağlan veya aynı Wi-Fi'dan eşleş."
                },
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = {
                        if (it.length <= 128) {
                            codeInput = it
                            statusMessage = null
                        }
                    },
                    placeholder = { Text("Yazar kodu veya mahlas") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("friend_code_input")
                )
                Button(
                    onClick = {
                        val trimmed = codeInput.trim()
                        if (trimmed.isEmpty() || isSending) return@Button
                        isSending = true
                        statusMessage = null
                        onSendFriendRequestByCode(trimmed) { result ->
                            isSending = false
                            result.onSuccess { msg ->
                                isError = false
                                statusMessage = msg
                                codeInput = ""
                            }.onFailure { err ->
                                isError = true
                                statusMessage = err.localizedMessage ?: "Yazar bulunamadı."
                            }
                        }
                    },
                    enabled = codeInput.isNotBlank() && !isSending,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_friend_by_code_button")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = SurfaceWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = "Arkadaş ekle",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ekle")
                    }
                }
            }
            statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isError) Terracotta else ModaSage
                )
            }
        }
    }
}
