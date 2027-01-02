package com.example.data.remote

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.FurnitureKind
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.InventoryCategory
import com.example.data.model.InventoryItem
import com.example.data.model.Manuscript
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.PresenceWorldMeta
import com.example.data.model.SavedCharacter
import com.example.data.model.ShowcaseBook
import com.example.data.model.SocialEvent
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.embedWorldMetaInAppearanceJson
import com.example.data.model.parseWorldMetaFromAppearanceJson
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ExistingCloudAccountException(message: String) : IllegalStateException(message)

@Keep
@IgnoreExtraProperties
data class CloudPresenceDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val penName: String = "",
    val onlineActive: Boolean = true,
    val posX: Double = 0.0,
    val posZ: Double = 0.0,
    val facing: Double = 0.0,
    val venueName: String = "Moda",
    val seatedTyping: Boolean = false,
    val skinTone: String = "#E4B896",
    val hairStyle: String = "WAVY",
    val hairColor: String = "#2C1E1A",
    val outfitStyle: String = "TRENCH",
    val outfitColor: String = "#2F6E7E",
    val glassesOn: Boolean = false,
    val spouseName: String = "",
    val genderFrame: String = "FEMININE",
    val facialHair: String = "NONE",
    val appearanceJson: String = "",
    val platform: String = "ANDROID",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): PlayerPresence {
        val meta = parseWorldMetaFromAppearanceJson(appearanceJson)
        return PlayerPresence(
            id = id.ifBlank { userId },
            userId = userId,
            penName = penName,
            onlineActive = onlineActive,
            posX = posX,
            posZ = posZ,
            facing = facing,
            venueName = venueName,
            seatedTyping = seatedTyping,
            skinTone = skinTone,
            hairStyle = hairStyle,
            hairColor = hairColor,
            outfitStyle = outfitStyle,
            outfitColor = outfitColor,
            glassesOn = glassesOn,
            spouseName = spouseName,
            platform = platform,
            genderFrame = genderFrame.ifBlank {
                if (outfitStyle == "DRESS") "FEMININE" else if (outfitStyle == "VEST") "MASCULINE" else "FEMININE"
            },
            facialHair = facialHair.ifBlank { "NONE" },
            appearanceJson = appearanceJson,
            activeRegionId = meta?.activeRegionId ?: "MODA",
            homeRegionId = meta?.homeRegionId ?: "MODA",
            homeTier = meta?.homeTier ?: 1,
            homeFloorStyle = meta?.homeFloorStyle ?: HomeFloorStyle.OAK_PARQUET.name,
            homeWallStyle = meta?.homeWallStyle ?: HomeWallStyle.WARM_PLASTER.name,
            homeFurnitureSummary = meta?.furnitureSummary ?: "",
            updatedAtMs = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudSavedCharacterDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val slotName: String = "Karakter",
    val fullName: String = "",
    val penName: String = "",
    val gender: String = "WOMAN",
    val bodyFrame: String = "FEMININE",
    val clothingPreference: String = "EVERYTHING",
    val background: String = "ROMANCI",
    val aspiration: String = "BESTSELLER",
    val careerId: String = "WRITER",
    val personalityTraits: String = "",
    val appearanceJson: String = "",
    @get:PropertyName("isActive")
    @PropertyName("isActive")
    val isActive: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): SavedCharacter = SavedCharacter(
        id = id,
        userId = userId,
        slotName = slotName,
        fullName = fullName,
        penName = penName,
        gender = gender,
        bodyFrame = bodyFrame,
        clothingPreference = clothingPreference,
        background = background,
        aspiration = aspiration,
        careerId = careerId,
        personalityTraits = personalityTraits,
        appearanceJson = appearanceJson,
        isActive = isActive,
        createdAtMs = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        updatedAtMs = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudSocialEventDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toName: String = "",
    val participantUids: List<String> = emptyList(),
    val eventType: String = "FRIEND_REQUEST",
    val status: String = "PENDING",
    val ringName: String = "",
    val venueName: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): SocialEvent = SocialEvent(
        id = id,
        fromUid = fromUid,
        fromName = fromName,
        toUid = toUid,
        toName = toName,
        participantUids = participantUids,
        eventType = eventType,
        status = status,
        ringName = ringName,
        venueName = venueName,
        note = note,
        createdAtMs = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        updatedAtMs = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudChatMessageDoc(
    @DocumentId val id: String = "",
    val channelId: String = "moda_square",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageKind: String = "CHAT",
    val senderPlatform: String = "ANDROID",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toModel(): ChatMessage = ChatMessage(
        id = id,
        channelId = channelId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        messageKind = messageKind,
        senderPlatform = senderPlatform,
        createdAtMs = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudShowcaseBookDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val authorName: String = "",
    val publisherName: String = "",
    val genre: String = "Roman",
    val synopsis: String = "",
    val isbn: String = "",
    val quality: Long = 60L,
    val unitPrice: Long = 210L,
    val copiesSold: Long = 0L,
    val listedActive: Boolean = true,
    val coverHex: String = "#A84A35",
    val authorPlatform: String = "ANDROID",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): ShowcaseBook = ShowcaseBook(
        id = id,
        userId = userId,
        title = title,
        authorName = authorName,
        publisherName = publisherName,
        genre = genre,
        synopsis = synopsis,
        isbn = isbn,
        quality = quality.toInt(),
        unitPrice = unitPrice.toInt(),
        copiesSold = copiesSold.toInt(),
        listedActive = listedActive,
        coverHex = coverHex,
        authorPlatform = authorPlatform,
        createdAtMs = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        updatedAtMs = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudUserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val penName: String = "",
    val money: Long = 0L,
    val reputation: Long = 0L,
    val readers: Long = 0L,
    val background: String = "",
    val spouseName: String = "",
    val homeTier: Long = 1L,
    val posX: Double = 0.0,
    val posZ: Double = 0.0,
    val facing: Double = 0.0,
    val appearanceJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudInventoryItemDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = InventoryCategory.ART.name,
    val refKey: String = "",
    val title: String = "",
    val value: Long = 0L,
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): InventoryItem = InventoryItem(
        id = id,
        userId = userId,
        category = InventoryCategory.entries.firstOrNull { it.name == category } ?: InventoryCategory.ART,
        refKey = refKey,
        title = title,
        value = value.coerceIn(0L, 100_000_000L),
        quantity = quantity.toInt().coerceIn(1, 9999)
    )
}

@Keep
@IgnoreExtraProperties
data class CloudHomeFurnitureDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kind: String = FurnitureKind.DESK.name,
    val gridX: Long = 0L,
    val gridZ: Long = 0L,
    val rotationQuarter: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): PlacedFurniture = PlacedFurniture(
        id = id,
        userId = userId,
        kind = FurnitureKind.entries.firstOrNull { it.name == kind } ?: FurnitureKind.DESK,
        gridX = gridX.toInt().coerceIn(-30, 30),
        gridZ = gridZ.toInt().coerceIn(-30, 30),
        rotationQuarter = rotationQuarter.toInt().coerceIn(0, 3)
    )
}

