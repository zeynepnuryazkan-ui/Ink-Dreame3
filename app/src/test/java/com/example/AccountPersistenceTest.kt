package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.auth.isExplicitSignOut
import com.example.auth.setExplicitSignOut
import com.example.data.local.InkDreamsDatabase
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.FurnitureKind
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.InventoryCategory
import com.example.data.model.InventoryItem
import com.example.data.model.Manuscript
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerProfile
import com.example.data.model.PresenceWorldMeta
import com.example.data.model.PublishingStage
import com.example.data.model.SavedCharacter
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.embedWorldMetaInAppearanceJson
import com.example.data.model.toAppearanceParams
import com.example.data.remote.CloudUserProfileDoc
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AccountPersistenceTest {

    private fun newInMemoryDb(): InkDreamsDatabase {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        return Room.inMemoryDatabaseBuilder(ctx, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @Test
    fun `google uids sharing 8-char prefix activate independently without colliding or overwriting`() = runBlocking {
        val db = newInMemoryDb()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val uid1 = "samepref_111_alpha"
            val uid2 = "samepref_222_beta"

            assertEquals(uid1, repo.activateCloudAccount(uid1, "Yazar Bir").getOrThrow())
            assertEquals(uid2, repo.activateCloudAccount(uid2, "Yazar İki").getOrThrow())

            val acc1 = repo.getAccountSummary(uid1)
            val acc2 = repo.getAccountSummary(uid2)
            assertNotNull(acc1)
            assertNotNull(acc2)
            assertEquals("Yazar Bir", acc1!!.displayName)
            assertEquals("Yazar İki", acc2!!.displayName)

            // Re-signing in with uid1 restores active session and preserves original account displayName
            assertEquals(uid1, repo.activateCloudAccount(uid1, "Farklı İsim Denemesi").getOrThrow())
            assertEquals(uid1, repo.getActiveUserIdOnce())
            assertEquals("Yazar Bir", repo.getAccountSummary(uid1)?.displayName)
            assertTrue(repo.isCloudAccountId(uid1))
        } finally {
            db.close()
        }
    }

    @Test
    fun `restoreFullAccountFromCloud reconstructs full progress when local database is empty`() = runBlocking {
        val db = newInMemoryDb()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val uid = "firebase_uid_restore_test_99"
            repo.activateCloudAccount(uid, "Bulut Yazarı").getOrThrow()
            assertFalse(repo.hasLocalProfile(uid))

            val baseAppearance = PlayerProfile(
                fullName = "Defne Aksoy",
                penName = "D. Aksoy",
                hairColor = "#8E3A2E",
                skinTone = "#F2CCB4",
                glassesOn = true
            ).toAppearanceParams().toJsonString()
            val cloudAppearance = embedWorldMetaInAppearanceJson(
                baseAppearanceJson = baseAppearance,
                meta = PresenceWorldMeta(
                    activeRegionId = "MODA",
                    homeRegionId = "FERRY_ADALAR",
                    homeTier = 3,
                    homeFloorStyle = HomeFloorStyle.MARBLE_MOSAIC.name,
                    homeWallStyle = HomeWallStyle.NAVY_SALON.name,
                    furnitureSummary = "Kuyruklu Piyano"
                )
            )
            val cloudProfile = CloudUserProfileDoc(
                id = uid,
                userId = uid,
                fullName = "Defne Aksoy",
                penName = "D. Aksoy",
                money = 48_500L,
                reputation = 320L,
                readers = 12_400L,
                background = "SAIR",
                spouseName = "Caner Demirtaş",
                homeTier = 3L,
                posX = 2.5,
                posZ = -3.0,
                facing = 1.2,
                appearanceJson = cloudAppearance,
                createdAt = Timestamp(Date(1_700_000_000_000L)),
                updatedAt = Timestamp(Date(1_700_100_000_000L))
            )
            val cloudChar = SavedCharacter(
                id = "chr_defne_primary",
                userId = uid,
                slotName = "Ana Karakter",
                fullName = "Defne Aksoy",
                penName = "D. Aksoy",
                gender = "WOMAN",
                bodyFrame = "FEMININE",
                clothingPreference = "EVERYTHING",
                background = "SAIR",
                aspiration = "BESTSELLER",
                careerId = "WRITER",
                personalityTraits = "CREATIVE,ROMANTIC",
                appearanceJson = cloudAppearance,
                isActive = true,
                createdAtMs = 1_700_000_000_000L,
                updatedAtMs = 1_700_100_000_000L
            )
            val cloudInv = listOf(
                InventoryItem(
                    id = "inv_ring_1",
                    userId = uid,
                    category = InventoryCategory.GIFT,
                    refKey = "solitaire_gold",
                    title = "Altın Tektaş Yüzük",
                    value = 12_000L,
                    quantity = 1
                )
            )
            val cloudFurn = listOf(
                PlacedFurniture(
                    id = "furn_piano_custom",
                    userId = uid,
                    kind = FurnitureKind.PIANO,
                    gridX = 3,
                    gridZ = 2,
                    rotationQuarter = 1
                )
            )
            val cloudWalls = listOf(
                HomeWallSegment(
                    id = "wall_custom_1",
                    userId = uid,
                    gridX = 1,
                    gridZ = 1,
                    orientation = WallOrientation.NORTH,
                    kind = WallKind.WINDOW
                )
            )
            val cloudMs = listOf(
                Manuscript(
                    id = "ms_bestseller_1",
                    userId = uid,
                    title = "Boğaz'da Sonbahar",
                    authorName = "D. Aksoy",
                    genre = "Roman",
                    wordCount = 18_500,
                    quality = 92,
                    stage = PublishingStage.PUBLISHED.name,
                    copiesSold = 4200,
                    totalRevenue = 96_000
                )
            )

            val restoreRes = repo.restoreFullAccountFromCloud(
                userId = uid,
                cloudProfile = cloudProfile,
                cloudCharacters = listOf(cloudChar),
                cloudInventory = cloudInv,
                cloudFurniture = cloudFurn,
                cloudWalls = cloudWalls,
                cloudManuscripts = cloudMs
            )
            assertTrue(restoreRes.isSuccess)
            assertTrue(restoreRes.getOrThrow() >= 6)
            assertTrue(repo.hasLocalProfile(uid))

            val restoredProfile = repo.observeProfile(uid).first()!!
            assertEquals("Defne Aksoy", restoredProfile.fullName)
            assertEquals("D. Aksoy", restoredProfile.penName)
            assertEquals(48_500L, restoredProfile.money)
            assertEquals(320, restoredProfile.reputation)
            assertEquals(12_400, restoredProfile.readers)
            assertEquals(3, restoredProfile.homeTier)
            assertEquals("FERRY_ADALAR", restoredProfile.homeRegionId)
            assertEquals(HomeFloorStyle.MARBLE_MOSAIC.name, restoredProfile.homeFloorStyle)
            assertEquals("Caner Demirtaş", restoredProfile.spouseName)
            assertEquals("#8E3A2E", restoredProfile.hairColor)

            // Custom furniture & walls restored without injecting starter house over non-empty cloud state
            val furniture = repo.getHomeFurnitureSnapshot(uid)
            assertEquals(listOf("furn_piano_custom"), furniture.map { it.id })
            val walls = repo.getHomeWallsSnapshot(uid)
            assertEquals(listOf("wall_custom_1"), walls.map { it.id })

            // Character slots, inventory & manuscripts restored
            val chars = repo.observeSavedCharacters(uid).first()
            assertEquals(1, chars.size)
            assertEquals("chr_defne_primary", chars.first().id)

            val inv = repo.getInventorySnapshot(uid)
            assertEquals("solitaire_gold", inv.first().refKey)

            val manuscripts = repo.getManuscriptsSnapshot(uid)
            assertEquals("Boğaz'da Sonbahar", manuscripts.first().title)
            assertEquals(4200, manuscripts.first().copiesSold)
        } finally {
            db.close()
        }
    }

    @Test
    fun `isCloudAccountId distinguishes Firebase UID from local and guest accounts`() = runBlocking {
        val db = newInMemoryDb()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val localUid = repo.registerInGame("yerel_yazar", "Yerel", "1234").getOrThrow()
            val guestUid = repo.quickStartGuest().getOrThrow()
            val cloudUid = repo.activateCloudAccount("Kz9xPqR123LmNoPqRs", "Bulut").getOrThrow()

            assertFalse(repo.isCloudAccountId(localUid))
            assertFalse(repo.isCloudAccountId(guestUid))
            assertTrue(repo.isCloudAccountId(cloudUid))
            // Uncached Firebase UID heuristic also recognizes non-local, non-guest IDs
            assertTrue(repo.isCloudAccountId("UncachedFirebaseUid987"))
        } finally {
            db.close()
        }
    }

    @Test
    fun `explicit sign-out flag persists across reads and clears on sign-in`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        setExplicitSignOut(ctx, false)
        assertFalse(isExplicitSignOut(ctx))

        setExplicitSignOut(ctx, true)
        assertTrue(isExplicitSignOut(ctx))

        setExplicitSignOut(ctx, false)
        assertFalse(isExplicitSignOut(ctx))
    }
}
