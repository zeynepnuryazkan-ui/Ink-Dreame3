package com.example.data.local

import com.example.data.model.FurnitureKind
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallStyle
import com.example.data.model.InventoryCategory
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

data class BackupImportSummary(
    val restoredMoney: Long,
    val inventoryMerged: Int,
    val furnitureRestored: Int,
    val wallsRestored: Int,
    val manuscriptsRestored: Int,
    val charactersRestored: Int
)

/**
 * Versioned local JSON backup exporter/importer with SHA-256 integrity verification.
 * Strictly excludes authentication secrets (password hashes, salts, recovery codes, security answers).
 */
object GameBackupManager {
    private const val SCHEMA_VERSION = 1
    private const val MAX_BACKUP_BYTES = 2 * 1024 * 1024
    private const val MAX_ITEMS_PER_SECTION = 500

    suspend fun exportBackupJson(userId: String, dao: InkDreamsDao): Result<String> {
        return try {
            val profile = dao.getProfile(userId)
                ?: return Result.failure(IllegalStateException("Yedeklenecek aktif profil bulunamadı."))
            val inventory = dao.getInventory(userId).take(MAX_ITEMS_PER_SECTION)
            val furniture = dao.getHomeFurniture(userId).take(MAX_ITEMS_PER_SECTION)
            val walls = dao.getHomeWalls(userId).take(MAX_ITEMS_PER_SECTION)
            val manuscripts = dao.getManuscripts(userId).take(MAX_ITEMS_PER_SECTION)
            val characters = dao.getSavedCharacters(userId).take(MAX_ITEMS_PER_SECTION)

            val payload = JSONObject().apply {
                put("schemaVersion", SCHEMA_VERSION)
                put("exportedAtMs", System.currentTimeMillis())
                put("profile", JSONObject().apply {
                    put("fullName", profile.fullName)
                    put("penName", profile.penName)
                    put("gender", profile.gender)
                    put("bodyFrame", profile.bodyFrame)
                    put("clothingPreference", profile.clothingPreference)
                    put("facialHair", profile.facialHair)
                    put("background", profile.background)
                    put("aspiration", profile.aspiration)
                    put("personalityTraits", profile.personalityTraits)
                    put("careerId", profile.careerId)
                    put("careerLevel", profile.careerLevel)
                    put("money", profile.money)
                    put("reputation", profile.reputation)
                    put("readers", profile.readers)
                    put("ownedRing", profile.ownedRing)
                    put("spouseName", profile.spouseName)
                    put("spouseUid", profile.spouseUid)
                    put("weddingVenue", profile.weddingVenue)
                    put("spouseMoney", profile.spouseMoney)
                    put("prenupSigned", profile.prenupSigned)
                    put("childName", profile.childName)
                    put("childAgeStage", profile.childAgeStage)
                    put("homeFloorStyle", profile.homeFloorStyle)
                    put("homeWallStyle", profile.homeWallStyle)
                    put("homeTier", profile.homeTier)
                    put("homeRegionId", profile.homeRegionId)
                    put("appearanceJson", profile.appearanceJson)
                    put("visitedCountries", profile.visitedCountries)
                })
                put("inventory", JSONArray().apply {
                    inventory.forEach { item ->
                        put(JSONObject().apply {
                            put("category", item.category)
                            put("refKey", item.refKey)
                            put("title", item.title)
                            put("value", item.value)
                            put("quantity", item.quantity)
                        })
                    }
                })
                put("furniture", JSONArray().apply {
                    furniture.forEach { item ->
                        put(JSONObject().apply {
                            put("id", item.id)
                            put("kind", item.kind)
                            put("gridX", item.gridX)
                            put("gridZ", item.gridZ)
                            put("rotationQuarter", item.rotationQuarter)
                        })
                    }
                })
                put("walls", JSONArray().apply {
                    walls.forEach { wall ->
                        put(JSONObject().apply {
                            put("id", wall.id)
                            put("gridX", wall.gridX)
                            put("gridZ", wall.gridZ)
                            put("orientation", wall.orientation)
                            put("wallKind", wall.wallKind)
                        })
                    }
                })
                put("manuscripts", JSONArray().apply {
                    manuscripts.forEach { ms ->
                        put(JSONObject().apply {
                            put("title", ms.title)
                            put("genre", ms.genre)
                            put("synopsis", ms.synopsis)
                            put("chapterText", ms.chapterText)
                            put("wordCount", ms.wordCount)
                            put("quality", ms.quality)
                            put("stage", ms.stage)
                            put("stageProgress", ms.stageProgress)
                            put("publisherMode", ms.publisherMode)
                            put("publisherName", ms.publisherName)
                            put("authorName", ms.authorName)
                            put("royaltyRate", ms.royaltyRate)
                            put("advanceAmount", ms.advanceAmount)
                            put("printRun", ms.printRun)
                            put("unitPrice", ms.unitPrice)
                            put("isbn", ms.isbn)
                            put("copiesSold", ms.copiesSold)
                            put("totalRevenue", ms.totalRevenue)
                            put("coverHex", ms.coverHex)
                            put("contractYears", ms.contractYears)
                            put("edition", ms.edition)
                            put("translatedLanguages", ms.translatedLanguages)
                        })
                    }
                })
                put("characters", JSONArray().apply {
                    characters.forEach { ch ->
                        put(JSONObject().apply {
                            put("slotName", ch.slotName)
                            put("fullName", ch.fullName)
                            put("penName", ch.penName)
                            put("gender", ch.gender)
                            put("bodyFrame", ch.bodyFrame)
                            put("clothingPreference", ch.clothingPreference)
                            put("background", ch.background)
                            put("aspiration", ch.aspiration)
                            put("careerId", ch.careerId)
                            put("personalityTraits", ch.personalityTraits)
                            put("appearanceJson", ch.appearanceJson)
                        })
                    }
                })
            }

            val payloadString = payload.toString()
            val envelope = JSONObject().apply {
                put("app", "ink_and_dreams")
                put("schemaVersion", SCHEMA_VERSION)
                put("checksumSha256", sha256Hex(payloadString))
                put("payload", payloadString)
            }
            Result.success(envelope.toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackupJson(
        userId: String,
        rawJson: String,
        dao: InkDreamsDao
    ): Result<BackupImportSummary> {
        return try {
            val bytes = rawJson.toByteArray(Charsets.UTF_8)
            if (bytes.isEmpty() || bytes.size > MAX_BACKUP_BYTES) {
                return Result.failure(IllegalArgumentException("Yedek dosyası boş veya izin verilen boyutu (2 MB) aşıyor."))
            }

            val envelope = JSONObject(rawJson)
            if (envelope.optString("app") != "ink_and_dreams") {
                return Result.failure(IllegalArgumentException("Bu dosya geçerli bir INK & DREAMS yedeği değil."))
            }
            val schema = envelope.optInt("schemaVersion", -1)
            if (schema != SCHEMA_VERSION) {
                return Result.failure(IllegalArgumentException("Desteklenmeyen yedek sürümü: $schema"))
            }
            val payloadString = envelope.optString("payload", "")
            val expectedChecksum = envelope.optString("checksumSha256", "").lowercase()
            if (payloadString.isBlank() || expectedChecksum.length != 64) {
                return Result.failure(IllegalArgumentException("Yedek dosyası eksik veya bozuk."))
            }
            val actualChecksum = sha256Hex(payloadString)
            if (!MessageDigest.isEqual(actualChecksum.toByteArray(Charsets.UTF_8), expectedChecksum.toByteArray(Charsets.UTF_8))) {
                return Result.failure(IllegalArgumentException("Yedek dosyası değiştirilmiş veya bozulmuş (doğrulama başarısız)."))
            }

            val payload = JSONObject(payloadString)
            val now = System.currentTimeMillis()
            val localProfile = dao.getProfile(userId)
                ?: return Result.failure(IllegalStateException("Önce aktif bir karakter oluşturup tekrar dene."))

            // 1. Non-destructive profile merge (keeps higher money, reputation, readers, home tier, career level)
            val pObj = payload.optJSONObject("profile")
            val restoredMoney = if (pObj != null) {
                val backupMoney = pObj.optLong("money", 0L).coerceIn(0L, 100_000_000L)
                val backupRep = pObj.optInt("reputation", 0).coerceIn(0, 1_000_000)
                val backupReaders = pObj.optInt("readers", 0).coerceIn(0, 100_000_000)
                val backupHomeTier = pObj.optInt("homeTier", 1).coerceIn(1, 5)
                val backupCareerLevel = pObj.optInt("careerLevel", 1).coerceIn(1, 10)
                val backupSpouseMoney = pObj.optLong("spouseMoney", 0L).coerceIn(0L, 100_000_000L)
                val mergedMoney = maxOf(localProfile.money, backupMoney)
                val mergedCountries = mergeCommaList(localProfile.visitedCountries, pObj.optString("visitedCountries", "")).take(400)
                val floorCandidate = pObj.optString("homeFloorStyle", localProfile.homeFloorStyle)
                val wallCandidate = pObj.optString("homeWallStyle", localProfile.homeWallStyle)
                dao.upsertProfile(
                    localProfile.copy(
                        money = mergedMoney,
                        reputation = maxOf(localProfile.reputation, backupRep),
                        readers = maxOf(localProfile.readers, backupReaders),
                        homeTier = maxOf(localProfile.homeTier, backupHomeTier),
                        careerLevel = maxOf(localProfile.careerLevel, backupCareerLevel),
                        ownedRing = localProfile.ownedRing.ifBlank { pObj.optString("ownedRing", "").take(60) },
                        spouseName = localProfile.spouseName.ifBlank { pObj.optString("spouseName", "").take(60) },
                        spouseMoney = maxOf(localProfile.spouseMoney, backupSpouseMoney),
                        prenupSigned = localProfile.prenupSigned || pObj.optBoolean("prenupSigned", false),
                        childName = localProfile.childName.ifBlank { pObj.optString("childName", "").take(60) },
                        childAgeStage = localProfile.childAgeStage.ifBlank { pObj.optString("childAgeStage", "").take(30) },
                        homeFloorStyle = HomeFloorStyle.entries.firstOrNull { it.name == floorCandidate }?.name ?: localProfile.homeFloorStyle,
                        homeWallStyle = HomeWallStyle.entries.firstOrNull { it.name == wallCandidate }?.name ?: localProfile.homeWallStyle,
                        homeRegionId = pObj.optString("homeRegionId", localProfile.homeRegionId).take(32).ifBlank { "MODA" },
                        appearanceJson = localProfile.appearanceJson.ifBlank { pObj.optString("appearanceJson", "").take(2500) },
                        visitedCountries = mergedCountries,
                        updatedAtMs = now
                    )
                )
                mergedMoney
            } else {
                localProfile.money
            }

            // 2. Inventory merge (deduplicated by refKey, bound to current userId)
            var inventoryMerged = 0
            val invArr = payload.optJSONArray("inventory") ?: JSONArray()
            for (i in 0 until minOf(invArr.length(), MAX_ITEMS_PER_SECTION)) {
                val obj = invArr.optJSONObject(i) ?: continue
                val refKey = obj.optString("refKey", "").trim().take(120)
                if (refKey.isBlank()) continue
                val catName = obj.optString("category", InventoryCategory.ART.name)
                val safeCategory = InventoryCategory.entries.firstOrNull { it.name == catName }?.name ?: InventoryCategory.ART.name
                val safeTitle = obj.optString("title", "Eşya").trim().take(100).ifBlank { "Eşya" }
                val safeValue = obj.optLong("value", 0L).coerceIn(0L, 100_000_000L)
                val safeQty = obj.optInt("quantity", 1).coerceIn(1, 9999)
                val existing = dao.getInventoryByRef(userId, refKey)
                if (existing != null) {
                    val newQty = maxOf(existing.quantity, safeQty)
                    val newVal = maxOf(existing.value, safeValue)
                    if (newQty > existing.quantity || newVal > existing.value) {
                        dao.upsertInventoryItem(existing.copy(quantity = newQty, value = newVal))
                        inventoryMerged++
                    }
                } else {
                    dao.upsertInventoryItem(
                        InventoryItemEntity(
                            id = "inv_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                            userId = userId,
                            category = safeCategory,
                            refKey = refKey,
                            title = safeTitle,
                            value = safeValue,
                            quantity = safeQty,
                            createdAtMs = now
                        )
                    )
                    inventoryMerged++
                }
            }

            // 3. Home Furniture restore (re-keyed safely under current userId)
            var furnitureRestored = 0
            val furnArr = payload.optJSONArray("furniture") ?: JSONArray()
            val existingFurnKeys = dao.getHomeFurniture(userId)
                .map { "${it.kind}_${it.gridX}_${it.gridZ}" }
                .toMutableSet()
            for (i in 0 until minOf(furnArr.length(), MAX_ITEMS_PER_SECTION)) {
                val obj = furnArr.optJSONObject(i) ?: continue
                val kindName = obj.optString("kind", FurnitureKind.DESK.name)
                val safeKind = FurnitureKind.entries.firstOrNull { it.name == kindName }?.name ?: continue
                val gx = obj.optInt("gridX", 0).coerceIn(-30, 30)
                val gz = obj.optInt("gridZ", 0).coerceIn(-30, 30)
                val rot = obj.optInt("rotationQuarter", 0).coerceIn(0, 3)
                val key = "${safeKind}_${gx}_${gz}"
                if (key in existingFurnKeys) continue
                dao.upsertHomeFurniture(
                    HomeFurnitureEntity(
                        id = "f_${userId}_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                        userId = userId,
                        kind = safeKind,
                        gridX = gx,
                        gridZ = gz,
                        rotationQuarter = rot,
                        createdAtMs = now
                    )
                )
                existingFurnKeys.add(key)
                furnitureRestored++
            }

            // 4. Home Walls restore (re-keyed safely under current userId)
            var wallsRestored = 0
            val wallArr = payload.optJSONArray("walls") ?: JSONArray()
            val existingWallKeys = dao.getHomeWalls(userId)
                .map { "${it.orientation}_${it.gridX}_${it.gridZ}_${it.wallKind}" }
                .toMutableSet()
            for (i in 0 until minOf(wallArr.length(), MAX_ITEMS_PER_SECTION)) {
                val obj = wallArr.optJSONObject(i) ?: continue
                val orientName = obj.optString("orientation", WallOrientation.NORTH.name)
                val kindName = obj.optString("wallKind", WallKind.SOLID.name)
                val safeOrient = WallOrientation.entries.firstOrNull { it.name == orientName }?.name ?: continue
                val safeKind = WallKind.entries.firstOrNull { it.name == kindName }?.name ?: continue
                val gx = obj.optInt("gridX", 0).coerceIn(-30, 30)
                val gz = obj.optInt("gridZ", 0).coerceIn(-30, 30)
                val key = "${safeOrient}_${gx}_${gz}_${safeKind}"
                if (key in existingWallKeys) continue
                dao.upsertHomeWall(
                    HomeWallEntity(
                        id = "w_${userId}_${safeOrient}_${gx}_${gz}",
                        userId = userId,
                        gridX = gx,
                        gridZ = gz,
                        orientation = safeOrient,
                        wallKind = safeKind,
                        createdAtMs = now
                    )
                )
                existingWallKeys.add(key)
                wallsRestored++
            }

            // 5. Manuscripts restore (deduplicated by title)
            var manuscriptsRestored = 0
            val msArr = payload.optJSONArray("manuscripts") ?: JSONArray()
            val existingMsTitles = dao.getManuscripts(userId).map { it.title.trim().lowercase() }.toMutableSet()
            for (i in 0 until minOf(msArr.length(), MAX_ITEMS_PER_SECTION)) {
                val obj = msArr.optJSONObject(i) ?: continue
                val title = obj.optString("title", "").trim().take(120)
                if (title.isBlank() || title.lowercase() in existingMsTitles) continue
                dao.upsertManuscript(
                    ManuscriptEntity(
                        id = "ms_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                        userId = userId,
                        title = title,
                        genre = obj.optString("genre", "Roman").take(40),
                        synopsis = obj.optString("synopsis", "").take(1500),
                        chapterText = obj.optString("chapterText", "").take(25_000),
                        wordCount = obj.optInt("wordCount", 0).coerceIn(0, 500_000),
                        quality = obj.optInt("quality", 0).coerceIn(0, 100),
                        stage = obj.optString("stage", "DRAFT").take(40),
                        stageProgress = obj.optInt("stageProgress", 0).coerceIn(0, 100),
                        publisherMode = obj.optString("publisherMode", "SELF_PUBLISH").take(40),
                        publisherName = obj.optString("publisherName", "").take(80),
                        authorName = obj.optString("authorName", localProfile.penName).take(60),
                        royaltyRate = obj.optInt("royaltyRate", 0).coerceIn(0, 100),
                        advanceAmount = obj.optInt("advanceAmount", 0).coerceIn(0, 100_000_000),
                        paperType = "Ivory 70gr",
                        bindingType = "Karton Kapak",
                        printRun = obj.optInt("printRun", 0).coerceIn(0, 500_000),
                        unitPrice = obj.optInt("unitPrice", 0).coerceIn(0, 10_000),
                        isbn = obj.optString("isbn", "").take(40),
                        bandrolCode = "",
                        copiesSold = obj.optInt("copiesSold", 0).coerceIn(0, 100_000_000),
                        totalRevenue = obj.optInt("totalRevenue", 0).coerceIn(0, 100_000_000),
                        venueBonus = 0,
                        coverHex = obj.optString("coverHex", "#A84A35").take(12),
                        contractYears = obj.optInt("contractYears", 3).coerceIn(1, 10),
                        edition = obj.optInt("edition", 1).coerceAtLeast(1),
                        revisionRequired = false,
                        revisionNote = "",
                        signingEventDone = false,
                        pendingRoyalty = 0,
                        translatedLanguages = obj.optString("translatedLanguages", "").take(300),
                        createdAtMs = now,
                        updatedAtMs = now
                    )
                )
                existingMsTitles.add(title.lowercase())
                manuscriptsRestored++
            }

            // 6. Saved Characters restore (deduplicated by fullName + slotName)
            var charactersRestored = 0
            val chArr = payload.optJSONArray("characters") ?: JSONArray()
            val existingCharKeys = dao.getSavedCharacters(userId)
                .map { "${it.slotName.trim().lowercase()}_${it.fullName.trim().lowercase()}" }
                .toMutableSet()
            for (i in 0 until minOf(chArr.length(), MAX_ITEMS_PER_SECTION)) {
                val obj = chArr.optJSONObject(i) ?: continue
                val slotName = obj.optString("slotName", "Karakter").trim().take(40)
                val fullName = obj.optString("fullName", "").trim().take(50)
                if (fullName.isBlank()) continue
                val key = "${slotName.lowercase()}_${fullName.lowercase()}"
                if (key in existingCharKeys) continue
                dao.upsertSavedCharacter(
                    SavedCharacterEntity(
                        id = "chr_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                        userId = userId,
                        slotName = slotName,
                        fullName = fullName,
                        penName = obj.optString("penName", fullName).take(50),
                        gender = obj.optString("gender", "WOMAN").take(30),
                        bodyFrame = obj.optString("bodyFrame", "FEMININE").take(30),
                        clothingPreference = obj.optString("clothingPreference", "EVERYTHING").take(30),
                        background = obj.optString("background", "ROMANCI").take(40),
                        aspiration = obj.optString("aspiration", "BESTSELLER").take(40),
                        careerId = obj.optString("careerId", "WRITER").take(40),
                        personalityTraits = obj.optString("personalityTraits", "").take(120),
                        appearanceJson = obj.optString("appearanceJson", "").take(2500),
                        isActive = false,
                        createdAtMs = now,
                        updatedAtMs = now
                    )
                )
                existingCharKeys.add(key)
                charactersRestored++
            }

            Result.success(
                BackupImportSummary(
                    restoredMoney = restoredMoney,
                    inventoryMerged = inventoryMerged,
                    furnitureRestored = furnitureRestored,
                    wallsRestored = wallsRestored,
                    manuscriptsRestored = manuscriptsRestored,
                    charactersRestored = charactersRestored
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Yedek dosyası okunamadı: ${e.localizedMessage ?: "Geçersiz biçim"}"))
        }
    }

    private fun mergeCommaList(first: String, second: String): String {
        val set = LinkedHashSet<String>()
        first.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { set.add(it) }
        second.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach { set.add(it) }
        return set.joinToString(",")
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
