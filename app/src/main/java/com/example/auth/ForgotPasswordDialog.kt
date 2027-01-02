package com.example.auth

import android.util.Patterns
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalInkDreamsRepository
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
internal fun RecoveryCodeNoticeDialog(
    recoveryCode: String,
    username: String,
    isRotation: Boolean = false,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {},
        containerColor = InkNavyDeep,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = BrassGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (isRotation) "Yeni Kurtarma Kodun" else "Kurtarma Kodunu Kaydet",
                    color = BrassGold,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isRotation) {
                        "Eski kurtarma kodun güvenlik amacıyla iptal edildi. Bir sonraki şifre sıfırlama için bu yeni kodu güvenli bir yere not al:"
                    } else {
                        "“$username” hesabının şifresini unutursan internet olmadan bu tek kullanımlık kodla geri alabilirsin. Lütfen güvenli bir yere kaydet:"
                    },
                    color = ParchmentLight.copy(alpha = 0.90f),
                    style = MaterialTheme.typography.bodySmall
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MarmaraTeal.copy(alpha = 0.25f),
                    border = BorderStroke(1.5.dp, BrassGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = recoveryCode,
                        color = ParchmentLight,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp, horizontal = 12.dp)
                            .testTag("recovery_code_display_text")
                    )
                }
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(recoveryCode))
                        copied = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("copy_recovery_code_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                        contentDescription = if (copied) "Kopyalandı" else "Kodu kopyala",
                        tint = BrassGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (copied) "Panoya Kopyalandı" else "Kodu Kopyala",
                        color = BrassGold,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Bu kod güvenlik nedeniyle yalnızca şimdi açık olarak gösterilir ve veritabanında şifrelenmiş olarak saklanır.",
                    color = ParchmentLight.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = InkNavyDeep
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("recovery_code_saved_button")
            ) {
                Text("Kaydettim, Devam Et", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
internal fun ForgotPasswordDialog(
    initialUsername: String,
    repository: LocalInkDreamsRepository,
    onDismiss: () -> Unit,
    onPasswordResetSuccess: (username: String, message: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedMethod by remember { mutableIntStateOf(0) } // 0: Kod, 1: Soru, 2: E-posta
    var username by remember { mutableStateOf(initialUsername) }
    var recoveryCode by remember { mutableStateOf("") }
    var fetchedQuestion by remember { mutableStateOf<String?>(null) }
    var securityAnswer by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showNewPassword by remember { mutableStateOf(false) }

    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var infoMsg by remember { mutableStateOf<String?>(null) }
    var rotatedCode by remember { mutableStateOf<String?>(null) }

    if (rotatedCode != null) {
        RecoveryCodeNoticeDialog(
            recoveryCode = rotatedCode!!,
            username = username.trim(),
            isRotation = true,
            onDismiss = {
                rotatedCode = null
                onPasswordResetSuccess(
                    username.trim(),
                    "Şifren güncellendi ve yeni kurtarma kodun oluşturuldu. Giriş yapabilirsin."
                )
            }
        )
        return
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
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = BrassGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Şifremi Unuttum",
                    color = BrassGold,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = InkNavyDeep.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = selectedMethod,
                        containerColor = InkNavyDeep,
                        contentColor = BrassGold,
                        indicator = { positions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(positions[selectedMethod]),
                                color = BrassGold
                            )
                        }
                    ) {
                        listOf(
                            Triple(0, "Kod", "forgot_tab_code"),
                            Triple(1, "Soru", "forgot_tab_question"),
                            Triple(2, "E-posta", "forgot_tab_email")
                        ).forEach { (index, label, tag) ->
                            Tab(
                                selected = selectedMethod == index,
                                onClick = {
                                    selectedMethod = index
                                    errorMsg = null
                                    infoMsg = null
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag(tag),
                                text = {
                                    Text(
                                        text = label,
                                        color = if (selectedMethod == index) BrassGold else ParchmentLight.copy(alpha = 0.70f),
                                        fontWeight = if (selectedMethod == index) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                            )
                        }
                    }
                }

                if (errorMsg != null) {
                    Surface(
                        color = Terracotta.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg!!,
                            color = ParchmentLight,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                if (infoMsg != null) {
                    Surface(
                        color = MarmaraTeal.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = infoMsg!!,
                            color = ParchmentLight,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                when (selectedMethod) {
                    0 -> {
                        Surface(
                            color = MarmaraTeal.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, MarmaraTeal.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "İnternet veya Firebase ayarı gerekmez. Kayıtta verilen ya da oyun içindeki anahtar (🔑) simgesinden ürettiğin INK-XXXX-XX kodunu gir. Sıfırlama sonrası yeni bir kod oluşturulur.",
                                color = ParchmentLight.copy(alpha = 0.90f),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it; errorMsg = null },
                            label = { Text("Kullanıcı Adı") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = BrassGold)
                            },
                            singleLine = true,
                            colors = authTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_code_username_input")
                        )
                        OutlinedTextField(
                            value = recoveryCode,
                            onValueChange = { recoveryCode = it; errorMsg = null },
                            label = { Text("Kurtarma Kodu (INK-XXXX-XX)") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Key, contentDescription = null, tint = BrassGold)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Next
                            ),
                            colors = authTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_code_input")
                        )
                        NewPasswordFields(
                            newPassword = newPassword,
                            confirmPassword = confirmPassword,
                            showPassword = showNewPassword,
                            onNewPasswordChange = { newPassword = it; errorMsg = null },
                            onConfirmPasswordChange = { confirmPassword = it; errorMsg = null },
                            onToggleVisible = { showNewPassword = !showNewPassword }
                        )
                    }

                    1 -> {
                        Text(
                            text = "Kullanıcı adını yazıp kayıtlı güvenlik sorunu getir, ardından cevabınla yeni şifre belirle.",
                            color = ParchmentLight.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                fetchedQuestion = null
                                errorMsg = null
                            },
                            label = { Text("Kullanıcı Adı") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = BrassGold)
                            },
                            singleLine = true,
                            colors = authTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_question_username_input")
                        )
                        OutlinedButton(
                            onClick = {
                                errorMsg = null
                                infoMsg = null
                                isBusy = true
                                scope.launch {
                                    val res = repository.getSecurityQuestionForUsername(username)
                                    isBusy = false
                                    res.onSuccess { q ->
                                        fetchedQuestion = q
                                    }.onFailure { err ->
                                        fetchedQuestion = null
                                        errorMsg = err.localizedMessage ?: "Güvenlik sorusu alınamadı."
                                    }
                                }
                            },
                            enabled = !isBusy && username.trim().length >= 3,
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("forgot_fetch_question_button")
                        ) {
                            Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Güvenlik Sorusunu Getir", color = BrassGold, fontWeight = FontWeight.SemiBold)
                        }

                        fetchedQuestion?.let { question ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MarmaraTeal.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = question,
                                    color = ParchmentLight,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            OutlinedTextField(
                                value = securityAnswer,
                                onValueChange = { securityAnswer = it; errorMsg = null },
                                label = { Text("Cevabın") },
                                singleLine = true,
                                colors = authTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_security_answer_input")
                            )
                            NewPasswordFields(
                                newPassword = newPassword,
                                confirmPassword = confirmPassword,
                                showPassword = showNewPassword,
                                onNewPasswordChange = { newPassword = it; errorMsg = null },
                                onConfirmPasswordChange = { confirmPassword = it; errorMsg = null },
                                onToggleVisible = { showNewPassword = !showNewPassword }
                            )
                        }
                    }

                    2 -> {
                        Text(
                            text = "E-posta bağlantısı yalnızca Firebase E-posta/Şifre ile açılmış bulut hesaplarında çalışır. Google ile giriş yaptıysan şifreni Google hesabından kurtarmalısın.",
                            color = ParchmentLight.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall
                        )
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it; errorMsg = null; infoMsg = null },
                            label = { Text("E-posta Adresi") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null, tint = BrassGold)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done
                            ),
                            colors = authTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("forgot_email_input")
                        )
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isBusy,
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Kapat", color = ParchmentLight)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    errorMsg = null
                    infoMsg = null
                    when (selectedMethod) {
                        0 -> {
                            if (newPassword.length < 4) {
                                errorMsg = "Yeni şifre en az 4 karakter olmalıdır."
                                return@Button
                            }
                            if (newPassword != confirmPassword) {
                                errorMsg = "Yeni şifreler birbiriyle eşleşmiyor."
                                return@Button
                            }
                            isBusy = true
                            scope.launch {
                                val res = repository.resetPasswordWithRecoveryCode(
                                    username = username,
                                    recoveryCode = recoveryCode,
                                    newPassword = newPassword
                                )
                                isBusy = false
                                res.onSuccess { freshCode ->
                                    newPassword = ""
                                    confirmPassword = ""
                                    recoveryCode = ""
                                    rotatedCode = freshCode
                                }.onFailure { err ->
                                    errorMsg = err.localizedMessage ?: "Şifre sıfırlanamadı."
                                }
                            }
                        }

                        1 -> {
                            if (fetchedQuestion == null) {
                                errorMsg = "Önce 'Güvenlik Sorusunu Getir' düğmesine dokun."
                                return@Button
                            }
                            if (newPassword.length < 4) {
                                errorMsg = "Yeni şifre en az 4 karakter olmalıdır."
                                return@Button
                            }
                            if (newPassword != confirmPassword) {
                                errorMsg = "Yeni şifreler birbiriyle eşleşmiyor."
                                return@Button
                            }
                            isBusy = true
                            scope.launch {
                                val res = repository.resetPasswordWithSecurityQuestion(
                                    username = username,
                                    answer = securityAnswer,
                                    newPassword = newPassword
                                )
                                isBusy = false
                                res.onSuccess {
                                    newPassword = ""
                                    confirmPassword = ""
                                    securityAnswer = ""
                                    onPasswordResetSuccess(
                                        username.trim(),
                                        "Güvenlik sorusu doğrulandı ve şifren güncellendi. Yeni şifrenle giriş yapabilirsin."
                                    )
                                }.onFailure { err ->
                                    errorMsg = err.localizedMessage ?: "Cevap doğrulanamadı."
                                }
                            }
                        }

                        2 -> {
                            val cleanEmail = emailInput.trim()
                            if (cleanEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                errorMsg = "Lütfen geçerli bir e-posta adresi gir."
                                return@Button
                            }
                            if (FirebaseApp.getApps(context).isEmpty()) {
                                errorMsg = "Firebase servisi bu kurulumda henüz yapılandırılmamış. Yerel hesap için Kod veya Soru sekmesini kullan."
                                return@Button
                            }
                            isBusy = true
                            scope.launch {
                                try {
                                    Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
                                    infoMsg = "Eğer bu e-posta Firebase E-posta/Şifre sistemine kayıtlıysa sıfırlama bağlantısı gönderildi. Gelen kutunu ve spam klasörünü kontrol et."
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (_: FirebaseAuthInvalidCredentialsException) {
                                    errorMsg = "E-posta adresi geçersiz görünüyor."
                                } catch (_: FirebaseAuthInvalidUserException) {
                                    errorMsg = "Bu e-posta adresine bağlı şifreli bir Firebase hesabı bulunamadı."
                                } catch (e: FirebaseAuthException) {
                                    errorMsg = when (e.errorCode) {
                                        "ERROR_OPERATION_NOT_ALLOWED" ->
                                            "Firebase Console'da E-posta/Şifre giriş sağlayıcısı henüz etkin değil."
                                        else ->
                                            "Sıfırlama bağlantısı gönderilemedi (${e.errorCode}). Daha sonra tekrar dene."
                                    }
                                } catch (e: Exception) {
                                    errorMsg = e.localizedMessage
                                        ?: "Bağlantı gönderilemedi. İnternet bağlantını kontrol et."
                                } finally {
                                    isBusy = false
                                }
                            }
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = InkNavyDeep
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("forgot_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = InkNavyDeep,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (selectedMethod == 2) "Bağlantı Gönder" else "Şifreyi Sıfırla",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}

@Composable
private fun NewPasswordFields(
    newPassword: String,
    confirmPassword: String,
    showPassword: Boolean,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onToggleVisible: () -> Unit
) {
    OutlinedTextField(
        value = newPassword,
        onValueChange = onNewPasswordChange,
        label = { Text("Yeni Şifre (En az 4 karakter)") },
        leadingIcon = {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
        },
        trailingIcon = {
            IconButton(onClick = onToggleVisible) {
                Icon(
                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (showPassword) "Şifreyi gizle" else "Şifreyi göster",
                    tint = ParchmentLight.copy(alpha = 0.7f)
                )
            }
        },
        singleLine = true,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next
        ),
        colors = authTextFieldColors(),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("forgot_new_password_input")
    )
    OutlinedTextField(
        value = confirmPassword,
        onValueChange = onConfirmPasswordChange,
        label = { Text("Yeni Şifre (Tekrar)") },
        leadingIcon = {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
        },
        singleLine = true,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        colors = authTextFieldColors(),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("forgot_confirm_password_input")
    )
}

@Composable
internal fun ManageRecoveryCodeDialog(
    userId: String,
    username: String,
    hasExistingCode: Boolean,
    repository: LocalInkDreamsRepository,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var currentPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var generatedCode by remember { mutableStateOf<String?>(null) }

    if (generatedCode != null) {
        RecoveryCodeNoticeDialog(
            recoveryCode = generatedCode!!,
            username = username,
            isRotation = hasExistingCode,
            onDismiss = {
                generatedCode = null
                onDismiss()
            }
        )
        return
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
                    imageVector = Icons.Rounded.Key,
                    contentDescription = null,
                    tint = BrassGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (hasExistingCode) "Kurtarma Kodunu Yenile" else "Kurtarma Kodu Oluştur",
                    color = BrassGold,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (hasExistingCode) {
                        "“$username” hesabın için yeni bir INK-XXXX-XX kurtarma kodu üret. Eski kod iptal edilir. Devam etmek için mevcut şifreni doğrula:"
                    } else {
                        "“$username” hesabın için çevrimdışı şifre sıfırlamada kullanabileceğin tek kullanımlık bir INK-XXXX-XX kurtarma kodu oluştur. Devam etmek için mevcut şifreni doğrula:"
                    },
                    color = ParchmentLight.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodySmall
                )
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
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it; errorMsg = null },
                    label = { Text("Mevcut Şifre") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Şifreyi gizle" else "Şifreyi göster",
                                tint = ParchmentLight.copy(alpha = 0.7f)
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    colors = authTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manage_recovery_current_password_input")
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isBusy,
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Vazgeç", color = ParchmentLight)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (currentPassword.isBlank()) {
                        errorMsg = "Lütfen mevcut şifreni gir."
                        return@Button
                    }
                    errorMsg = null
                    isBusy = true
                    scope.launch {
                        val res = repository.regenerateRecoveryCode(userId, currentPassword)
                        isBusy = false
                        res.onSuccess { fresh ->
                            currentPassword = ""
                            generatedCode = fresh
                        }.onFailure { err ->
                            errorMsg = err.localizedMessage ?: "Kod oluşturulamadı."
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = InkNavyDeep
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("manage_recovery_generate_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = InkNavyDeep,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (hasExistingCode) "Yeni Kod Üret" else "Kod Oluştur", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

