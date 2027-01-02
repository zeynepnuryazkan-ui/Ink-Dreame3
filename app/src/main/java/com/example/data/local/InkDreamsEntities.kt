package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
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
import com.example.data.model.RoutineActivity
import com.example.data.model.SavedCharacter
import com.example.data.model.ShowcaseBook
import com.example.data.model.SimAspiration
import com.example.data.model.SimCareer
import com.example.data.model.SimNpcState
import com.example.data.model.SimRole
import com.example.data.model.SocialEvent
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.PresenceWorldMeta
import com.example.data.model.embedWorldMetaInAppearanceJson
import com.example.data.model.parseWorldMetaFromAppearanceJson

@Entity(
    tableName = "local_accounts",
    indices = [Index(value = ["username"], unique = true)]
)
data class LocalAccountEntity(
    @PrimaryKey val userId: String,
    val username: String,
    val displayName: String,
    val passwordHash: String,
    val salt: String,
    val isQuickGuest: Boolean,
    val createdAtMs: Long,
    val preferredGender: String = "WOMAN",
    val recoveryCodeHash: String = "",
    val recoveryCodeSalt: String = "",
    val securityQuestion: String = "",
    val securityAnswerHash: String = "",
    val securityAnswerSalt: String = ""
)

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val id: Int = 1,
    val activeUserId: String?
)

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val penName: String,
    val gender: String = "WOMAN",
    val bodyFrame: String = "FEMININE",
    val clothingPreference: String = "EVERYTHING",
    val facialHair: String = "NONE",
    val background: String,
    val aspiration: String,
    val personalityTraits: String,
    val careerId: String,
    val careerLevel: Int,
    val workProgress: Int,
    val isWorking: Boolean,
    val money: Long,
    val hunger: Int,
    val energy: Int,
    val inspiration: Int,
    val hygiene: Int,
    val funNeed: Int,
    val socialNeed: Int,
    val reputation: Int,
    val readers: Int,
    val posX: Double,
    val posZ: Double,
    val facing: Double,
    val bodyHeight: Float,
    val bodyBuild: Float,
    val shoulderWidth: Float,
    val faceRoundness: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val eyeColor: String,
    val outfitStyle: String,
    val outfitColor: String,
    val glassesOn: Boolean,
    val ownedRing: String,
    val spouseName: String,
    val spouseUid: String,
    val weddingVenue: String,
    val spouseMoney: Long = 0L,
    val prenupSigned: Boolean = false,
    val childName: String,
    val childAgeStage: String,
    val homeFloorStyle: String,
    val homeWallStyle: String,
    val homeTier: Int,
    val homeRegionId: String = "MODA",
    val appearanceJson: String = "",
    val visitedCountries: String = "",
    val lastSeenMs: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): PlayerProfile = PlayerProfile(
        id = userId,
        userId = userId,
        fullName = fullName,
        penName = penName,
        gender = gender,
        bodyFrame = bodyFrame,
        clothingPreference = clothingPreference,
        facialHair = facialHair,
        background = background,
        aspiration = aspiration,
        personalityTraits = personalityTraits,
        careerId = careerId,
        careerLevel = careerLevel,
        workProgress = workProgress,
        isWorking = isWorking,
        money = money,
        hunger = hunger,
        energy = energy,
        inspiration = inspiration,
        hygiene = hygiene,
        funNeed = funNeed,
        socialNeed = socialNeed,
        reputation = reputation,
        readers = readers,
        posX = posX,
        posZ = posZ,
        facing = facing,
        bodyHeight = bodyHeight,
        bodyBuild = bodyBuild,
        shoulderWidth = shoulderWidth,
        faceRoundness = faceRoundness,
        skinTone = skinTone,
        hairStyle = hairStyle,
        hairColor = hairColor,
        eyeColor = eyeColor,
        outfitStyle = outfitStyle,
        outfitColor = outfitColor,
        glassesOn = glassesOn,
        ownedRing = ownedRing,
        spouseName = spouseName,
        spouseUid = spouseUid,
        weddingVenue = weddingVenue,
        spouseMoney = spouseMoney,
        prenupSigned = prenupSigned,
        childName = childName,
        childAgeStage = childAgeStage,
        homeFloorStyle = homeFloorStyle,
        homeWallStyle = homeWallStyle,
        homeTier = homeTier,
        homeRegionId = homeRegionId.ifBlank { "MODA" },
        appearanceJson = appearanceJson,
        visitedCountries = visitedCountries,
        lastSeenMs = lastSeenMs,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )
}

