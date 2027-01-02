package com.example.data.local

import android.content.Context
import android.os.Build
import com.example.data.model.ChatMessage
import com.example.data.model.FurnitureKind
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.InventoryCategory
import com.example.data.model.InventoryItem
import com.example.data.model.LiteraryBackground
import com.example.data.model.LocalAccountSummary
import com.example.data.model.Manuscript
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.RoutineActivity
import com.example.data.model.SIGNABLE_AUTHORS
import com.example.data.model.SavedCharacter
import com.example.data.model.ShowcaseBook
import com.example.data.model.SimNpcState
import com.example.data.model.SimRole
import com.example.data.model.SocialEvent
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.appearanceFromJson
import com.example.data.model.buildStarterHouseFurniture
import com.example.data.model.buildStarterHouseWalls
import com.example.data.model.parseWorldMetaFromAppearanceJson
import com.example.data.model.toAppearanceParams
import com.example.data.remote.CloudUserProfileDoc
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class LocalInkDreamsRepository(
    private val dao: InkDreamsDao
) {
    constructor(context: Context) : this(InkDreamsDatabase.getInstance(context).dao())

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val failedAttemptsByUser = ConcurrentHashMap<String, FailedLoginState>()

    private data class FailedLoginState(
        val count: Int,
        val lockedUntilMs: Long
    )

    // --- Session & In-Game Accounts ---

    fun observeActiveUserId(): Flow<String?> = dao.observeActiveUserId()

    fun observeSavedAccounts(): Flow<List<LocalAccountSummary>> =
        combine(dao.observeAccounts(), dao.observeAllProfiles()) { accounts, profiles ->
            val profileByUid = profiles.associateBy { it.userId }
            accounts.map { acc ->
                val p = profileByUid[acc.userId]
                val bgLabel = p?.let {
                    LiteraryBackground.entries.firstOrNull { bg -> bg.name == it.background }?.label ?: ""
                } ?: ""
                LocalAccountSummary(
                    userId = acc.userId,
                    username = acc.username,
                    displayName = acc.displayName,
                    penName = p?.penName ?: acc.displayName,
                    backgroundLabel = bgLabel,
                    money = p?.money ?: 0L,
                    reputation = p?.reputation ?: 0,
                    hasProfile = p != null,
                    isQuickGuest = acc.isQuickGuest,
                    preferredGender = acc.preferredGender
                )
            }
        }

    suspend fun getActiveUserIdOnce(): String? = dao.getActiveUserId()

    suspend fun hasLocalProfile(userId: String): Boolean = dao.getProfile(userId) != null

    suspend fun isCloudAccountId(userId: String): Boolean {
        val acc = dao.getAccountById(userId)
        if (acc != null) return isCloudAccount(acc)
        return userId.isNotBlank() && !userId.startsWith("usr_") && !userId.startsWith("gst_")
    }

    suspend fun getAccountSummary(userId: String): LocalAccountEntity? = dao.getAccountById(userId)

    suspend fun loginInGame(username: String, password: String): Result<String> {
        return try {
            ensureWorldSeeded()
            val cleanUser = normalizeUsername(username)
            if (cleanUser.length < 3) {
                return Result.failure(IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır."))
            }
            checkLoginLockout(cleanUser)?.let { remainingSec ->
                return Result.failure(
                    IllegalStateException("Çok fazla hatalı deneme yapıldı. Lütfen $remainingSec saniye sonra tekrar dene.")
                )
            }
            val account = dao.getAccountByUsername(cleanUser)
                ?: return Result.failure(IllegalArgumentException("Kullanıcı adı veya şifre hatalı. Tekrar dene."))

            if (isCloudAccount(account)) {
                return Result.failure(
                    IllegalStateException("Bu hesap Google ile korunuyor. Alttaki 'Google ile Çevrimiçi Giriş Yap' düğmesini kullan.")
                )
            }

            if (!account.isQuickGuest) {
                if (password.isBlank()) {
                    return Result.failure(IllegalArgumentException("Lütfen şifreni gir."))
                }
                val (valid, needsUpgrade) = withContext(Dispatchers.Default) {
                    verifyPassword(password, account.salt, account.passwordHash)
                }
                if (!valid) {
                    recordFailedAttempt(cleanUser)
                    return Result.failure(IllegalArgumentException("Kullanıcı adı veya şifre hatalı. Tekrar dene."))
                }
                clearFailedAttempts(cleanUser)
                if (needsUpgrade) {
                    val newSalt = generateSalt()
                    val upgradedHash = withContext(Dispatchers.Default) {
                        hashPassword(password, newSalt)
                    }
                    dao.upsertAccount(account.copy(salt = newSalt, passwordHash = upgradedHash))
                }
            }
            dao.setActiveSession(ActiveSessionEntity(id = 1, activeUserId = account.userId))
            Result.success(account.userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class RegisteredAccountResult(
        val userId: String,
        val recoveryCode: String
    )

    suspend fun registerInGame(
        username: String,
        displayName: String,
        password: String,
        preferredGender: String = "WOMAN",
        securityQuestion: String = "",
        securityAnswer: String = ""
    ): Result<String> = registerInGameWithRecovery(
        username = username,
        displayName = displayName,
        password = password,
        preferredGender = preferredGender,
        securityQuestion = securityQuestion,
        securityAnswer = securityAnswer
    ).map { it.userId }

    suspend fun registerInGameWithRecovery(
        username: String,
        displayName: String,
        password: String,
        preferredGender: String = "WOMAN",
        securityQuestion: String = "",
        securityAnswer: String = ""
    ): Result<RegisteredAccountResult> {
        return try {
            ensureWorldSeeded()
            val cleanUser = normalizeUsername(username)
            if (cleanUser.length < 3) {
                return Result.failure(IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır."))
            }
            if (cleanUser.startsWith("cloud_")) {
                return Result.failure(IllegalArgumentException("Bu kullanıcı adı öneki bulut hesapları için ayrılmıştır."))
            }
            if (password.length < 4) {
                return Result.failure(IllegalArgumentException("Şifre en az 4 karakter olmalıdır."))
            }
            val cleanQuestion = securityQuestion.trim().take(120)
            val normalizedAnswer = normalizeSecurityAnswer(securityAnswer)
            if (cleanQuestion.isNotBlank() && normalizedAnswer.length < 2) {
                return Result.failure(IllegalArgumentException("Güvenlik sorusu seçtiysen cevabı en az 2 karakter olmalıdır."))
            }
            if (cleanQuestion.isBlank() && normalizedAnswer.isNotBlank()) {
                return Result.failure(IllegalArgumentException("Lütfen bir güvenlik sorusu seç."))
            }
            val existing = dao.getAccountByUsername(cleanUser)
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Bu kullanıcı adı zaten alınmış. Giriş sekmesini kullan."))
            }
            val uid = "usr_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val salt = generateSalt()
            val recoveryCode = generateRecoveryCode()
            val recoverySalt = generateSalt()
            val answerSalt = if (cleanQuestion.isNotBlank()) generateSalt() else ""

            val (passwordHash, recoveryHash, answerHash) = withContext(Dispatchers.Default) {
                val pHash = hashPassword(password, salt)
                val rHash = hashPassword(normalizeRecoveryCode(recoveryCode), recoverySalt)
                val aHash = if (cleanQuestion.isNotBlank()) {
                    hashPassword(normalizedAnswer, answerSalt)
                } else {
                    ""
                }
                Triple(pHash, rHash, aHash)
            }
            val account = LocalAccountEntity(
                userId = uid,
                username = cleanUser,
                displayName = displayName.trim().take(40).ifBlank { username.trim().take(40) },
                passwordHash = passwordHash,
                salt = salt,
                isQuickGuest = false,
                createdAtMs = System.currentTimeMillis(),
                preferredGender = preferredGender,
                recoveryCodeHash = recoveryHash,
                recoveryCodeSalt = recoverySalt,
                securityQuestion = cleanQuestion,
                securityAnswerHash = answerHash,
                securityAnswerSalt = answerSalt
            )
            dao.upsertAccount(account)
            dao.setActiveSession(ActiveSessionEntity(id = 1, activeUserId = uid))
            Result.success(RegisteredAccountResult(userId = uid, recoveryCode = recoveryCode))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSecurityQuestionForUsername(username: String): Result<String> {
        return try {
            ensureWorldSeeded()
            val cleanUser = normalizeUsername(username)
            if (cleanUser.length < 3) {
                return Result.failure(IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır."))
            }
            checkLoginLockout(cleanUser)?.let { remainingSec ->
                return Result.failure(
                    IllegalStateException("Çok fazla hatalı deneme yapıldı. Lütfen $remainingSec saniye sonra tekrar dene.")
                )
            }
            val account = dao.getAccountByUsername(cleanUser)
                ?: return Result.failure(IllegalArgumentException("Bu kullanıcı adına ait hesap bulunamadı."))
            if (isCloudAccount(account)) {
                return Result.failure(
                    IllegalStateException("Bu hesap Google ile korunuyor. Şifreni Google hesabı üzerinden veya E-posta sekmesinden sıfırla.")
                )
            }
            if (account.isQuickGuest) {
                return Result.failure(IllegalStateException("Misafir hesaplarda şifre bulunmaz."))
            }
            if (account.securityQuestion.isBlank() || account.securityAnswerHash.isBlank()) {
                return Result.failure(
                    IllegalStateException("Bu hesap için güvenlik sorusu tanımlanmamış. Kurtarma kodu yöntemini dene.")
                )
            }
            Result.success(account.securityQuestion)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPasswordWithRecoveryCode(
        username: String,
        recoveryCode: String,
        newPassword: String
    ): Result<String> {
        return try {
            ensureWorldSeeded()
            val cleanUser = normalizeUsername(username)
            if (cleanUser.length < 3) {
                return Result.failure(IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır."))
            }
            val cleanCode = normalizeRecoveryCode(recoveryCode)
            if (cleanCode.length < 6) {
                return Result.failure(IllegalArgumentException("Lütfen geçerli bir kurtarma kodu gir (örn: INK-XXXX-XX)."))
            }
            if (newPassword.length < 4) {
                return Result.failure(IllegalArgumentException("Yeni şifre en az 4 karakter olmalıdır."))
            }
            checkLoginLockout(cleanUser)?.let { remainingSec ->
                return Result.failure(
                    IllegalStateException("Çok fazla hatalı deneme yapıldı. Lütfen $remainingSec saniye sonra tekrar dene.")
                )
            }
            val account = dao.getAccountByUsername(cleanUser)
            if (account == null) {
                recordFailedAttempt(cleanUser)
                return Result.failure(IllegalArgumentException("Kullanıcı adı veya kurtarma kodu hatalı."))
            }
            if (isCloudAccount(account)) {
                return Result.failure(
                    IllegalStateException("Bu hesap Google ile korunuyor. Kurtarma kodu yalnızca yerel yazar hesaplarında geçerlidir.")
                )
            }
            if (account.isQuickGuest) {
                return Result.failure(IllegalStateException("Misafir hesaplarda şifre bulunmaz."))
            }
            if (account.recoveryCodeHash.isBlank() || account.recoveryCodeSalt.isBlank()) {
                return Result.failure(
                    IllegalStateException("Bu eski hesapta kurtarma kodu kayıtlı değil. Güvenlik sorusunu veya yeni hesap oluşturmayı dene.")
                )
            }
            val (valid, _) = withContext(Dispatchers.Default) {
                verifyPassword(cleanCode, account.recoveryCodeSalt, account.recoveryCodeHash)
            }
            if (!valid) {
                recordFailedAttempt(cleanUser)
                return Result.failure(IllegalArgumentException("Kullanıcı adı veya kurtarma kodu hatalı."))
            }

            clearFailedAttempts(cleanUser)
            val newSalt = generateSalt()
            val rotatedRecoveryCode = generateRecoveryCode()
            val newRecoverySalt = generateSalt()
            val (newPasswordHash, newRecoveryHash) = withContext(Dispatchers.Default) {
                hashPassword(newPassword, newSalt) to hashPassword(
                    normalizeRecoveryCode(rotatedRecoveryCode),
                    newRecoverySalt
                )
            }
            dao.upsertAccount(
                account.copy(
                    passwordHash = newPasswordHash,
                    salt = newSalt,
                    recoveryCodeHash = newRecoveryHash,
                    recoveryCodeSalt = newRecoverySalt
                )
            )
            Result.success(rotatedRecoveryCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPasswordWithSecurityQuestion(
        username: String,
        answer: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            ensureWorldSeeded()
            val cleanUser = normalizeUsername(username)
            if (cleanUser.length < 3) {
                return Result.failure(IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır."))
            }
            val cleanAnswer = normalizeSecurityAnswer(answer)
            if (cleanAnswer.length < 2) {
                return Result.failure(IllegalArgumentException("Lütfen güvenlik sorusunun cevabını gir."))
            }
            if (newPassword.length < 4) {
                return Result.failure(IllegalArgumentException("Yeni şifre en az 4 karakter olmalıdır."))
            }
            checkLoginLockout(cleanUser)?.let { remainingSec ->
                return Result.failure(
                    IllegalStateException("Çok fazla hatalı deneme yapıldı. Lütfen $remainingSec saniye sonra tekrar dene.")
                )
            }
            val account = dao.getAccountByUsername(cleanUser)
            if (account == null) {
                recordFailedAttempt(cleanUser)
                return Result.failure(IllegalArgumentException("Kullanıcı adı veya güvenlik cevabı hatalı."))
            }
            if (isCloudAccount(account)) {
                return Result.failure(
                    IllegalStateException("Bu hesap Google ile korunuyor. Güvenlik sorusu yalnızca yerel yazar hesaplarında geçerlidir.")
                )
            }
            if (account.isQuickGuest) {
                return Result.failure(IllegalStateException("Misafir hesaplarda şifre bulunmaz."))
            }
            if (account.securityQuestion.isBlank() || account.securityAnswerHash.isBlank() || account.securityAnswerSalt.isBlank()) {
                return Result.failure(
                    IllegalStateException("Bu hesap için güvenlik sorusu tanımlanmamış.")
                )
            }
            val (valid, _) = withContext(Dispatchers.Default) {
                verifyPassword(cleanAnswer, account.securityAnswerSalt, account.securityAnswerHash)
            }
            if (!valid) {
                recordFailedAttempt(cleanUser)
                return Result.failure(IllegalArgumentException("Kullanıcı adı veya güvenlik cevabı hatalı."))
            }

            clearFailedAttempts(cleanUser)
            val newSalt = generateSalt()
            val newPasswordHash = withContext(Dispatchers.Default) {
                hashPassword(newPassword, newSalt)
            }
            dao.upsertAccount(
                account.copy(
                    passwordHash = newPasswordHash,
                    salt = newSalt
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isLocalPasswordAccount(account: LocalAccountEntity): Boolean =
        !account.isQuickGuest && !isCloudAccount(account) && account.passwordHash.isNotBlank()

    suspend fun regenerateRecoveryCode(userId: String, currentPassword: String): Result<String> {
        return try {
            ensureWorldSeeded()
            val account = dao.getAccountById(userId)
                ?: return Result.failure(IllegalArgumentException("Hesap bulunamadı."))
            if (isCloudAccount(account)) {
                return Result.failure(
                    IllegalStateException("Google ile korunan bulut hesapları için kurtarma kodu gerekmez.")
                )
            }
            if (account.isQuickGuest) {
                return Result.failure(IllegalStateException("Misafir hesaplarda şifre ve kurtarma kodu bulunmaz."))
            }
            val cleanUser = normalizeUsername(account.username)
            checkLoginLockout(cleanUser)?.let { remainingSec ->
                return Result.failure(
                    IllegalStateException("Çok fazla hatalı deneme yapıldı. Lütfen $remainingSec saniye sonra tekrar dene.")
                )
            }
            if (currentPassword.isBlank()) {
                return Result.failure(IllegalArgumentException("Devam etmek için mevcut şifreni gir."))
            }
            val (valid, _) = withContext(Dispatchers.Default) {
                verifyPassword(currentPassword, account.salt, account.passwordHash)
            }
            if (!valid) {
                recordFailedAttempt(cleanUser)
                return Result.failure(IllegalArgumentException("Mevcut şifre hatalı."))
            }

            clearFailedAttempts(cleanUser)
            val freshCode = generateRecoveryCode()
            val freshSalt = generateSalt()
            val freshHash = withContext(Dispatchers.Default) {
                hashPassword(normalizeRecoveryCode(freshCode), freshSalt)
            }
            dao.upsertAccount(
                account.copy(
                    recoveryCodeHash = freshHash,
                    recoveryCodeSalt = freshSalt
                )
            )
            Result.success(freshCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun quickStartGuest(): Result<String> {
        return try {
            ensureWorldSeeded()
            val suffix = UUID.randomUUID().toString().replace("-", "").take(5).lowercase()
            val username = "sim_$suffix"
            val uid = "gst_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val account = LocalAccountEntity(
                userId = uid,
                username = username,
                displayName = "Moda Sakini",
                passwordHash = "",
                salt = "",
                isQuickGuest = true,
                createdAtMs = System.currentTimeMillis()
            )
            dao.upsertAccount(account)
            dao.setActiveSession(ActiveSessionEntity(id = 1, activeUserId = uid))
            Result.success(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginQuickSavedAccount(userId: String, password: String = ""): Result<String> {
        return try {
            ensureWorldSeeded()
            val account = dao.getAccountById(userId)
                ?: return Result.failure(IllegalArgumentException("Kayıtlı hesap bulunamadı."))

            if (isCloudAccount(account)) {
                return Result.failure(
                    IllegalStateException("Bu yazar hesabı Google ile korunuyor. Devam etmek için Google ile giriş yap.")
                )
            }

            if (!account.isQuickGuest) {
                return loginInGame(account.username, password)
            }

            dao.setActiveSession(ActiveSessionEntity(id = 1, activeUserId = account.userId))
            Result.success(account.userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun activateCloudAccount(uid: String, displayName: String): Result<String> {
        return try {
            if (uid.isBlank()) {
                return Result.failure(IllegalArgumentException("Geçersiz Google kullanıcı kimliği."))
            }
            ensureWorldSeeded()
            val cleanName = displayName.trim().ifBlank { "Bulut Yazarı" }.take(40)
            val existing = dao.getAccountById(uid)
            if (existing == null) {
                val baseUsername = "cloud_${uid.lowercase(Locale.ROOT)}"
                val colliding = dao.getAccountByUsername(baseUsername)
                val safeUsername = if (colliding == null || colliding.userId == uid) {
                    baseUsername
                } else {
                    "cloud_${uid.lowercase(Locale.ROOT)}_${System.currentTimeMillis()}"
                }
                val account = LocalAccountEntity(
                    userId = uid,
                    username = safeUsername,
                    displayName = cleanName,
                    passwordHash = "",
                    salt = "",
                    isQuickGuest = false,
                    createdAtMs = System.currentTimeMillis()
                )
                dao.upsertAccount(account)
            } else if (existing.displayName.isBlank() && cleanName.isNotBlank()) {
                dao.upsertAccount(existing.copy(displayName = cleanName))
            }
            dao.setActiveSession(ActiveSessionEntity(id = 1, activeUserId = uid))
            Result.success(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        dao.setActiveSession(ActiveSessionEntity(id = 1, activeUserId = null))
    }

    // --- World Seeding ---

    suspend fun ensureWorldSeeded() {
        val now = System.currentTimeMillis()
        if (dao.countPresences() == 0) {
            val npcPresences = listOf(
                PlayerPresenceEntity(
                    userId = "npc_defne",
                    penName = "Defne Karahan",
                    onlineActive = true,
                    posX = -15.2,
                    posZ = -11.5,
                    facing = 0.2,
                    venueName = "Moda Kafe",
                    seatedTyping = false,
                    skinTone = "#F6DEC8",
                    hairStyle = "LONG",
                    hairColor = "#3B281E",
                    outfitStyle = "TRENCH",
                    outfitColor = "#2F6E7E",
                    glassesOn = true,
                    spouseName = "",
                    appearanceJson = com.example.data.model.embedWorldMetaInAppearanceJson(
                        "",
                        com.example.data.model.PresenceWorldMeta(
                            activeRegionId = "MODA",
                            homeRegionId = "FERRY_KARAKOY",
                            homeTier = 2,
                            homeFloorStyle = "WALNUT_HERRINGBONE",
                            homeWallStyle = "SAGE_BOTANICAL",
                            furnitureSummary = "Kadife Koltuk, Espresso Köşesi, Kitaplık"
                        )
                    ),
                    updatedAtMs = now
                ),
                PlayerPresenceEntity(
                    userId = "npc_mert",
                    penName = "Mert Özdemir",
                    onlineActive = true,
                    posX = 15.8,
                    posZ = -11.5,
                    facing = 2.9,
                    venueName = "Kariyer Merkezi",
                    seatedTyping = false,
                    skinTone = "#E8BFA0",
                    hairStyle = "SHORT",
                    hairColor = "#1E1A18",
                    outfitStyle = "BLAZER",
                    outfitColor = "#A84A35",
                    glassesOn = false,
                    spouseName = "",
                    updatedAtMs = now
                ),
                PlayerPresenceEntity(
                    userId = "npc_zeynep",
                    penName = "Zeynep Arslan",
                    onlineActive = true,
                    posX = -1.2,
                    posZ = 16.5,
                    facing = 0.0,
                    venueName = "Marmara İskelesi",
                    seatedTyping = false,
                    skinTone = "#F6DEC8",
                    hairStyle = "BUN",
                    hairColor = "#6B432A",
                    outfitStyle = "SWEATER",
                    outfitColor = "#4F6F61",
                    glassesOn = true,
                    spouseName = "",
                    appearanceJson = com.example.data.model.embedWorldMetaInAppearanceJson(
                        "",
                        com.example.data.model.PresenceWorldMeta(
                            activeRegionId = "MODA",
                            homeRegionId = "FERRY_ADALAR",
                            homeTier = 3,
                            homeFloorStyle = "OAK_PARQUET",
                            homeWallStyle = "BOSPHORUS_BLUE",
                            furnitureSummary = "Deniz Manzaralı Masa, Piyano, Okuma Koltuğu"
                        )
                    ),
                    updatedAtMs = now
                ),
                PlayerPresenceEntity(
                    userId = "npc_caner",
                    penName = "Caner Demirtaş",
                    onlineActive = true,
                    posX = -12.5,
                    posZ = 11.2,
                    facing = -0.4,
                    venueName = "Sahil Parkı",
                    seatedTyping = false,
                    skinTone = "#D49B72",
                    hairStyle = "CURLY",
                    hairColor = "#2C1E1A",
                    outfitStyle = "CASUAL",
                    outfitColor = "#8E5C3E",
                    glassesOn = false,
                    spouseName = "",
                    appearanceJson = com.example.data.model.embedWorldMetaInAppearanceJson(
                        "",
                        com.example.data.model.PresenceWorldMeta(
                            activeRegionId = "MODA",
                            homeRegionId = "TRAIN_VIENNA",
                            homeTier = 2,
                            homeFloorStyle = "TERRACOTTA_TILE",
                            homeWallStyle = "CREAM_LINEN",
                            furnitureSummary = "Kuyruklu Piyano, Şömine, Deri Koltuk"
                        )
                    ),
                    updatedAtMs = now
                ),
                PlayerPresenceEntity(
                    userId = "npc_emre",
                    penName = "Emre Kaya",
                    onlineActive = true,
                    posX = 14.5,
                    posZ = 10.5,
                    facing = 1.6,
                    venueName = "Moda Sahil",
                    seatedTyping = false,
                    skinTone = "#B87A52",
                    hairStyle = "PONYTAIL",
                    hairColor = "#1E1A18",
                    outfitStyle = "SPORT",
                    outfitColor = "#D49B38",
                    glassesOn = false,
                    spouseName = "",
                    updatedAtMs = now
                )
            )
            npcPresences.forEach { dao.upsertPresence(it) }
        }

        if (dao.countChatMessages() == 0) {
            dao.insertChatMessage(
                ChatMessageEntity(
                    id = "seed_msg_1",
                    channelId = "moda_square",
                    senderId = "npc_defne",
                    senderName = "Defne Karahan",
                    text = "Moda Kafe'de taze kahve kokusu var, uğramak isteyen var mı?",
                    messageKind = "CHAT",
                    createdAtMs = now - 180_000L
                )
            )
            dao.insertChatMessage(
                ChatMessageEntity(
                    id = "seed_msg_2",
                    channelId = "moda_square",
                    senderId = "npc_mert",
                    senderName = "Mert Özdemir",
                    text = "Kariyer Merkezi'nde yeni projeler açıldı, mesaiye kalanlar terfi alıyor!",
                    messageKind = "CHAT",
                    createdAtMs = now - 95_000L
                )
            )
        }

        if (dao.countShowcaseBooks() == 0) {
            SIGNABLE_AUTHORS.forEachIndexed { idx, author ->
                dao.upsertShowcaseBook(
                    ShowcaseBookEntity(
                        id = "seed_book_$idx",
                        userId = "npc_seed_$idx",
                        title = author.bookTitle,
                        authorName = author.name,
                        publisherName = "Pera Edebiyat",
                        genre = author.genre,
                        synopsis = author.synopsis,
                        isbn = "978-625-412-0${idx + 1}-${idx + 3}",
                        quality = author.quality,
                        unitPrice = 215 + idx * 15,
                        copiesSold = 480 - idx * 70,
                        listedActive = true,
                        coverHex = author.coverHex,
                        createdAtMs = now - 500_000L,
                        updatedAtMs = now
                    )
                )
            }
        }
    }

    // --- Profile ---

    fun observeProfile(userId: String): Flow<PlayerProfile?> =
        dao.observeProfile(userId).map { it?.toModel() }

    fun observeSavedCharacters(userId: String): Flow<List<SavedCharacter>> =
        dao.observeSavedCharacters(userId).map { list -> list.map { it.toModel() } }

    suspend fun upsertSavedCharacterFromCloud(ch: SavedCharacter): Result<Unit> {
        return try {
            dao.upsertSavedCharacter(ch.toEntity(ch.updatedAtMs))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createProfile(profile: PlayerProfile): Result<Unit> {
        return try {
            ensureWorldSeeded()
            // Never overwrite an already-saved author profile for this userId
            if (dao.getProfile(profile.userId) != null) {
                ensureStarterHomeSeeded(profile.userId)
                ensureSimRelationshipsSeeded(profile.userId)
                return Result.success(Unit)
            }
            val now = System.currentTimeMillis()
            val sanitized = profile.copy(
                id = profile.userId,
                fullName = profile.fullName.trim().take(50).ifBlank { "Elif Yılmaz" },
                penName = profile.penName.trim().take(50).ifBlank { "Elif" },
                appearanceJson = profile.appearanceJson.ifBlank { profile.toAppearanceParams().toJsonString() }.take(2500),
                lastSeenMs = now,
                createdAtMs = now,
                updatedAtMs = now
            )
            dao.upsertProfile(sanitized.toEntity(now))
            val existingChars = dao.getSavedCharacters(sanitized.userId)
            if (existingChars.isEmpty()) {
                val charId = "chr_${sanitized.userId.take(10)}_${now}"
                dao.upsertSavedCharacter(
                    SavedCharacter(
                        id = charId,
                        userId = sanitized.userId,
                        slotName = "Karakter 1",
                        fullName = sanitized.fullName,
                        penName = sanitized.penName,
                        gender = sanitized.gender,
                        bodyFrame = sanitized.bodyFrame,
                        clothingPreference = sanitized.clothingPreference,
                        background = sanitized.background,
                        aspiration = sanitized.aspiration,
                        careerId = sanitized.careerId,
                        personalityTraits = sanitized.personalityTraits,
                        appearanceJson = sanitized.appearanceJson,
                        isActive = true,
                        createdAtMs = now,
                        updatedAtMs = now
                    ).toEntity(now)
                )
            }
            ensureStarterHomeSeeded(sanitized.userId)
            ensureSimRelationshipsSeeded(sanitized.userId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCharacterAppearance(userId: String, edited: PlayerProfile): Result<SavedCharacter> {
        return try {
            val current = dao.getProfile(userId)
                ?: return Result.failure(IllegalStateException("Sim profili bulunamadı."))
            val now = System.currentTimeMillis()
            val json = edited.appearanceJson.ifBlank { edited.toAppearanceParams().toJsonString() }.take(2500)
            val cleanFull = edited.fullName.trim().take(50).ifBlank { current.fullName }
            val cleanPen = edited.penName.trim().take(50).ifBlank { current.penName }

            val updatedProfile = current.copy(
                fullName = cleanFull,
                penName = cleanPen,
                gender = edited.gender,
                bodyFrame = edited.bodyFrame,
                clothingPreference = edited.clothingPreference,
                facialHair = edited.facialHair,
                personalityTraits = edited.personalityTraits.ifBlank { current.personalityTraits },
                bodyHeight = edited.bodyHeight.coerceIn(0.68f, 1.16f),
                bodyBuild = edited.bodyBuild.coerceIn(0.82f, 1.24f),
                shoulderWidth = edited.shoulderWidth.coerceIn(0.84f, 1.24f),
                faceRoundness = edited.faceRoundness.coerceIn(0.86f, 1.16f),
                skinTone = edited.skinTone,
                hairStyle = edited.hairStyle,
                hairColor = edited.hairColor,
                eyeColor = edited.eyeColor,
                outfitStyle = edited.outfitStyle,
                outfitColor = edited.outfitColor,
                glassesOn = edited.glassesOn,
                appearanceJson = json,
                updatedAtMs = now
            )
            dao.upsertProfile(updatedProfile)

            val slots = dao.getSavedCharacters(userId)
            val activeSlot = slots.firstOrNull { it.isActive } ?: slots.firstOrNull()
            val savedEntity = if (activeSlot != null) {
                activeSlot.copy(
                    fullName = cleanFull,
                    penName = cleanPen,
                    gender = edited.gender,
                    bodyFrame = edited.bodyFrame,
                    clothingPreference = edited.clothingPreference,
                    personalityTraits = updatedProfile.personalityTraits,
                    appearanceJson = json,
                    isActive = true,
                    updatedAtMs = now
                )
            } else {
                SavedCharacter(
                    id = "chr_${now}_${UUID.randomUUID().toString().take(6)}",
                    userId = userId,
                    slotName = "Karakter 1",
                    fullName = cleanFull,
                    penName = cleanPen,
                    gender = edited.gender,
                    bodyFrame = edited.bodyFrame,
                    clothingPreference = edited.clothingPreference,
                    background = updatedProfile.background,
                    aspiration = updatedProfile.aspiration,
                    careerId = updatedProfile.careerId,
                    personalityTraits = updatedProfile.personalityTraits,
                    appearanceJson = json,
                    isActive = true,
                    createdAtMs = now,
                    updatedAtMs = now
                ).toEntity(now)
            }
            dao.upsertSavedCharacter(savedEntity)
            Result.success(savedEntity.toModel())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createNewCharacterSlot(
        userId: String,
        profile: PlayerProfile,
        slotName: String = ""
    ): Result<SavedCharacter> {
        return try {
            val current = dao.getProfile(userId)
                ?: return Result.failure(IllegalStateException("Sim profili bulunamadı."))
            val now = System.currentTimeMillis()
            val existingCount = dao.getSavedCharacters(userId).size
            val cleanFull = profile.fullName.trim().take(50).ifBlank { "Yeni Karakter" }
            val cleanPen = profile.penName.trim().take(50).ifBlank { cleanFull }
            val json = profile.appearanceJson.ifBlank { profile.toAppearanceParams().toJsonString() }.take(2500)
            val newId = "chr_${now}_${UUID.randomUUID().toString().take(6)}"

            dao.clearActiveCharacterFlag(userId)
            val newChar = SavedCharacter(
                id = newId,
                userId = userId,
                slotName = slotName.trim().ifBlank { "Karakter ${existingCount + 1}" }.take(40),
                fullName = cleanFull,
                penName = cleanPen,
                gender = profile.gender,
                bodyFrame = profile.bodyFrame,
                clothingPreference = profile.clothingPreference,
                background = current.background,
                aspiration = current.aspiration,
                careerId = current.careerId,
                personalityTraits = profile.personalityTraits.ifBlank { current.personalityTraits },
                appearanceJson = json,
                isActive = true,
                createdAtMs = now,
                updatedAtMs = now
            )
            dao.upsertSavedCharacter(newChar.toEntity(now))

            dao.upsertProfile(
                current.copy(
                    fullName = cleanFull,
                    penName = cleanPen,
                    gender = profile.gender,
                    bodyFrame = profile.bodyFrame,
                    clothingPreference = profile.clothingPreference,
                    facialHair = profile.facialHair,
                    personalityTraits = newChar.personalityTraits,
                    bodyHeight = profile.bodyHeight.coerceIn(0.68f, 1.16f),
                    bodyBuild = profile.bodyBuild.coerceIn(0.82f, 1.24f),
                    shoulderWidth = profile.shoulderWidth.coerceIn(0.84f, 1.24f),
                    faceRoundness = profile.faceRoundness.coerceIn(0.86f, 1.16f),
                    skinTone = profile.skinTone,
                    hairStyle = profile.hairStyle,
                    hairColor = profile.hairColor,
                    eyeColor = profile.eyeColor,
                    outfitStyle = profile.outfitStyle,
                    outfitColor = profile.outfitColor,
                    glassesOn = profile.glassesOn,
                    appearanceJson = json,
                    updatedAtMs = now
                )
            )
            Result.success(newChar)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun switchActiveCharacter(userId: String, characterId: String): Result<SavedCharacter> {
        return try {
            val target = dao.getSavedCharacter(characterId)
                ?: return Result.failure(IllegalArgumentException("Kayıtlı karakter bulunamadı."))
            if (target.userId != userId) {
                return Result.failure(IllegalStateException("Yetkisiz karakter erişimi."))
            }
            val current = dao.getProfile(userId)
                ?: return Result.failure(IllegalStateException("Sim profili bulunamadı."))
            val now = System.currentTimeMillis()
            dao.clearActiveCharacterFlag(userId)
            val activated = target.copy(isActive = true, updatedAtMs = now)
            dao.upsertSavedCharacter(activated)

            val appear = appearanceFromJson(target.appearanceJson)
            dao.upsertProfile(
                current.copy(
                    fullName = target.fullName,
                    penName = target.penName,
                    gender = target.gender,
                    bodyFrame = target.bodyFrame,
                    clothingPreference = target.clothingPreference,
                    facialHair = appear.facialHair,
                    personalityTraits = target.personalityTraits,
                    bodyHeight = appear.bodyHeight,
                    bodyBuild = appear.bodyBuild,
                    shoulderWidth = appear.shoulderWidth,
                    faceRoundness = appear.faceRoundness,
                    skinTone = appear.skinTone,
                    hairStyle = appear.hairStyle,
                    hairColor = appear.hairColor,
                    eyeColor = appear.eyeColor,
                    outfitStyle = appear.outfitStyle,
                    outfitColor = appear.outfitColor,
                    glassesOn = appear.glassesOn,
                    appearanceJson = target.appearanceJson,
                    updatedAtMs = now
                )
            )
            Result.success(activated.toModel())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSavedCharacter(userId: String, characterId: String): Result<Unit> {
        return try {
            val slots = dao.getSavedCharacters(userId)
            val target = slots.firstOrNull { it.id == characterId } ?: return Result.success(Unit)
            if (slots.size <= 1) {
                return Result.failure(IllegalStateException("En az bir kayıtlı karakter kalmalıdır."))
            }
            dao.deleteSavedCharacter(characterId)
            if (target.isActive) {
                val next = slots.first { it.id != characterId }
                switchActiveCharacter(userId, next.id)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- 10x8 Sims 4 Starter House (Walls, Doors, Windows, Rooms, Furniture) ---

    suspend fun ensureStarterHomeSeeded(userId: String) {
        val now = System.currentTimeMillis()
        if (dao.countHomeWalls(userId) == 0) {
            buildStarterHouseWalls(userId).forEach { dao.upsertHomeWall(it.toEntity(now)) }
        }
        if (dao.countHomeFurniture(userId) == 0) {
            buildStarterHouseFurniture(userId).forEach { dao.upsertHomeFurniture(it.toEntity(now)) }
        }
    }

    suspend fun resetToModernStarterHome(userId: String): Result<Unit> = try {
        val now = System.currentTimeMillis()
        dao.deleteAllHomeWalls(userId)
        dao.deleteAllHomeFurniture(userId)
        buildStarterHouseWalls(userId).forEach { dao.upsertHomeWall(it.toEntity(now)) }
        buildStarterHouseFurniture(userId).forEach { dao.upsertHomeFurniture(it.toEntity(now)) }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun ensureSimRelationshipsSeeded(userId: String) {
        if (dao.countSimRelationships(userId) > 0) return
        val now = System.currentTimeMillis()
        val townSims = listOf(
            SimNpcState(
                id = "rel_${userId}_defne",
                userId = userId,
                npcId = "npc_defne",
                name = "Defne Karahan",
                traitLabel = "Yaratıcı · Romantik",
                role = SimRole.NEIGHBOR,
                friendship = 28,
                romance = 10,
                routine = RoutineActivity.COFFEE,
                posX = -15.2f,
                posZ = -11.5f,
                facing = 0.2f,
                skinTone = "#F6DEC8",
                hairStyle = "LONG",
                hairColor = "#3B281E",
                outfitStyle = "TRENCH",
                outfitColor = "#2F6E7E",
                bodyBuild = 0.94f,
                bodyHeight = 0.98f
            ),
            SimNpcState(
                id = "rel_${userId}_mert",
                userId = userId,
                npcId = "npc_mert",
                name = "Mert Özdemir",
                traitLabel = "Hırslı · Enerjik",
                role = SimRole.NEIGHBOR,
                friendship = 22,
                romance = 0,
                routine = RoutineActivity.WORK,
                posX = 15.8f,
                posZ = -11.5f,
                facing = 2.9f,
                skinTone = "#E8BFA0",
                hairStyle = "SHORT",
                hairColor = "#1E1A18",
                outfitStyle = "BLAZER",
                outfitColor = "#A84A35",
                bodyBuild = 1.12f,
                bodyHeight = 1.06f
            ),
            SimNpcState(
                id = "rel_${userId}_zeynep",
                userId = userId,
                npcId = "npc_zeynep",
                name = "Zeynep Arslan",
                traitLabel = "Sosyal Kelebek · Neşeli",
                role = SimRole.NEIGHBOR,
                friendship = 32,
                romance = 14,
                routine = RoutineActivity.STROLL,
                posX = -1.2f,
                posZ = 16.5f,
                facing = 0.0f,
                skinTone = "#F6DEC8",
                hairStyle = "BUN",
                hairColor = "#6B432A",
                outfitStyle = "SWEATER",
                outfitColor = "#4F6F61",
                bodyBuild = 0.92f,
                bodyHeight = 0.96f
            ),
            SimNpcState(
                id = "rel_${userId}_caner",
                userId = userId,
                npcId = "npc_caner",
                name = "Caner Demirtaş",
                traitLabel = "Gurme · Neşeli",
                role = SimRole.NEIGHBOR,
                friendship = 20,
                romance = 5,
                routine = RoutineActivity.STROLL,
                posX = -12.5f,
                posZ = 11.2f,
                facing = -0.4f,
                skinTone = "#D49B72",
                hairStyle = "CURLY",
                hairColor = "#2C1E1A",
                outfitStyle = "CASUAL",
                outfitColor = "#8E5C3E",
                bodyBuild = 1.05f,
                bodyHeight = 1.02f
            ),
            SimNpcState(
                id = "rel_${userId}_emre",
                userId = userId,
                npcId = "npc_emre",
                name = "Emre Kaya",
                traitLabel = "Enerjik · Titiz",
                role = SimRole.NEIGHBOR,
                friendship = 18,
                romance = 8,
                routine = RoutineActivity.HOME_RELAX,
                posX = 14.5f,
                posZ = 10.5f,
                facing = 1.6f,
                skinTone = "#B87A52",
                hairStyle = "PONYTAIL",
                hairColor = "#1E1A18",
                outfitStyle = "SPORT",
                outfitColor = "#D49B38",
                bodyBuild = 0.98f,
                bodyHeight = 1.01f
            )
        )
        townSims.forEach { dao.upsertSimRelationship(it.toEntity(now)) }
    }

    // --- Home Walls ---

    fun observeHomeWalls(userId: String): Flow<List<HomeWallSegment>> =
        dao.observeHomeWalls(userId).map { list -> list.map { it.toModel() } }

    suspend fun upsertHomeWall(wall: HomeWallSegment): Result<Unit> {
        return try {
            dao.upsertHomeWall(wall.toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHomeWall(wallId: String): Result<Unit> {
        return try {
            dao.deleteHomeWall(wallId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Home Furniture ---

    fun observeHomeFurniture(userId: String): Flow<List<PlacedFurniture>> =
        dao.observeHomeFurniture(userId).map { list -> list.map { it.toModel() } }

    suspend fun upsertHomeFurniture(item: PlacedFurniture): Result<Unit> {
        return try {
            dao.upsertHomeFurniture(item.toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHomeFurniture(itemId: String): Result<Unit> {
        return try {
            dao.deleteHomeFurniture(itemId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Sim Relationships & Family ---

    fun observeSimRelationships(userId: String): Flow<List<SimNpcState>> =
        dao.observeSimRelationships(userId).map { list -> list.map { it.toModel() } }

    suspend fun upsertSimRelationship(sim: SimNpcState): Result<Unit> {
        return try {
            dao.upsertSimRelationship(sim.toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Inventory ---

    fun observeInventory(userId: String): Flow<List<InventoryItem>> =
        dao.observeInventory(userId).map { list -> list.map { it.toModel() } }

    suspend fun getInventorySnapshot(userId: String): List<InventoryItem> =
        dao.getInventory(userId).map { it.toModel() }

    suspend fun getHomeFurnitureSnapshot(userId: String): List<PlacedFurniture> =
        dao.getHomeFurniture(userId).map { it.toModel() }

    suspend fun getHomeWallsSnapshot(userId: String): List<HomeWallSegment> =
        dao.getHomeWalls(userId).map { it.toModel() }

    suspend fun getManuscriptsSnapshot(userId: String): List<Manuscript> =
        dao.getManuscripts(userId).map { it.toModel() }

    suspend fun exportBackupJson(userId: String): Result<String> =
        GameBackupManager.exportBackupJson(userId, dao)

    suspend fun importBackupJson(userId: String, rawJson: String): Result<BackupImportSummary> =
        GameBackupManager.importBackupJson(userId, rawJson, dao)

    suspend fun restoreFullAccountFromCloud(
        userId: String,
        cloudProfile: CloudUserProfileDoc?,
        cloudCharacters: List<SavedCharacter>,
        cloudInventory: List<InventoryItem>,
        cloudFurniture: List<PlacedFurniture>,
        cloudWalls: List<HomeWallSegment>,
        cloudManuscripts: List<Manuscript>
    ): Result<Int> {
        return try {
            ensureWorldSeeded()
            var restoredCount = 0

            // 1. Restore character slots first (if cloud has newer/missing entries)
            val normalizedChars = cloudCharacters.map { it.copy(userId = userId) }
            for (ch in normalizedChars) {
                if (ch.id.isBlank()) continue
                val existingChar = dao.getSavedCharacter(ch.id)
                if (existingChar == null || ch.updatedAtMs > existingChar.updatedAtMs) {
                    dao.upsertSavedCharacter(ch.toEntity(ch.updatedAtMs.coerceAtLeast(System.currentTimeMillis())))
                    restoredCount++
                }
            }

            val activeCloudChar = normalizedChars.firstOrNull { it.isActive }
                ?: normalizedChars.firstOrNull()

            // 2. Restore or merge player profile
            val localProfile = dao.getProfile(userId)
            val cloudUpdatedMs = maxOf(
                cloudProfile?.updatedAt?.toDate()?.time ?: 0L,
                activeCloudChar?.updatedAtMs ?: 0L
            ).coerceAtLeast(System.currentTimeMillis())

            val hasCloudAccountData = cloudProfile != null ||
                activeCloudChar != null ||
                cloudInventory.isNotEmpty() ||
                cloudFurniture.isNotEmpty() ||
                cloudWalls.isNotEmpty() ||
                cloudManuscripts.isNotEmpty()

            if (localProfile == null && hasCloudAccountData) {
                val rawCharApp = activeCloudChar?.appearanceJson.orEmpty()
                val rawProfApp = cloudProfile?.appearanceJson.orEmpty()
                val preferredAppJson = rawCharApp.ifBlank { rawProfApp }.ifBlank { rawProfApp }
                val worldMeta = parseWorldMetaFromAppearanceJson(rawProfApp)
                    ?: parseWorldMetaFromAppearanceJson(rawCharApp)
                val appear = appearanceFromJson(preferredAppJson)

                val resolvedFullName = (cloudProfile?.fullName?.ifBlank { activeCloudChar?.fullName.orEmpty() }
                    ?: activeCloudChar?.fullName.orEmpty()).trim().take(50).ifBlank { "Yazar" }
                val resolvedPenName = (cloudProfile?.penName?.ifBlank { activeCloudChar?.penName.orEmpty() }
                    ?: activeCloudChar?.penName.orEmpty()).trim().take(50).ifBlank { resolvedFullName }
                val resolvedBackground = (cloudProfile?.background?.ifBlank { activeCloudChar?.background.orEmpty() }
                    ?: activeCloudChar?.background.orEmpty()).take(40).ifBlank { "ROMANCI" }

                val reconstructed = PlayerProfile(
                    id = userId,
                    userId = userId,
                    fullName = resolvedFullName,
                    penName = resolvedPenName,
                    gender = activeCloudChar?.gender?.ifBlank { "WOMAN" } ?: "WOMAN",
                    bodyFrame = activeCloudChar?.bodyFrame?.ifBlank { appear.genderFrame } ?: appear.genderFrame,
                    clothingPreference = activeCloudChar?.clothingPreference?.ifBlank { "EVERYTHING" } ?: "EVERYTHING",
                    facialHair = appear.facialHair,
                    background = resolvedBackground,
                    aspiration = activeCloudChar?.aspiration?.ifBlank { "BESTSELLER" } ?: "BESTSELLER",
                    personalityTraits = activeCloudChar?.personalityTraits.orEmpty(),
                    careerId = activeCloudChar?.careerId?.ifBlank { "WRITER" } ?: "WRITER",
                    money = (cloudProfile?.money ?: 1500L).coerceIn(0L, 100_000_000L),
                    reputation = (cloudProfile?.reputation ?: 10L).toInt().coerceIn(0, 1_000_000),
                    readers = (cloudProfile?.readers ?: 0L).toInt().coerceIn(0, 100_000_000),
                    posX = cloudProfile?.posX ?: -1.8,
                    posZ = cloudProfile?.posZ ?: 4.0,
                    facing = cloudProfile?.facing ?: 0.0,
                    bodyHeight = appear.bodyHeight,
                    bodyBuild = appear.bodyBuild,
                    shoulderWidth = appear.shoulderWidth,
                    faceRoundness = appear.faceRoundness,
                    skinTone = appear.skinTone,
                    hairStyle = appear.hairStyle,
                    hairColor = appear.hairColor,
                    eyeColor = appear.eyeColor,
                    outfitStyle = appear.outfitStyle,
                    outfitColor = appear.outfitColor,
                    glassesOn = appear.glassesOn,
                    spouseName = cloudProfile?.spouseName.orEmpty(),
                    homeFloorStyle = worldMeta?.homeFloorStyle?.ifBlank { HomeFloorStyle.OAK_PARQUET.name }
                        ?: HomeFloorStyle.OAK_PARQUET.name,
                    homeWallStyle = worldMeta?.homeWallStyle?.ifBlank { HomeWallStyle.WARM_PLASTER.name }
                        ?: HomeWallStyle.WARM_PLASTER.name,
                    homeTier = (cloudProfile?.homeTier ?: (worldMeta?.homeTier?.toLong() ?: 1L)).toInt().coerceIn(1, 5),
                    homeRegionId = worldMeta?.homeRegionId?.ifBlank { "MODA" } ?: "MODA",
                    appearanceJson = preferredAppJson.take(2500),
                    lastSeenMs = cloudUpdatedMs,
                    createdAtMs = cloudProfile?.createdAt?.toDate()?.time ?: cloudUpdatedMs,
                    updatedAtMs = cloudUpdatedMs
                )
                dao.upsertProfile(reconstructed.toEntity(cloudUpdatedMs))
                restoredCount++

                // Ensure at least 1 active SavedCharacter exists locally if cloud only had users/{uid} doc
                if (dao.getSavedCharacters(userId).isEmpty()) {
                    dao.upsertSavedCharacter(
                        SavedCharacter(
                            id = "chr_${userId.take(10)}_${cloudUpdatedMs}",
                            userId = userId,
                            slotName = "Karakter 1",
                            fullName = reconstructed.fullName,
                            penName = reconstructed.penName,
                            gender = reconstructed.gender,
                            bodyFrame = reconstructed.bodyFrame,
                            clothingPreference = reconstructed.clothingPreference,
                            background = reconstructed.background,
                            aspiration = reconstructed.aspiration,
                            careerId = reconstructed.careerId,
                            personalityTraits = reconstructed.personalityTraits,
                            appearanceJson = reconstructed.appearanceJson,
                            isActive = true,
                            createdAtMs = reconstructed.createdAtMs,
                            updatedAtMs = cloudUpdatedMs
                        ).toEntity(cloudUpdatedMs)
                    )
                }

                dao.getAccountById(userId)?.let { acc ->
                    if (acc.displayName.isBlank() || acc.displayName == "Bulut Yazarı") {
                        dao.upsertAccount(acc.copy(displayName = reconstructed.penName.take(40)))
                    }
                }
            } else if (localProfile != null && cloudProfile != null) {
                val merged = mergeProfileFromCloud(
                    userId = userId,
                    cloudMoney = cloudProfile.money,
                    cloudReputation = cloudProfile.reputation.toInt(),
                    cloudReaders = cloudProfile.readers.toInt(),
                    cloudHomeTier = cloudProfile.homeTier.toInt(),
                    cloudSpouseName = cloudProfile.spouseName,
                    cloudBackground = cloudProfile.background,
                    cloudAppearanceJson = cloudProfile.appearanceJson,
                    cloudUpdatedAtMs = cloudProfile.updatedAt?.toDate()?.time ?: 0L,
                    cloudFullName = cloudProfile.fullName,
                    cloudPenName = cloudProfile.penName
                ).getOrDefault(false)
                if (merged) restoredCount++
            }

            // 3. Restore inventory, furniture, walls & manuscripts
            for (item in cloudInventory) {
                if (mergeInventoryItemFromCloud(userId, item).getOrDefault(false)) {
                    restoredCount++
                }
            }
            restoredCount += mergeHomeFurnitureFromCloud(userId, cloudFurniture).getOrDefault(0)
            restoredCount += mergeHomeWallsFromCloud(userId, cloudWalls).getOrDefault(0)
            for (ms in cloudManuscripts) {
                if (mergeManuscriptFromCloud(userId, ms).getOrDefault(false)) {
                    restoredCount++
                }
            }

            if (dao.getProfile(userId) != null) {
                // Only seed missing starter home parts if both local and cloud are empty
                ensureStarterHomeSeeded(userId)
                ensureSimRelationshipsSeeded(userId)
            }

            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mergeProfileFromCloud(
        userId: String,
        cloudMoney: Long,
        cloudReputation: Int,
        cloudReaders: Int,
        cloudHomeTier: Int,
        cloudSpouseName: String,
        cloudBackground: String,
        cloudAppearanceJson: String,
        cloudUpdatedAtMs: Long,
        cloudFullName: String = "",
        cloudPenName: String = ""
    ): Result<Boolean> {
        return try {
            val local = dao.getProfile(userId) ?: return Result.success(false)
            val cloudIsNewer = cloudUpdatedAtMs > local.updatedAtMs + 2_000L
            val cloudNotOlder = cloudUpdatedAtMs >= local.updatedAtMs - 2_000L
            val localLooksFreshStarter = local.money <= 1_800L && local.reputation <= 15 && local.homeTier <= 1 && local.readers <= 10
            val cloudHasProgress = cloudMoney > local.money || cloudReputation > local.reputation || cloudHomeTier > local.homeTier || cloudReaders > local.readers
            val needsMetadataBackfill = cloudNotOlder && (
                (local.appearanceJson.isBlank() && cloudAppearanceJson.isNotBlank()) ||
                    (local.spouseName.isBlank() && cloudSpouseName.isNotBlank())
                )
            if (!cloudIsNewer && !(localLooksFreshStarter && cloudHasProgress) && !needsMetadataBackfill) {
                return Result.success(false)
            }
            val worldMeta = parseWorldMetaFromAppearanceJson(cloudAppearanceJson)
            val updated = local.copy(
                fullName = local.fullName.ifBlank { cloudFullName.take(50) },
                penName = local.penName.ifBlank { cloudPenName.take(50) },
                money = maxOf(local.money, cloudMoney.coerceIn(0L, 100_000_000L)),
                reputation = maxOf(local.reputation, cloudReputation.coerceIn(0, 1_000_000)),
                readers = maxOf(local.readers, cloudReaders.coerceIn(0, 100_000_000)),
                homeTier = maxOf(local.homeTier, cloudHomeTier.coerceIn(1, 5)),
                homeFloorStyle = if (cloudIsNewer && worldMeta != null && worldMeta.homeFloorStyle.isNotBlank()) {
                    worldMeta.homeFloorStyle
                } else {
                    local.homeFloorStyle
                },
                homeWallStyle = if (cloudIsNewer && worldMeta != null && worldMeta.homeWallStyle.isNotBlank()) {
                    worldMeta.homeWallStyle
                } else {
                    local.homeWallStyle
                },
                homeRegionId = if (cloudIsNewer && worldMeta != null && worldMeta.homeRegionId.isNotBlank()) {
                    worldMeta.homeRegionId
                } else {
                    local.homeRegionId
                },
                spouseName = local.spouseName.ifBlank { cloudSpouseName.take(60) },
                background = local.background.ifBlank { cloudBackground.take(40) },
                appearanceJson = if (local.appearanceJson.isBlank() && cloudAppearanceJson.isNotBlank()) {
                    cloudAppearanceJson.take(2500)
                } else {
                    local.appearanceJson
                },
                updatedAtMs = maxOf(local.updatedAtMs, cloudUpdatedAtMs)
            )
            dao.upsertProfile(updated)
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mergeInventoryItemFromCloud(userId: String, item: InventoryItem): Result<Boolean> {
        return try {
            val safeRef = item.refKey.trim().take(120)
            if (safeRef.isBlank()) return Result.success(false)
            val existing = dao.getInventoryByRef(userId, safeRef)
            if (existing != null) {
                val mergedQty = maxOf(existing.quantity, item.quantity.coerceIn(1, 9999))
                val mergedVal = maxOf(existing.value, item.value.coerceIn(0L, 100_000_000L))
                if (mergedQty == existing.quantity && mergedVal == existing.value) {
                    return Result.success(false)
                }
                dao.upsertInventoryItem(existing.copy(quantity = mergedQty, value = mergedVal))
                return Result.success(true)
            }
            val safeId = item.id.ifBlank { "inv_${userId}_${safeRef.hashCode().toUInt()}" }
            dao.upsertInventoryItem(
                item.copy(
                    id = safeId,
                    userId = userId,
                    refKey = safeRef,
                    title = item.title.take(100),
                    value = item.value.coerceIn(0L, 100_000_000L),
                    quantity = item.quantity.coerceIn(1, 9999)
                ).toEntity()
            )
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mergeHomeFurnitureFromCloud(userId: String, items: List<PlacedFurniture>): Result<Int> {
        return try {
            if (items.isEmpty()) return Result.success(0)
            val localIds = dao.getHomeFurniture(userId).map { it.id }.toSet()
            var added = 0
            for (item in items) {
                if (item.id.isBlank() || item.id in localIds) continue
                dao.upsertHomeFurniture(
                    item.copy(
                        userId = userId,
                        gridX = item.gridX.coerceIn(-30, 30),
                        gridZ = item.gridZ.coerceIn(-30, 30),
                        rotationQuarter = item.rotationQuarter.coerceIn(0, 3)
                    ).toEntity()
                )
                added++
            }
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mergeHomeWallsFromCloud(userId: String, walls: List<HomeWallSegment>): Result<Int> {
        return try {
            if (walls.isEmpty()) return Result.success(0)
            val localIds = dao.getHomeWalls(userId).map { it.id }.toSet()
            var added = 0
            for (wall in walls) {
                if (wall.id.isBlank() || wall.id in localIds) continue
                dao.upsertHomeWall(
                    wall.copy(
                        userId = userId,
                        gridX = wall.gridX.coerceIn(-30, 30),
                        gridZ = wall.gridZ.coerceIn(-30, 30)
                    ).toEntity()
                )
                added++
            }
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mergeManuscriptFromCloud(userId: String, ms: Manuscript): Result<Boolean> {
        return try {
            val safeId = ms.id.ifBlank { return Result.success(false) }
            val existing = dao.getManuscript(safeId)
            if (existing != null && existing.updatedAtMs >= ms.updatedAtMs) {
                return Result.success(false)
            }
            dao.upsertManuscript(
                ms.copy(userId = userId).toEntity(docId = safeId, uid = userId, now = ms.updatedAtMs.coerceAtLeast(System.currentTimeMillis()))
            )
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addInventoryItem(
        userId: String,
        category: InventoryCategory,
        refKey: String,
        title: String,
        value: Long
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val existing = dao.getInventoryByRef(userId, refKey)
            if (existing != null) {
                dao.upsertInventoryItem(existing.copy(quantity = existing.quantity + 1))
            } else {
                dao.upsertInventoryItem(
                    InventoryItemEntity(
                        id = "inv_${now}_${UUID.randomUUID().toString().take(6)}",
                        userId = userId,
                        category = category.name,
                        refKey = refKey,
                        title = title.take(80),
                        value = value.coerceAtLeast(10L),
                        quantity = 1,
                        createdAtMs = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setInventoryStateValue(
        userId: String,
        category: InventoryCategory,
        refKey: String,
        title: String,
        value: Long
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val safeRef = refKey.trim().take(120)
            val safeValue = value.coerceIn(0L, 100_000_000L)
            val existing = dao.getInventoryByRef(userId, safeRef)
            if (existing != null) {
                dao.upsertInventoryItem(existing.copy(title = title.take(80), value = safeValue, quantity = 1))
            } else {
                dao.upsertInventoryItem(
                    InventoryItemEntity(
                        id = "inv_${now}_${UUID.randomUUID().toString().take(6)}",
                        userId = userId,
                        category = category.name,
                        refKey = safeRef,
                        title = title.take(80),
                        value = safeValue,
                        quantity = 1,
                        createdAtMs = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun consumeInventoryItem(item: InventoryItem): Result<Unit> {
        return try {
            if (item.quantity > 1) {
                dao.upsertInventoryItem(item.copy(quantity = item.quantity - 1).toEntity())
            } else {
                dao.deleteInventoryItem(item.id)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Profile Updates ---

    suspend fun updateProfileFields(userId: String, fields: Map<String, Any>): Result<Unit> {
        return try {
            val current = dao.getProfile(userId)
                ?: return Result.failure(IllegalStateException("Sim profili bulunamadı."))
            val now = System.currentTimeMillis()
            val updated = current.copy(
                money = (fields["money"] as? Number)?.toLong()?.coerceIn(0L, 100_000_000L) ?: current.money,
                hunger = (fields["hunger"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.hunger,
                energy = (fields["energy"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.energy,
                inspiration = (fields["inspiration"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.inspiration,
                hygiene = (fields["hygiene"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.hygiene,
                funNeed = (fields["funNeed"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.funNeed,
                socialNeed = (fields["socialNeed"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.socialNeed,
                reputation = (fields["reputation"] as? Number)?.toInt()?.coerceIn(0, 1_000_000) ?: current.reputation,
                readers = (fields["readers"] as? Number)?.toInt()?.coerceIn(0, 100_000_000) ?: current.readers,
                careerId = (fields["careerId"] as? String)?.take(40) ?: current.careerId,
                careerLevel = (fields["careerLevel"] as? Number)?.toInt()?.coerceIn(1, 5) ?: current.careerLevel,
                workProgress = (fields["workProgress"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.workProgress,
                isWorking = (fields["isWorking"] as? Boolean) ?: current.isWorking,
                aspiration = (fields["aspiration"] as? String)?.take(40) ?: current.aspiration,
                personalityTraits = (fields["personalityTraits"] as? String)?.take(120) ?: current.personalityTraits,
                ownedRing = (fields["ownedRing"] as? String)?.take(60) ?: current.ownedRing,
                spouseName = (fields["spouseName"] as? String)?.take(50) ?: current.spouseName,
                spouseUid = (fields["spouseUid"] as? String)?.take(128) ?: current.spouseUid,
                weddingVenue = (fields["weddingVenue"] as? String)?.take(60) ?: current.weddingVenue,
                spouseMoney = (fields["spouseMoney"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: current.spouseMoney,
                prenupSigned = (fields["prenupSigned"] as? Boolean) ?: current.prenupSigned,
                childName = (fields["childName"] as? String)?.take(50) ?: current.childName,
                childAgeStage = (fields["childAgeStage"] as? String)?.take(30) ?: current.childAgeStage,
                homeFloorStyle = (fields["homeFloorStyle"] as? String)?.take(40) ?: current.homeFloorStyle,
                homeWallStyle = (fields["homeWallStyle"] as? String)?.take(40) ?: current.homeWallStyle,
                homeTier = (fields["homeTier"] as? Number)?.toInt()?.coerceIn(1, 5) ?: current.homeTier,
                homeRegionId = (fields["homeRegionId"] as? String)?.take(32)?.ifBlank { current.homeRegionId } ?: current.homeRegionId,
                posX = (fields["posX"] as? Number)?.toDouble() ?: current.posX,
                posZ = (fields["posZ"] as? Number)?.toDouble() ?: current.posZ,
                facing = (fields["facing"] as? Number)?.toDouble() ?: current.facing,
                visitedCountries = (fields["visitedCountries"] as? String)?.take(400) ?: current.visitedCountries,
                lastSeenMs = now,
                updatedAtMs = now
            )
            dao.upsertProfile(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Manuscripts ---

    fun observeManuscripts(userId: String): Flow<List<Manuscript>> =
        dao.observeManuscripts(userId).map { list -> list.map { it.toModel() } }

    suspend fun createManuscript(ms: Manuscript): Result<String> {
        return try {
            val docId = "ms_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val now = System.currentTimeMillis()
            dao.upsertManuscript(ms.toEntity(docId = docId, uid = ms.userId, now = now))
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateManuscript(manuscriptId: String, fields: Map<String, Any>): Result<Unit> {
        return try {
            val current = dao.getManuscript(manuscriptId)
                ?: return Result.failure(IllegalArgumentException("Taslak bulunamadı."))
            val now = System.currentTimeMillis()
            val updated = current.copy(
                title = (fields["title"] as? String)?.trim()?.take(120)?.ifBlank { current.title } ?: current.title,
                chapterText = (fields["chapterText"] as? String)?.take(25000) ?: current.chapterText,
                wordCount = (fields["wordCount"] as? Number)?.toInt()?.coerceIn(0, 500_000) ?: current.wordCount,
                quality = (fields["quality"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.quality,
                venueBonus = (fields["venueBonus"] as? Number)?.toInt()?.coerceIn(0, 50) ?: current.venueBonus,
                publisherMode = (fields["publisherMode"] as? String) ?: current.publisherMode,
                publisherName = (fields["publisherName"] as? String)?.take(80) ?: current.publisherName,
                royaltyRate = (fields["royaltyRate"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.royaltyRate,
                advanceAmount = (fields["advanceAmount"] as? Number)?.toInt()?.coerceAtLeast(0) ?: current.advanceAmount,
                paperType = (fields["paperType"] as? String)?.take(40) ?: current.paperType,
                bindingType = (fields["bindingType"] as? String)?.take(40) ?: current.bindingType,
                printRun = (fields["printRun"] as? Number)?.toInt()?.coerceIn(0, 500_000) ?: current.printRun,
                unitPrice = (fields["unitPrice"] as? Number)?.toInt()?.coerceIn(0, 10_000) ?: current.unitPrice,
                isbn = (fields["isbn"] as? String)?.take(40) ?: current.isbn,
                bandrolCode = (fields["bandrolCode"] as? String)?.take(40) ?: current.bandrolCode,
                stage = (fields["stage"] as? String) ?: current.stage,
                stageProgress = (fields["stageProgress"] as? Number)?.toInt()?.coerceIn(0, 100) ?: current.stageProgress,
                copiesSold = (fields["copiesSold"] as? Number)?.toInt()?.coerceAtLeast(0) ?: current.copiesSold,
                totalRevenue = (fields["totalRevenue"] as? Number)?.toInt()?.coerceAtLeast(0) ?: current.totalRevenue,
                contractYears = (fields["contractYears"] as? Number)?.toInt()?.coerceIn(1, 10) ?: current.contractYears,
                edition = (fields["edition"] as? Number)?.toInt()?.coerceAtLeast(1) ?: current.edition,
                revisionRequired = (fields["revisionRequired"] as? Boolean) ?: current.revisionRequired,
                revisionNote = (fields["revisionNote"] as? String)?.take(400) ?: current.revisionNote,
                signingEventDone = (fields["signingEventDone"] as? Boolean) ?: current.signingEventDone,
                pendingRoyalty = (fields["pendingRoyalty"] as? Number)?.toInt()?.coerceAtLeast(0) ?: current.pendingRoyalty,
                translatedLanguages = (fields["translatedLanguages"] as? String)?.take(300) ?: current.translatedLanguages,
                updatedAtMs = now
            )
            dao.upsertManuscript(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Presence ---

    fun observeOnlinePresence(): Flow<List<PlayerPresence>> =
        dao.observeOnlinePresences().map { list -> list.map { it.toModel() } }

    suspend fun upsertPresence(presence: PlayerPresence): Result<Unit> {
        return try {
            dao.upsertPresence(presence.toEntity())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Chat ---

    fun observeChatMessages(): Flow<List<ChatMessage>> =
        dao.observeChatMessages("moda_square").map { list -> list.map { it.toModel() }.takeLast(45) }

    suspend fun sendChatMessage(
        senderId: String,
        senderName: String,
        text: String,
        kind: String = "CHAT",
        triggerNpcReply: Boolean = true
    ): Result<ChatMessage> {
        return try {
            val trimmed = text.trim().take(280)
            require(trimmed.isNotEmpty()) { "Mesaj boş olamaz." }
            val now = System.currentTimeMillis()
            val msgId = "msg_${now}_${UUID.randomUUID().toString().take(6)}"
            val entity = ChatMessageEntity(
                id = msgId,
                channelId = "moda_square",
                senderId = senderId,
                senderName = senderName.trim().take(50).ifBlank { "Sim" },
                text = trimmed,
                messageKind = kind,
                createdAtMs = now
            )
            dao.insertChatMessage(entity)
            if (kind == "CHAT" && triggerNpcReply) {
                scheduleNpcChatReply(senderName, trimmed)
            }
            Result.success(entity.toModel())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scheduleNpcChatReply(playerName: String, message: String) {
        backgroundScope.launch {
            delay(1200L)
            val lower = message.lowercase()
            val (npcId, npcName, reply) = when {
                lower.contains("kahve") || lower.contains("kafe") ->
                    Triple("npc_defne", "Defne Karahan", "$playerName, Moda Kafe'de masam boş; gel bir kahve içelim!")
                lower.contains("iş") || lower.contains("terfi") || lower.contains("kariyer") ->
                    Triple("npc_mert", "Mert Özdemir", "Harika gidiyor $playerName! Kariyer Merkezi'nde sıkı çalışınca terfi çabuk geliyor.")
                else ->
                    Triple("npc_zeynep", "Zeynep Arslan", "Merhaba $playerName! Bugün Sahil Parkı'nda hava harika.")
            }
            val now = System.currentTimeMillis()
            dao.insertChatMessage(
                ChatMessageEntity(
                    id = "npc_msg_${now}_${UUID.randomUUID().toString().take(4)}",
                    channelId = "moda_square",
                    senderId = npcId,
                    senderName = npcName,
                    text = reply,
                    messageKind = "CHAT",
                    createdAtMs = now
                )
            )
        }
    }

    // --- Social Events ---

    fun observeSocialEvents(userId: String): Flow<List<SocialEvent>> =
        dao.observeSocialEvents(userId).map { list -> list.map { it.toModel() } }

    suspend fun createSocialEvent(
        fromUid: String,
        fromName: String,
        toUid: String,
        toName: String,
        eventType: String,
        ringName: String = "",
        venueName: String = "",
        note: String = ""
    ): Result<SocialEvent> {
        return try {
            require(toUid.isNotBlank() && toUid != fromUid) { "Geçerli bir Sim seçmelisin." }
            val now = System.currentTimeMillis()
            val evId = "ev_${now}_${UUID.randomUUID().toString().take(6)}"
            val event = SocialEventEntity(
                id = evId,
                fromUid = fromUid,
                fromName = fromName.trim().take(50).ifBlank { "Sim" },
                toUid = toUid,
                toName = toName.trim().take(50).ifBlank { "Sim" },
                eventType = eventType,
                status = "PENDING",
                ringName = ringName.take(60),
                venueName = venueName.take(60),
                note = note.take(200),
                createdAtMs = now,
                updatedAtMs = now
            )
            dao.upsertSocialEvent(event)
            if (toUid.startsWith("npc_")) {
                scheduleNpcSocialResponse(event)
            }
            Result.success(event.toModel())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scheduleNpcSocialResponse(ev: SocialEventEntity) {
        backgroundScope.launch {
            delay(1000L)
            val now = System.currentTimeMillis()
            dao.upsertSocialEvent(ev.copy(status = "ACCEPTED", updatedAtMs = now))
            if (ev.eventType == "MARRIAGE_PROPOSAL") {
                val profile = dao.getProfile(ev.fromUid)
                if (profile != null && profile.spouseName.isBlank()) {
                    dao.upsertProfile(
                        profile.copy(
                            spouseName = ev.toName,
                            spouseUid = ev.toUid,
                            weddingVenue = ev.venueName,
                            spouseMoney = if (profile.spouseMoney == 0L) 34_000L else profile.spouseMoney,
                            reputation = profile.reputation + 15,
                            updatedAtMs = now
                        )
                    )
                }
            }
        }
    }

    suspend fun respondToSocialEvent(event: SocialEvent, accept: Boolean): Result<SocialEvent> {
        return try {
            val current = dao.getSocialEvent(event.id)
            val newStatus = if (accept) "ACCEPTED" else "DECLINED"
            val now = System.currentTimeMillis()
            val updatedEntity = if (current != null) {
                current.copy(status = newStatus, updatedAtMs = now)
            } else {
                SocialEventEntity(
                    id = event.id,
                    fromUid = event.fromUid,
                    fromName = event.fromName,
                    toUid = event.toUid,
                    toName = event.toName,
                    eventType = event.eventType,
                    status = newStatus,
                    ringName = event.ringName,
                    venueName = event.venueName,
                    note = event.note,
                    createdAtMs = event.createdAtMs,
                    updatedAtMs = now
                )
            }
            dao.upsertSocialEvent(updatedEntity)
            Result.success(updatedEntity.toModel())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertSocialEvent(event: SocialEvent) {
        dao.upsertSocialEvent(
            SocialEventEntity(
                id = event.id,
                fromUid = event.fromUid,
                fromName = event.fromName,
                toUid = event.toUid,
                toName = event.toName,
                eventType = event.eventType,
                status = event.status,
                ringName = event.ringName,
                venueName = event.venueName,
                note = event.note,
                createdAtMs = event.createdAtMs,
                updatedAtMs = event.updatedAtMs
            )
        )
    }

    // --- Showcase Books ---

    fun observeShowcaseBooks(): Flow<List<ShowcaseBook>> =
        dao.observeShowcaseBooks().map { list -> list.map { it.toModel() } }

    suspend fun publishToShowcase(ms: Manuscript): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val bookId = "bk_${ms.id}"
            dao.upsertShowcaseBook(
                ShowcaseBookEntity(
                    id = bookId,
                    userId = ms.userId,
                    title = ms.title.trim().take(120).ifBlank { "Yeni Kitap" },
                    authorName = ms.authorName.trim().take(60).ifBlank { "Yazar" },
                    publisherName = ms.publisherName.trim().take(80).ifBlank { "Bağımsız Basım" },
                    genre = ms.genre.take(40).ifBlank { "Roman" },
                    synopsis = ms.synopsis.take(500),
                    isbn = ms.isbn.take(40),
                    quality = ms.quality.coerceIn(0, 100),
                    unitPrice = ms.unitPrice.coerceIn(0, 10_000),
                    copiesSold = ms.copiesSold.coerceAtLeast(0),
                    listedActive = true,
                    coverHex = ms.coverHex.take(12),
                    createdAtMs = now,
                    updatedAtMs = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertShowcaseBook(book: ShowcaseBook): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            dao.upsertShowcaseBook(
                ShowcaseBookEntity(
                    id = book.id,
                    userId = book.userId,
                    title = book.title.trim().take(120).ifBlank { "Yeni Kitap" },
                    authorName = book.authorName.trim().take(60).ifBlank { "Yazar" },
                    publisherName = book.publisherName.trim().take(80).ifBlank { "Bağımsız Basım" },
                    genre = book.genre.take(40).ifBlank { "Roman" },
                    synopsis = book.synopsis.take(500),
                    isbn = book.isbn.take(40),
                    quality = book.quality.coerceIn(0, 100),
                    unitPrice = book.unitPrice.coerceIn(0, 10_000),
                    copiesSold = book.copiesSold.coerceAtLeast(0),
                    listedActive = book.listedActive,
                    coverHex = book.coverHex.take(12),
                    createdAtMs = book.createdAtMs,
                    updatedAtMs = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun incrementShowcaseCopiesSold(bookId: String, delta: Int = 1, fallbackBook: ShowcaseBook? = null): Result<Int> {
        return try {
            val safeDelta = delta.coerceAtLeast(1)
            val now = System.currentTimeMillis()
            val existing = dao.getShowcaseBook(bookId)
            val newSold = if (existing != null) {
                val updatedCount = existing.copiesSold + safeDelta
                dao.upsertShowcaseBook(existing.copy(copiesSold = updatedCount, updatedAtMs = now))
                updatedCount
            } else if (fallbackBook != null) {
                val updatedCount = fallbackBook.copiesSold + safeDelta
                dao.upsertShowcaseBook(
                    ShowcaseBookEntity(
                        id = fallbackBook.id,
                        userId = fallbackBook.userId,
                        title = fallbackBook.title.trim().take(120).ifBlank { "Yeni Kitap" },
                        authorName = fallbackBook.authorName.trim().take(60).ifBlank { "Yazar" },
                        publisherName = fallbackBook.publisherName.trim().take(80).ifBlank { "Bağımsız Basım" },
                        genre = fallbackBook.genre.take(40).ifBlank { "Roman" },
                        synopsis = fallbackBook.synopsis.take(500),
                        isbn = fallbackBook.isbn.take(40),
                        quality = fallbackBook.quality.coerceIn(0, 100),
                        unitPrice = fallbackBook.unitPrice.coerceIn(0, 10_000),
                        copiesSold = updatedCount,
                        listedActive = fallbackBook.listedActive,
                        coverHex = fallbackBook.coverHex.take(12),
                        createdAtMs = fallbackBook.createdAtMs,
                        updatedAtMs = now
                    )
                )
                updatedCount
            } else {
                0
            }
            Result.success(newSold)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun creditLocalAuthorRoyalty(
        authorUserId: String,
        bookId: String,
        royaltyAmount: Long,
        copiesDelta: Int = 1
    ): Result<Boolean> {
        return try {
            if (authorUserId.isBlank() || authorUserId.startsWith("npc_")) {
                return Result.success(false)
            }
            val authorProfile = dao.getProfile(authorUserId) ?: return Result.success(false)
            val now = System.currentTimeMillis()
            dao.upsertProfile(
                authorProfile.copy(
                    money = (authorProfile.money + royaltyAmount.coerceAtLeast(0L)).coerceIn(0L, 100_000_000L),
                    readers = (authorProfile.readers + copiesDelta).coerceIn(0, 100_000_000),
                    reputation = (authorProfile.reputation + 2).coerceIn(0, 1_000_000),
                    updatedAtMs = now
                )
            )
            val manuscriptId = bookId.removePrefix("bk_")
            val ms = dao.getManuscript(manuscriptId)
            if (ms != null) {
                dao.upsertManuscript(
                    ms.copy(
                        copiesSold = ms.copiesSold + copiesDelta,
                        totalRevenue = ms.totalRevenue + royaltyAmount.toInt().coerceAtLeast(0),
                        updatedAtMs = now
                    )
                )
            }
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Helpers ---

    private fun isCloudAccount(account: LocalAccountEntity): Boolean =
        account.username.startsWith("cloud_") && account.passwordHash.isBlank() && !account.isQuickGuest

    private fun checkLoginLockout(normalizedUsername: String): Long? {
        val state = failedAttemptsByUser[normalizedUsername] ?: return null
        val remainingMs = state.lockedUntilMs - System.currentTimeMillis()
        if (remainingMs <= 0L) {
            if (state.lockedUntilMs > 0L) failedAttemptsByUser.remove(normalizedUsername)
            return null
        }
        return (remainingMs + 999L) / 1000L
    }

    private fun recordFailedAttempt(normalizedUsername: String) {
        val now = System.currentTimeMillis()
        val prev = failedAttemptsByUser[normalizedUsername]
        val nextCount = if (prev == null || (prev.lockedUntilMs in 1..now)) 1 else prev.count + 1
        val lockedUntil = if (nextCount >= MAX_FAILED_LOGIN_ATTEMPTS) now + LOGIN_LOCKOUT_MS else 0L
        failedAttemptsByUser[normalizedUsername] = FailedLoginState(nextCount, lockedUntil)
    }

    private fun clearFailedAttempts(normalizedUsername: String) {
        failedAttemptsByUser.remove(normalizedUsername)
    }

    private fun normalizeUsername(raw: String): String =
        raw.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), "_")

    private fun normalizeRecoveryCode(raw: String): String =
        raw.trim().uppercase(Locale.ROOT).replace("-", "").replace(" ", "")

    private fun normalizeSecurityAnswer(raw: String): String =
        raw.trim().lowercase(Locale.forLanguageTag("tr-TR")).replace(Regex("\\s+"), " ")

    private fun generateRecoveryCode(): String {
        val random = SecureRandom()
        val chars = RECOVERY_CODE_CHARS
        val part1 = buildString(4) { repeat(4) { append(chars[random.nextInt(chars.length)]) } }
        val part2 = buildString(2) { repeat(2) { append(chars[random.nextInt(chars.length)]) } }
        return "INK-$part1-$part2"
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, salt: String): String {
        val algorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            "PBKDF2WithHmacSHA256"
        } else {
            "PBKDF2WithHmacSHA1"
        }
        val prefix = if (algorithm == "PBKDF2WithHmacSHA256") "pbkdf2_sha256" else "pbkdf2_sha1"
        val derived = derivePbkdf2(password, salt, algorithm, PBKDF2_ITERATIONS)
        return "$prefix$$PBKDF2_ITERATIONS$$derived"
    }

    private fun verifyPassword(password: String, salt: String, storedHash: String): Pair<Boolean, Boolean> {
        if (storedHash.isBlank()) return false to false
        val parts = storedHash.split("$")
        return when {
            parts.size == 3 && (parts[0] == "pbkdf2_sha256" || parts[0] == "pbkdf2_sha1") -> {
                val iterations = parts[1].toIntOrNull()?.coerceIn(10_000, 500_000) ?: PBKDF2_ITERATIONS
                val algorithm = if (parts[0] == "pbkdf2_sha256") "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"
                val expected = parts[2].toByteArray(Charsets.UTF_8)
                val actual = runCatching {
                    derivePbkdf2(password, salt, algorithm, iterations).toByteArray(Charsets.UTF_8)
                }.getOrNull() ?: return false to false
                val matches = MessageDigest.isEqual(actual, expected)
                val needsUpgrade = matches && iterations < PBKDF2_ITERATIONS
                matches to needsUpgrade
            }
            else -> {
                // Legacy SHA-256 verification with constant-time compare + automatic PBKDF2 upgrade
                val legacy = legacySha256(password, salt).toByteArray(Charsets.UTF_8)
                val expected = storedHash.toByteArray(Charsets.UTF_8)
                val matches = MessageDigest.isEqual(legacy, expected)
                matches to matches
            }
        }
    }

    private fun derivePbkdf2(password: String, salt: String, algorithm: String, iterations: Int): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            salt.toByteArray(Charsets.UTF_8),
            iterations,
            256
        )
        val factory = SecretKeyFactory.getInstance(algorithm)
        val encoded = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return encoded.joinToString("") { "%02x".format(it) }
    }

    private fun legacySha256(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val PBKDF2_ITERATIONS = 120_000
        private const val MAX_FAILED_LOGIN_ATTEMPTS = 5
        private const val LOGIN_LOCKOUT_MS = 30_000L
        private const val RECOVERY_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

        val SECURITY_QUESTIONS: List<String> = listOf(
            "İlk okulunun adı nedir?",
            "En sevdiğin kitap karakteri kimdir?",
            "Çocukluğunda yaşadığın semt veya şehir?",
            "İlk evcil hayvanının adı nedir?",
            "En sevdiğin kahve veya çay mekânı?"
        )
    }
}