@Keep
@IgnoreExtraProperties
data class CloudHomeWallDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gridX: Long = 0L,
    val gridZ: Long = 0L,
    val orientation: String = WallOrientation.NORTH.name,
    val wallKind: String = WallKind.SOLID.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): HomeWallSegment = HomeWallSegment(
        id = id,
        userId = userId,
        gridX = gridX.toInt().coerceIn(-30, 30),
        gridZ = gridZ.toInt().coerceIn(-30, 30),
        orientation = WallOrientation.entries.firstOrNull { it.name == orientation } ?: WallOrientation.NORTH,
        kind = WallKind.entries.firstOrNull { it.name == wallKind } ?: WallKind.SOLID
    )
}

@Keep
@IgnoreExtraProperties
data class CloudManuscriptDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val authorName: String = "",
    val genre: String = "Roman",
    val synopsis: String = "",
    val chapterText: String = "",
    val wordCount: Long = 0L,
    val quality: Long = 0L,
    val publisherMode: String = "SELF_PUBLISH",
    val publisherName: String = "",
    val royaltyRate: Long = 0L,
    val advanceAmount: Long = 0L,
    val printRun: Long = 0L,
    val unitPrice: Long = 0L,
    val isbn: String = "",
    val stage: String = "DRAFT",
    val stageProgress: Long = 0L,
    val copiesSold: Long = 0L,
    val totalRevenue: Long = 0L,
    val contractYears: Long = 3L,
    val edition: Long = 1L,
    val coverHex: String = "#A84A35",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toModel(): Manuscript = Manuscript(
        id = id,
        userId = userId,
        title = title,
        authorName = authorName,
        genre = genre,
        synopsis = synopsis,
        chapterText = chapterText,
        wordCount = wordCount.toInt().coerceIn(0, 500_000),
        quality = quality.toInt().coerceIn(0, 100),
        publisherMode = publisherMode,
        publisherName = publisherName,
        royaltyRate = royaltyRate.toInt().coerceIn(0, 100),
        advanceAmount = advanceAmount.toInt().coerceIn(0, 100_000_000),
        printRun = printRun.toInt().coerceIn(0, 500_000),
        unitPrice = unitPrice.toInt().coerceIn(0, 10_000),
        isbn = isbn,
        stage = stage,
        stageProgress = stageProgress.toInt().coerceIn(0, 100),
        copiesSold = copiesSold.toInt().coerceIn(0, 100_000_000),
        totalRevenue = totalRevenue.toInt().coerceIn(0, 100_000_000),
        contractYears = contractYears.toInt().coerceIn(1, 10),
        edition = edition.toInt().coerceIn(1, 1000),
        coverHex = coverHex,
        createdAtMs = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        updatedAtMs = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

class CloudMultiplayerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Çevrimiçi bulut oturumu bulunamadı.")
        }
        return uid
    }

    suspend fun warmAuthSession(forceRefresh: Boolean = false) {
        val user = auth.currentUser ?: return
        try {
            user.getIdToken(forceRefresh).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-fatal: let subsequent Firestore call surface the concrete exception if offline/expired.
        }
    }

    // --- Real-Time Cross-Platform Observers (Android APK <-> Apple Web) ---

    fun observeOnlinePlayers(): Flow<List<PlayerPresence>> = flow {
        val uid = requireUserId()
        val path = "presence"
        emitAll(
            db.collection(path)
                .whereEqualTo("onlineActive", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudPresenceDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toModel() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeChatMessages(): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chat_messages"
        emitAll(
            db.collection(path)
                .whereEqualTo("channelId", "moda_square")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudChatMessageDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .map { it.toModel() }
                        .sortedBy { it.createdAtMs }
                        .takeLast(50)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeShowcaseBooks(): Flow<List<ShowcaseBook>> = flow {
        val uid = requireUserId()
        val path = "showcase_books"
        emitAll(
            db.collection(path)
                .whereEqualTo("listedActive", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudShowcaseBookDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .map { it.toModel() }
                        .sortedByDescending { it.copiesSold }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSocialEvents(): Flow<List<SocialEvent>> = flow {
        val uid = requireUserId()
        val path = "social_events"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudSocialEventDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .map { it.toModel() }
                        .sortedByDescending { it.updatedAtMs }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Cloud Sync Mutations ---

    suspend fun syncUserProfile(
        profile: PlayerProfile,
        posX: Float,
        posZ: Float,
        facing: Float
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            if (profile.userId.isNotBlank() && profile.userId != uid) {
                return Result.failure(
                    IllegalStateException("Profil UID uyuşmazlığı nedeniyle bulut yazımı engellendi.")
                )
            }
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val safeFullName = profile.fullName.trim().take(60).ifBlank { "Yazar" }
            val safePenName = profile.penName.trim().take(60).ifBlank { "Yazar" }
            val safePosX = posX.takeIf { it.isFinite() }?.toDouble()?.coerceIn(-200.0, 200.0) ?: 0.0
            val safePosZ = posZ.takeIf { it.isFinite() }?.toDouble()?.coerceIn(-200.0, 200.0) ?: 0.0
            val safeFacing = facing.takeIf { it.isFinite() }?.toDouble()?.coerceIn(-200.0, 200.0) ?: 0.0
            if (existingSnap.exists()) {
                val updates = mapOf<String, Any>(
                    "fullName" to safeFullName,
                    "penName" to safePenName,
                    "money" to profile.money.coerceIn(0L, 100_000_000L),
                    "reputation" to profile.reputation.coerceIn(0, 1_000_000).toLong(),
                    "readers" to profile.readers.coerceIn(0, 100_000_000).toLong(),
                    "background" to profile.background.take(40),
                    "spouseName" to profile.spouseName.take(60),
                    "homeTier" to profile.homeTier.coerceIn(1, 5).toLong(),
                    "posX" to safePosX,
                    "posZ" to safePosZ,
                    "facing" to safeFacing,
                    "appearanceJson" to profile.appearanceJson.take(2500),
                    "platform" to PLATFORM_ANDROID,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            } else {
                val payload = mapOf<String, Any>(
                    "userId" to uid,
                    "fullName" to safeFullName,
                    "penName" to safePenName,
                    "money" to profile.money.coerceIn(0L, 100_000_000L),
                    "reputation" to profile.reputation.coerceIn(0, 1_000_000).toLong(),
                    "readers" to profile.readers.coerceIn(0, 100_000_000).toLong(),
                    "background" to profile.background.take(40),
                    "spouseName" to profile.spouseName.take(60),
                    "homeTier" to profile.homeTier.coerceIn(1, 5).toLong(),
                    "posX" to safePosX,
                    "posZ" to safePosZ,
                    "facing" to safeFacing,
                    "appearanceJson" to profile.appearanceJson.take(2500),
                    "platform" to PLATFORM_ANDROID,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Atomically creates the initial cloud user document ONLY if no account exists yet for this UID.
     * Fails with [ExistingCloudAccountException] if an existing profile document is already present.
     */
    suspend fun createInitialUserProfileIfAbsent(
        profile: PlayerProfile,
        posX: Float,
        posZ: Float,
        facing: Float
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            if (profile.userId.isNotBlank() && profile.userId != uid) {
                return Result.failure(
                    IllegalStateException("Profil UID uyuşmazlığı nedeniyle yeni hesap oluşturulamadı.")
                )
            }
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val safeFullName = profile.fullName.trim().take(60).ifBlank { "Yazar" }
            val safePenName = profile.penName.trim().take(60).ifBlank { "Yazar" }
            val safePosX = posX.takeIf { it.isFinite() }?.toDouble()?.coerceIn(-200.0, 200.0) ?: 0.0
            val safePosZ = posZ.takeIf { it.isFinite() }?.toDouble()?.coerceIn(-200.0, 200.0) ?: 0.0
            val safeFacing = facing.takeIf { it.isFinite() }?.toDouble()?.coerceIn(-200.0, 200.0) ?: 0.0
            val payload = mapOf<String, Any>(
                "userId" to uid,
                "fullName" to safeFullName,
                "penName" to safePenName,
                "money" to profile.money.coerceIn(0L, 100_000_000L),
                "reputation" to profile.reputation.coerceIn(0, 1_000_000).toLong(),
                "readers" to profile.readers.coerceIn(0, 100_000_000).toLong(),
                "background" to profile.background.take(40),
                "spouseName" to profile.spouseName.take(60),
                "homeTier" to profile.homeTier.coerceIn(1, 5).toLong(),
                "posX" to safePosX,
                "posZ" to safePosZ,
                "facing" to safeFacing,
                "appearanceJson" to profile.appearanceJson.take(2500),
                "platform" to PLATFORM_ANDROID,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.runTransaction { transaction ->
                val snap = transaction.get(ref)
                if (snap.exists()) {
                    throw ExistingCloudAccountException(
                        "Bu Google hesabı için zaten kayıtlı bir oyuncu profili mevcut."
                    )
                }
                transaction.set(ref, payload)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ExistingCloudAccountException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchSavedCharacters(): Result<List<SavedCharacter>> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/characters"
        return try {
            val uid = requireUserId()
            path = "users/$uid/characters"
            val snap = db.collection("users").document(uid).collection("characters").get().await()
            val list = snap.toObjects(
                CloudSavedCharacterDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
                .map { it.toModel() }
                .sortedWith(
                    compareByDescending<SavedCharacter> { it.isActive }
                        .thenByDescending { it.updatedAtMs }
                )
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeSavedCharacters(): Flow<List<SavedCharacter>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/characters"
        emitAll(
            db.collection("users").document(uid).collection("characters")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CloudSavedCharacterDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .map { it.toModel() }
                        .sortedByDescending { it.updatedAtMs }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncSavedCharacter(character: SavedCharacter): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/characters"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(character.id.ifBlank { "chr_${System.currentTimeMillis()}" })
            val ref = db.collection("users").document(uid).collection("characters").document(safeId)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val common = mapOf<String, Any>(
                "slotName" to character.slotName.trim().take(40).ifBlank { "Karakter" },
                "fullName" to character.fullName.trim().take(60).ifBlank { "Elif Yılmaz" },
                "penName" to character.penName.trim().take(60).ifBlank { "Elif" },
                "gender" to character.gender.take(30).ifBlank { "WOMAN" },
                "bodyFrame" to character.bodyFrame.take(30).ifBlank { "FEMININE" },
                "clothingPreference" to character.clothingPreference.take(30).ifBlank { "EVERYTHING" },
                "background" to character.background.take(40),
                "aspiration" to character.aspiration.take(40),
                "careerId" to character.careerId.take(40),
                "personalityTraits" to character.personalityTraits.take(120),
                "appearanceJson" to character.appearanceJson.take(2500),
                "isActive" to character.isActive,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                ref.set(
                    common + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedCharacter(characterId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/characters"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(characterId)
            val ref = db.collection("users").document(uid).collection("characters").document(safeId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncManuscript(ms: Manuscript): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/manuscripts"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(ms.id.ifBlank { "ms_${System.currentTimeMillis()}" })
            val ref = db.collection("users").document(uid).collection("manuscripts").document(safeId)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val safeTitle = ms.title.trim().take(120).ifBlank { "Adsız Taslak" }
            val common = mapOf<String, Any>(
                "title" to safeTitle,
                "authorName" to ms.authorName.trim().take(60),
                "genre" to ms.genre.take(40),
                "synopsis" to ms.synopsis.take(600),
                "chapterText" to ms.chapterText.take(25_000),
                "wordCount" to ms.wordCount.coerceIn(0, 500_000).toLong(),
                "quality" to ms.quality.coerceIn(0, 100).toLong(),
                "publisherMode" to ms.publisherMode.take(40),
                "publisherName" to ms.publisherName.take(80),
                "royaltyRate" to ms.royaltyRate.coerceIn(0, 100).toLong(),
                "advanceAmount" to ms.advanceAmount.coerceIn(0, 100_000_000).toLong(),
                "printRun" to ms.printRun.coerceIn(0, 500_000).toLong(),
                "unitPrice" to ms.unitPrice.coerceIn(0, 10_000).toLong(),
                "isbn" to ms.isbn.take(40),
                "stage" to ms.stage.take(40).ifBlank { "DRAFT" },
                "stageProgress" to ms.stageProgress.coerceIn(0, 100).toLong(),
                "copiesSold" to ms.copiesSold.coerceIn(0, 100_000_000).toLong(),
                "totalRevenue" to ms.totalRevenue.coerceIn(0, 100_000_000).toLong(),
                "contractYears" to ms.contractYears.coerceIn(1, 10).toLong(),
                "edition" to ms.edition.coerceIn(1, 1000).toLong(),
                "coverHex" to ms.coverHex.take(12),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                val createPayload = common + mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertPresence(presence: PlayerPresence): Result<Unit> {
        var docPath = "presence/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("presence").document(uid)
            docPath = ref.path
            val safePenName = presence.penName.trim().take(60).ifBlank { "Yazar" }
            val existingSnap = ref.get().await()
            val safeAppearanceJson = embedWorldMetaInAppearanceJson(
                baseAppearanceJson = presence.appearanceJson,
                meta = PresenceWorldMeta(
                    activeRegionId = presence.activeRegionId,
                    homeRegionId = presence.homeRegionId,
                    homeTier = presence.homeTier,
                    homeFloorStyle = presence.homeFloorStyle,
                    homeWallStyle = presence.homeWallStyle,
                    furnitureSummary = presence.homeFurnitureSummary
                )
            )
            val fields = mapOf<String, Any>(
                "penName" to safePenName,
                "onlineActive" to presence.onlineActive,
                "posX" to presence.posX.coerceIn(-200.0, 200.0),
                "posZ" to presence.posZ.coerceIn(-200.0, 200.0),
                "facing" to presence.facing.coerceIn(-200.0, 200.0),
                "venueName" to presence.venueName.take(60).ifBlank { "Moda" },
                "seatedTyping" to presence.seatedTyping,
                "skinTone" to presence.skinTone.take(12),
                "hairStyle" to presence.hairStyle.take(30),
                "hairColor" to presence.hairColor.take(12),
                "outfitStyle" to presence.outfitStyle.take(30),
                "outfitColor" to presence.outfitColor.take(12),
                "glassesOn" to presence.glassesOn,
                "spouseName" to presence.spouseName.take(60),
                "genderFrame" to presence.genderFrame.take(20).ifBlank { "FEMININE" },
                "facialHair" to presence.facialHair.take(20).ifBlank { "NONE" },
                "appearanceJson" to safeAppearanceJson.take(2500),
                "platform" to PLATFORM_ANDROID,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(fields).await()
            } else {
                ref.set(fields + ("userId" to uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setOffline(userId: String): Result<Unit> {
        val docPath = "presence/$userId"
        return try {
            val uid = requireUserId()
            if (uid != userId) return Result.success(Unit)
            val ref = db.collection("presence").document(uid)
            val existingSnap = ref.get().await()
            if (existingSnap.exists()) {
                ref.update(
                    mapOf(
                        "onlineActive" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        senderName: String,
        text: String,
        kind: String = "CHAT"
    ): Result<Unit> {
        var docPath = "chat_messages"
        return try {
            val uid = requireUserId()
            val trimmed = text.trim().take(280)
            require(trimmed.isNotEmpty()) { "Mesaj boş olamaz." }
            val safeKind = if (kind == "EVENT") "EVENT" else "CHAT"
            val msgId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().replace("-", "").take(8)}"
            val ref = db.collection("chat_messages").document(msgId)
            docPath = ref.path
            val payload = mapOf<String, Any>(
                "channelId" to "moda_square",
                "senderId" to uid,
                "senderName" to senderName.trim().take(60).ifBlank { "Yazar" },
                "text" to trimmed,
                "messageKind" to safeKind,
                "senderPlatform" to PLATFORM_ANDROID,
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishShowcaseBook(ms: Manuscript): Result<Unit> {
        var docPath = "showcase_books"
        return try {
            val uid = requireUserId()
            val bookId = sanitizeDocId("bk_${ms.id.ifBlank { System.currentTimeMillis().toString() }}")
            val ref = db.collection("showcase_books").document(bookId)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val common = mapOf<String, Any>(
                "title" to ms.title.trim().take(120).ifBlank { "Yeni Kitap" },
                "authorName" to ms.authorName.trim().take(60).ifBlank { "Yazar" },
                "publisherName" to ms.publisherName.trim().take(80).ifBlank { "Bağımsız Basım" },
                "genre" to ms.genre.take(40).ifBlank { "Roman" },
                "synopsis" to ms.synopsis.take(600),
                "isbn" to ms.isbn.take(40),
                "quality" to ms.quality.coerceIn(0, 100).toLong(),
                "unitPrice" to ms.unitPrice.coerceIn(0, 10_000).toLong(),
                "copiesSold" to ms.copiesSold.coerceIn(0, 100_000_000).toLong(),
                "listedActive" to true,
                "coverHex" to ms.coverHex.take(12),
                "authorPlatform" to PLATFORM_ANDROID,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                ref.set(
                    common + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendSocialEvent(ev: SocialEvent): Result<Unit> {
        var docPath = "social_events"
        return try {
            val uid = requireUserId()
            if (ev.toUid.isBlank() || ev.toUid == uid || ev.toUid.startsWith("npc_")) {
                return Result.success(Unit)
            }
            val safeId = sanitizeDocId(ev.id.ifBlank { "ev_${System.currentTimeMillis()}" })
            val ref = db.collection("social_events").document(safeId)
            docPath = ref.path
            val safeType = when (ev.eventType) {
                "COFFEE_GIFT", "MARRIAGE_PROPOSAL", "MEETUP_INVITE" -> ev.eventType
                else -> "FRIEND_REQUEST"
            }
            val payload = mapOf<String, Any>(
                "fromUid" to uid,
                "fromName" to ev.fromName.trim().take(60).ifBlank { "Yazar" },
                "toUid" to ev.toUid.take(128),
                "toName" to ev.toName.trim().take(60).ifBlank { "Yazar" },
                "participantUids" to listOf(uid, ev.toUid.take(128)),
                "eventType" to safeType,
                "status" to "PENDING",
                "ringName" to ev.ringName.take(80),
                "venueName" to ev.venueName.take(80),
                "note" to ev.note.take(280),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun respondToSocialEvent(eventId: String, accept: Boolean): Result<Unit> {
        val safeId = sanitizeDocId(eventId)
        val docPath = "social_events/$safeId"
        return try {
            requireUserId()
            val ref = db.collection("social_events").document(safeId)
            ref.update(
                mapOf(
                    "status" to if (accept) "ACCEPTED" else "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun findOnlinePlayerByUid(targetUid: String): Result<PlayerPresence?> {
        val cleanUid = targetUid.trim()
        if (cleanUid.isEmpty() || !cleanUid.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) {
            return Result.success(null)
        }
        val docPath = "presence/$cleanUid"
        return try {
            requireUserId()
            val snap = db.collection("presence").document(cleanUid).get().await()
            if (!snap.exists()) return Result.success(null)
            val model = snap.toObject(CloudPresenceDoc::class.java)?.toModel()
            Result.success(model?.takeIf { it.onlineActive && it.userId.isNotBlank() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchUserProfile(): Result<CloudUserProfileDoc?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) return Result.success(null)
            Result.success(
                snap.toObject(
                    CloudUserProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchInventoryItems(): Result<List<InventoryItem>> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory"
        return try {
            val uid = requireUserId()
            path = "users/$uid/inventory"
            val snap = db.collection("users").document(uid).collection("inventory").get().await()
            Result.success(
                snap.toObjects(
                    CloudInventoryItemDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toModel() }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun syncInventoryItem(item: InventoryItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/inventory"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(item.id.ifBlank { "inv_${item.refKey}" })
            val ref = db.collection("users").document(uid).collection("inventory").document(safeId)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val common = mapOf<String, Any>(
                "category" to item.category.name.take(40),
                "refKey" to item.refKey.trim().take(120).ifBlank { safeId },
                "title" to item.title.trim().take(100).ifBlank { "Eşya" },
                "value" to item.value.coerceIn(0L, 100_000_000L),
                "quantity" to item.quantity.coerceIn(1, 9999).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchHomeFurniture(): Result<List<PlacedFurniture>> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/furniture"
        return try {
            val uid = requireUserId()
            path = "users/$uid/furniture"
            val snap = db.collection("users").document(uid).collection("furniture").get().await()
            Result.success(
                snap.toObjects(
                    CloudHomeFurnitureDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toModel() }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun syncHomeFurniture(item: PlacedFurniture): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/furniture"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(item.id.ifBlank { "f_${System.currentTimeMillis()}" })
            val ref = db.collection("users").document(uid).collection("furniture").document(safeId)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val common = mapOf<String, Any>(
                "kind" to item.kind.name.take(40),
                "gridX" to item.gridX.coerceIn(-30, 30).toLong(),
                "gridZ" to item.gridZ.coerceIn(-30, 30).toLong(),
                "rotationQuarter" to item.rotationQuarter.coerceIn(0, 3).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchHomeWalls(): Result<List<HomeWallSegment>> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/walls"
        return try {
            val uid = requireUserId()
            path = "users/$uid/walls"
            val snap = db.collection("users").document(uid).collection("walls").get().await()
            Result.success(
                snap.toObjects(
                    CloudHomeWallDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toModel() }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun syncHomeWall(wall: HomeWallSegment): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/walls"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(wall.id.ifBlank { "w_${wall.gridX}_${wall.gridZ}" })
            val ref = db.collection("users").document(uid).collection("walls").document(safeId)
            docPath = ref.path
            val existingSnap = ref.get().await()
            val common = mapOf<String, Any>(
                "gridX" to wall.gridX.coerceIn(-30, 30).toLong(),
                "gridZ" to wall.gridZ.coerceIn(-30, 30).toLong(),
                "orientation" to wall.orientation.name.take(20),
                "wallKind" to wall.kind.name.take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingSnap.exists()) {
                ref.update(common).await()
            } else {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchManuscripts(): Result<List<Manuscript>> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/manuscripts"
        return try {
            val uid = requireUserId()
            path = "users/$uid/manuscripts"
            val snap = db.collection("users").document(uid).collection("manuscripts").get().await()
            Result.success(
                snap.toObjects(
                    CloudManuscriptDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toModel() }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_${System.currentTimeMillis()}" }

    companion object {
        const val PLATFORM_ANDROID = "ANDROID"
    }
}