fun PlayerProfile.toEntity(now: Long = System.currentTimeMillis()): PlayerProfileEntity = PlayerProfileEntity(
    userId = userId,
    fullName = fullName,
    penName = penName,
    gender = gender,
    bodyFrame = bodyFrame,
    clothingPreference = clothingPreference,
    facialHair = facialHair,
    background = background,
    aspiration = aspiration.ifBlank { SimAspiration.BESTSELLER.name },
    personalityTraits = personalityTraits,
    careerId = careerId.ifBlank { SimCareer.WRITER.name },
    careerLevel = careerLevel.coerceIn(1, 5),
    workProgress = workProgress.coerceIn(0, 100),
    isWorking = isWorking,
    money = money,
    hunger = hunger.coerceIn(0, 100),
    energy = energy.coerceIn(0, 100),
    inspiration = inspiration.coerceIn(0, 100),
    hygiene = hygiene.coerceIn(0, 100),
    funNeed = funNeed.coerceIn(0, 100),
    socialNeed = socialNeed.coerceIn(0, 100),
    reputation = reputation,
    readers = readers,
    posX = posX,
    posZ = posZ,
    facing = facing,
    bodyHeight = bodyHeight.coerceIn(0.88f, 1.15f),
    bodyBuild = bodyBuild.coerceIn(0.80f, 1.28f),
    shoulderWidth = shoulderWidth.coerceIn(0.85f, 1.25f),
    faceRoundness = faceRoundness.coerceIn(0.85f, 1.20f),
    skinTone = skinTone,
    hairStyle = hairStyle,
    hairColor = hairColor,
    eyeColor = eyeColor,
    outfitStyle = outfitStyle,
    outfitColor = outfitColor,
    glassesOn = glassesOn,
    ownedRing = ownedRing,
    spouseName = spouseName,
    spouseUid = spouseUid,
    weddingVenue = weddingVenue,
    spouseMoney = spouseMoney.coerceAtLeast(0L),
    prenupSigned = prenupSigned,
    childName = childName,
    childAgeStage = childAgeStage,
    homeFloorStyle = homeFloorStyle.ifBlank { HomeFloorStyle.OAK_PARQUET.name },
    homeWallStyle = homeWallStyle.ifBlank { HomeWallStyle.WARM_PLASTER.name },
    homeTier = homeTier.coerceIn(1, 5),
    homeRegionId = homeRegionId.ifBlank { "MODA" }.take(32),
    appearanceJson = appearanceJson.take(2500),
    visitedCountries = visitedCountries.take(400),
    lastSeenMs = if (lastSeenMs > 0L) lastSeenMs else now,
    createdAtMs = if (createdAtMs > 0L) createdAtMs else now,
    updatedAtMs = now
)

@Entity(
    tableName = "home_walls",
    indices = [Index(value = ["userId"])]
)
data class HomeWallEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val gridX: Int,
    val gridZ: Int,
    val orientation: String,
    val wallKind: String,
    val createdAtMs: Long
) {
    fun toModel(): HomeWallSegment = HomeWallSegment(
        id = id,
        userId = userId,
        gridX = gridX,
        gridZ = gridZ,
        orientation = WallOrientation.entries.firstOrNull { it.name == orientation } ?: WallOrientation.NORTH,
        kind = WallKind.entries.firstOrNull { it.name == wallKind } ?: WallKind.SOLID
    )
}

fun HomeWallSegment.toEntity(now: Long = System.currentTimeMillis()): HomeWallEntity = HomeWallEntity(
    id = id,
    userId = userId,
    gridX = gridX,
    gridZ = gridZ,
    orientation = orientation.name,
    wallKind = kind.name,
    createdAtMs = now
)

@Entity(
    tableName = "home_furniture",
    indices = [Index(value = ["userId"])]
)
data class HomeFurnitureEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val kind: String,
    val gridX: Int,
    val gridZ: Int,
    val rotationQuarter: Int,
    val createdAtMs: Long
) {
    fun toModel(): PlacedFurniture = PlacedFurniture(
        id = id,
        userId = userId,
        kind = FurnitureKind.entries.firstOrNull { it.name == kind } ?: FurnitureKind.DESK,
        gridX = gridX,
        gridZ = gridZ,
        rotationQuarter = rotationQuarter
    )
}

fun PlacedFurniture.toEntity(now: Long = System.currentTimeMillis()): HomeFurnitureEntity = HomeFurnitureEntity(
    id = id,
    userId = userId,
    kind = kind.name,
    gridX = gridX,
    gridZ = gridZ,
    rotationQuarter = rotationQuarter % 4,
    createdAtMs = now
)

@Entity(
    tableName = "sim_relationships",
    indices = [Index(value = ["userId"])]
)
data class SimRelationshipEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val npcId: String,
    val name: String,
    val traitLabel: String,
    val role: String,
    val friendship: Int,
    val romance: Int,
    val routine: String,
    val posX: Float,
    val posZ: Float,
    val facing: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String,
    val bodyBuild: Float,
    val bodyHeight: Float,
    val isChild: Boolean,
    val updatedAtMs: Long
) {
    fun toModel(): SimNpcState = SimNpcState(
        id = id,
        userId = userId,
        npcId = npcId,
        name = name,
        traitLabel = traitLabel,
        role = SimRole.entries.firstOrNull { it.name == role } ?: SimRole.NEIGHBOR,
        friendship = friendship,
        romance = romance,
        routine = RoutineActivity.entries.firstOrNull { it.name == routine } ?: RoutineActivity.STROLL,
        posX = posX,
        posZ = posZ,
        facing = facing,
        skinTone = skinTone,
        hairStyle = hairStyle,
        hairColor = hairColor,
        outfitStyle = outfitStyle,
        outfitColor = outfitColor,
        bodyBuild = bodyBuild,
        bodyHeight = bodyHeight,
        isChild = isChild
    )
}

fun SimNpcState.toEntity(now: Long = System.currentTimeMillis()): SimRelationshipEntity = SimRelationshipEntity(
    id = id,
    userId = userId,
    npcId = npcId,
    name = name,
    traitLabel = traitLabel,
    role = role.name,
    friendship = friendship.coerceIn(0, 100),
    romance = romance.coerceIn(0, 100),
    routine = routine.name,
    posX = posX,
    posZ = posZ,
    facing = facing,
    skinTone = skinTone,
    hairStyle = hairStyle,
    hairColor = hairColor,
    outfitStyle = outfitStyle,
    outfitColor = outfitColor,
    bodyBuild = bodyBuild,
    bodyHeight = bodyHeight,
    isChild = isChild,
    updatedAtMs = now
)

@Entity(
    tableName = "inventory_items",
    indices = [Index(value = ["userId"])]
)
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val category: String,
    val refKey: String,
    val title: String,
    val value: Long,
    val quantity: Int,
    val createdAtMs: Long
) {
    fun toModel(): InventoryItem = InventoryItem(
        id = id,
        userId = userId,
        category = InventoryCategory.entries.firstOrNull { it.name == category } ?: InventoryCategory.ART,
        refKey = refKey,
        title = title,
        value = value,
        quantity = quantity
    )
}

fun InventoryItem.toEntity(now: Long = System.currentTimeMillis()): InventoryItemEntity = InventoryItemEntity(
    id = id,
    userId = userId,
    category = category.name,
    refKey = refKey,
    title = title,
    value = value,
    quantity = quantity.coerceAtLeast(1),
    createdAtMs = now
)

@Entity(
    tableName = "manuscripts",
    indices = [Index(value = ["userId"])]
)
data class ManuscriptEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val genre: String,
    val synopsis: String,
    val chapterText: String,
    val wordCount: Int,
    val quality: Int,
    val stage: String,
    val stageProgress: Int,
    val publisherMode: String,
    val publisherName: String,
    val authorName: String,
    val royaltyRate: Int,
    val advanceAmount: Int,
    val paperType: String,
    val bindingType: String,
    val printRun: Int,
    val unitPrice: Int,
    val isbn: String,
    val bandrolCode: String,
    val copiesSold: Int,
    val totalRevenue: Int,
    val venueBonus: Int,
    val coverHex: String,
    val contractYears: Int = 3,
    val edition: Int = 1,
    val revisionRequired: Boolean = false,
    val revisionNote: String = "",
    val signingEventDone: Boolean = false,
    val pendingRoyalty: Int = 0,
    val translatedLanguages: String = "",
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): Manuscript = Manuscript(
        id = id,
        userId = userId,
        title = title,
        genre = genre,
        synopsis = synopsis,
        chapterText = chapterText,
        wordCount = wordCount,
        quality = quality,
        stage = stage,
        stageProgress = stageProgress,
        publisherMode = publisherMode,
        publisherName = publisherName,
        authorName = authorName,
        royaltyRate = royaltyRate,
        advanceAmount = advanceAmount,
        paperType = paperType,
        bindingType = bindingType,
        printRun = printRun,
        unitPrice = unitPrice,
        isbn = isbn,
        bandrolCode = bandrolCode,
        copiesSold = copiesSold,
        totalRevenue = totalRevenue,
        venueBonus = venueBonus,
        coverHex = coverHex,
        contractYears = contractYears,
        edition = edition,
        revisionRequired = revisionRequired,
        revisionNote = revisionNote,
        signingEventDone = signingEventDone,
        pendingRoyalty = pendingRoyalty,
        translatedLanguages = translatedLanguages,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )
}

fun Manuscript.toEntity(docId: String, uid: String, now: Long = System.currentTimeMillis()): ManuscriptEntity =
    ManuscriptEntity(
        id = docId,
        userId = uid,
        title = title.trim().take(120).ifBlank { "İsimsiz Taslak" },
        genre = genre.take(40).ifBlank { "Roman" },
        synopsis = synopsis.take(1500),
        chapterText = chapterText.take(25000),
        wordCount = wordCount.coerceIn(0, 500_000),
        quality = quality.coerceIn(0, 100),
        stage = stage,
        stageProgress = stageProgress.coerceIn(0, 100),
        publisherMode = publisherMode,
        publisherName = publisherName.take(80),
        authorName = authorName.take(60).ifBlank { "Yazar" },
        royaltyRate = royaltyRate.coerceIn(0, 100),
        advanceAmount = advanceAmount.coerceAtLeast(0),
        paperType = paperType.take(40),
        bindingType = bindingType.take(40),
        printRun = printRun.coerceIn(0, 500_000),
        unitPrice = unitPrice.coerceIn(0, 10_000),
        isbn = isbn.take(40),
        bandrolCode = bandrolCode.take(40),
        copiesSold = copiesSold.coerceAtLeast(0),
        totalRevenue = totalRevenue.coerceAtLeast(0),
        venueBonus = venueBonus.coerceIn(0, 50),
        coverHex = coverHex.take(12),
        contractYears = contractYears.coerceIn(1, 10),
        edition = edition.coerceAtLeast(1),
        revisionRequired = revisionRequired,
        revisionNote = revisionNote.take(400),
        signingEventDone = signingEventDone,
        pendingRoyalty = pendingRoyalty.coerceAtLeast(0),
        translatedLanguages = translatedLanguages.take(300),
        createdAtMs = if (createdAtMs > 0L) createdAtMs else now,
        updatedAtMs = now
    )

@Entity(tableName = "player_presences")
data class PlayerPresenceEntity(
    @PrimaryKey val userId: String,
    val penName: String,
    val onlineActive: Boolean,
    val posX: Double,
    val posZ: Double,
    val facing: Double,
    val venueName: String,
    val seatedTyping: Boolean,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String,
    val glassesOn: Boolean,
    val spouseName: String,
    val genderFrame: String = "FEMININE",
    val facialHair: String = "NONE",
    val appearanceJson: String = "",
    val updatedAtMs: Long
) {
    fun toModel(): PlayerPresence {
        val meta = parseWorldMetaFromAppearanceJson(appearanceJson)
        return PlayerPresence(
            id = userId,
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
            genderFrame = genderFrame,
            facialHair = facialHair,
            appearanceJson = appearanceJson,
            activeRegionId = meta?.activeRegionId ?: "MODA",
            homeRegionId = meta?.homeRegionId ?: "MODA",
            homeTier = meta?.homeTier ?: 1,
            homeFloorStyle = meta?.homeFloorStyle ?: HomeFloorStyle.OAK_PARQUET.name,
            homeWallStyle = meta?.homeWallStyle ?: HomeWallStyle.WARM_PLASTER.name,
            homeFurnitureSummary = meta?.furnitureSummary ?: "",
            updatedAtMs = updatedAtMs
        )
    }
}

fun PlayerPresence.toEntity(now: Long = System.currentTimeMillis()): PlayerPresenceEntity {
    val encodedJson = embedWorldMetaInAppearanceJson(
        baseAppearanceJson = appearanceJson,
        meta = PresenceWorldMeta(
            activeRegionId = activeRegionId,
            homeRegionId = homeRegionId,
            homeTier = homeTier,
            homeFloorStyle = homeFloorStyle,
            homeWallStyle = homeWallStyle,
            furnitureSummary = homeFurnitureSummary
        )
    )
    return PlayerPresenceEntity(
        userId = userId,
        penName = penName.trim().take(50).ifBlank { "Yazar" },
        onlineActive = onlineActive,
        posX = posX.coerceIn(-200.0, 200.0),
        posZ = posZ.coerceIn(-200.0, 200.0),
        facing = facing,
        venueName = venueName.take(60),
        seatedTyping = seatedTyping,
        skinTone = skinTone.take(20),
        hairStyle = hairStyle.take(30),
        hairColor = hairColor.take(20),
        outfitStyle = outfitStyle.take(30),
        outfitColor = outfitColor.take(20),
        glassesOn = glassesOn,
        spouseName = spouseName.take(50),
        genderFrame = genderFrame,
        facialHair = facialHair,
        appearanceJson = encodedJson,
        updatedAtMs = now
    )
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val messageKind: String,
    val createdAtMs: Long
) {
    fun toModel(): ChatMessage = ChatMessage(
        id = id,
        channelId = channelId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        messageKind = messageKind,
        createdAtMs = createdAtMs
    )
}

@Entity(
    tableName = "social_events",
    indices = [Index(value = ["fromUid"]), Index(value = ["toUid"])]
)
data class SocialEventEntity(
    @PrimaryKey val id: String,
    val fromUid: String,
    val fromName: String,
    val toUid: String,
    val toName: String,
    val eventType: String,
    val status: String,
    val ringName: String,
    val venueName: String,
    val note: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toModel(): SocialEvent = SocialEvent(
        id = id,
        fromUid = fromUid,
        fromName = fromName,
        toUid = toUid,
        toName = toName,
        participantUids = listOf(fromUid, toUid),
        eventType = eventType,
        status = status,
        ringName = ringName,
        venueName = venueName,
        note = note,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )
}

@Entity(tableName = "showcase_books")
data class ShowcaseBookEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val authorName: String,
    val publisherName: String,
    val genre: String,
    val synopsis: String,
    val isbn: String,
    val quality: Int,
    val unitPrice: Int,
    val copiesSold: Int,
    val listedActive: Boolean,
    val coverHex: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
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
        quality = quality,
        unitPrice = unitPrice,
        copiesSold = copiesSold,
        listedActive = listedActive,
        coverHex = coverHex,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )
}

@Entity(
    tableName = "saved_characters",
    indices = [Index(value = ["userId"])]
)
data class SavedCharacterEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val slotName: String,
    val fullName: String,
    val penName: String,
    val gender: String,
    val bodyFrame: String,
    val clothingPreference: String,
    val background: String,
    val aspiration: String,
    val careerId: String,
    val personalityTraits: String,
    val appearanceJson: String,
    val isActive: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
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
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )
}

fun SavedCharacter.toEntity(now: Long = System.currentTimeMillis()): SavedCharacterEntity = SavedCharacterEntity(
    id = id,
    userId = userId,
    slotName = slotName.trim().take(40).ifBlank { "Karakter" },
    fullName = fullName.trim().take(50).ifBlank { "Elif Yılmaz" },
    penName = penName.trim().take(50).ifBlank { "Elif" },
    gender = gender.take(30),
    bodyFrame = bodyFrame.take(30),
    clothingPreference = clothingPreference.take(30),
    background = background.take(40),
    aspiration = aspiration.take(40),
    careerId = careerId.take(40),
    personalityTraits = personalityTraits.take(120),
    appearanceJson = appearanceJson.take(2500),
    isActive = isActive,
    createdAtMs = if (createdAtMs > 0L) createdAtMs else now,
    updatedAtMs = now
)
