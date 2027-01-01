package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.InkDreamsDatabase
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.CourthouseSessionState
import com.example.data.model.DistrictVenue
import com.example.data.model.FurnitureKind
import com.example.data.model.GenderIdentity
import com.example.data.model.HOME_TIER_SPECS
import com.example.data.model.ISTANBUL_COURT_CASES
import com.example.data.model.JudicialRank
import com.example.data.model.Manuscript
import com.example.data.model.POOL_CENTER_X
import com.example.data.model.POOL_HALF_W
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerProfile
import com.example.data.model.PublishingStage
import com.example.data.model.SimCareer
import com.example.data.model.VISUAL_NOVEL_STORIES
import com.example.data.model.buildDynamicCourtCases
import com.example.data.model.furnitureFrontSpot
import com.example.data.model.furnitureHalfExtents
import com.example.data.model.homeGridToWorld
import com.example.data.model.resolveFurnitureCollision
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
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameSystemsTest {

    @Test
    fun `fridge collision prevents sim from entering inside fridge bounds`() {
        val fridge = PlacedFurniture(
            id = "f1",
            userId = "u1",
            kind = FurnitureKind.FRIDGE,
            gridX = 2,
            gridZ = 1,
            rotationQuarter = 0
        )
        val (fx, fz) = homeGridToWorld(2, 1)
        val (hx, hz) = furnitureHalfExtents(FurnitureKind.FRIDGE)

        // Sim walking straight from outside toward fridge center gets pushed outside
        val (rx, rz) = resolveFurnitureCollision(
            oldX = fx,
            oldZ = fz + 1.2f,
            targetX = fx,
            targetZ = fz,
            furniture = listOf(fridge)
        )
        val insideFridge = abs(rx - fx) < hx && abs(rz - fz) < hz
        assertFalse("Sim must not clip inside FRIDGE", insideFridge)

        // Sim somehow trapped inside fridge gets pushed cleanly outside on next tick
        val (ex, ez) = resolveFurnitureCollision(
            oldX = fx,
            oldZ = fz,
            targetX = fx,
            targetZ = fz,
            furniture = listOf(fridge)
        )
        val stillInside = abs(ex - fx) < hx && abs(ez - fz) < hz
        assertFalse("Trapped sim must escape FRIDGE collision box", stillInside)

        // Front spot stands clear in front of fridge
        val (sx, sz) = furnitureFrontSpot(fridge)
        val frontInside = abs(sx - fx) < hx && abs(sz - fz) < hz
        assertFalse("furnitureFrontSpot must stand outside FRIDGE bounds", frontInside)
    }

    @Test
    fun `villa and yali home tiers include pool safely clear of city roads`() {
        assertEquals(5, HOME_TIER_SPECS.size)
        assertTrue(HOME_TIER_SPECS[3].hasPool)
        assertTrue(HOME_TIER_SPECS[4].hasPool)
        // East road sits around X >= 9.6f, pool edge + deck must remain safely < 9.55f
        assertTrue("Pool east edge must clear road", POOL_CENTER_X + POOL_HALF_W < 9.55f)
    }

    @Test
    fun `requested careers and city venues exist`() {
        val careers = SimCareer.entries.toSet()
        assertTrue(careers.contains(SimCareer.WORKER))
        assertTrue(careers.contains(SimCareer.GAMER))
        assertTrue(careers.contains(SimCareer.JUDGE))

        val venues = DistrictVenue.entries.toSet()
        assertTrue(venues.contains(DistrictVenue.HOSPITAL))
        assertTrue(venues.contains(DistrictVenue.PHARMACY))
        assertTrue(venues.contains(DistrictVenue.CINEMA))
        assertTrue(venues.contains(DistrictVenue.WORKPLACE))
        assertTrue(venues.contains(DistrictVenue.COURTHOUSE))
    }

    @Test
    fun `court cases and visual novel graphs are structurally valid`() {
        assertTrue(ISTANBUL_COURT_CASES.size >= 5)
        ISTANBUL_COURT_CASES.forEach { courtCase ->
            assertTrue(courtCase.choices.any { it.isFairVerdict })
        }

        assertTrue(VISUAL_NOVEL_STORIES.size >= 3)
        VISUAL_NOVEL_STORIES.forEach { story ->
            assertNotNull("Start node missing for ${story.id}", story.nodes[story.startNodeId])
            assertTrue("No ending node in ${story.id}", story.nodes.values.any { it.isEnding })
            story.nodes.values.forEach { node ->
                node.choices.forEach { choice ->
                    assertNotNull(
                        "Dangling nextNodeId ${choice.nextNodeId} in ${story.id}",
                        story.nodes[choice.nextNodeId]
                    )
                }
            }
        }
    }

    @Test
    fun `room registration persists preferred gender and spouse prenup profile fields`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val reg = repo.registerInGame(
                username = "hakim_test",
                displayName = "Zeynep Hakim",
                password = "secret123",
                preferredGender = GenderIdentity.NON_BINARY.name
            )
            assertTrue(reg.isSuccess)
            val uid = reg.getOrThrow()

            val acc = repo.getAccountSummary(uid)
            assertNotNull(acc)
            assertEquals(GenderIdentity.NON_BINARY.name, acc?.preferredGender)

            val profile = PlayerProfile(
                id = uid,
                userId = uid,
                fullName = "Zeynep Hakim",
                penName = "Zeynep",
                gender = acc!!.preferredGender,
                careerId = SimCareer.JUDGE.name,
                money = 12000L,
                spouseName = "Defne Karahan",
                spouseMoney = 24000L,
                prenupSigned = true,
                homeTier = 4
            )
            repo.createProfile(profile)
            val saved = repo.observeProfile(uid).first()
            assertNotNull(saved)
            assertEquals(GenderIdentity.NON_BINARY.name, saved?.gender)
            assertEquals(24000L, saved?.spouseMoney)
            assertTrue(saved?.prenupSigned == true)
            assertEquals(4, saved?.homeTier)
        } finally {
            db.close()
        }
    }

    @Test
    fun `realistic courthouse cases generate dynamic lawsuits and compute preparation and rank`() {
        ISTANBUL_COURT_CASES.forEach { c ->
            assertTrue("Evidence missing for ${c.id}", c.evidenceItems.isNotEmpty())
            assertTrue("Witnesses missing for ${c.id}", c.witnesses.isNotEmpty())
            assertTrue("Witness questions missing for ${c.id}", c.witnesses.all { it.questions.isNotEmpty() })
            assertTrue(c.courtDivision.isNotBlank())
            assertTrue(c.lawReference.isNotBlank())
        }

        val profile = PlayerProfile(
            id = "u_law",
            userId = "u_law",
            fullName = "Ahmet Yazar",
            penName = "Ahmet",
            spouseName = "Defne",
            prenupSigned = false,
            money = 5000L
        )
        val publishedBook = Manuscript(
            id = "ms_1",
            userId = "u_law",
            title = "Moda Rüzgarı",
            stage = PublishingStage.PUBLISHED.name,
            copiesSold = 420
        )
        val docket = buildDynamicCourtCases(
            profile = profile,
            manuscripts = listOf(publishedBook),
            ownedRealEstate = listOf("VILLA"),
            ownedBusinesses = listOf("HOTELIER"),
            simDay = 3
        )
        val personalCases = docket.filter { it.isPersonalPlayerCase }
        assertEquals(4, personalCases.size)

        val firstCase = docket.first()
        val evIds = firstCase.evidenceItems.map { it.id }.toSet()
        val qIds = firstCase.witnesses.flatMap { it.questions }.map { it.id }.toSet()
        val session = CourthouseSessionState(
            docketCases = docket,
            currentCase = firstCase,
            inspectedEvidenceIds = evIds,
            askedQuestionIds = qIds,
            lawyerHired = true
        )
        assertTrue(session.preparationScore >= 45)
        assertTrue(session.discoveredContradictions >= 1)

        assertEquals(JudicialRank.STAJYER, JudicialRank.forPoints(0))
        assertEquals(JudicialRank.SULH, JudicialRank.forPoints(40))
        assertEquals(JudicialRank.ASLIYE, JudicialRank.forPoints(100))
        assertEquals(JudicialRank.AGIR_CEZA, JudicialRank.forPoints(190))
        assertEquals(JudicialRank.YARGITAY, JudicialRank.forPoints(310))
    }

    @Test
    fun `protected author accounts require password, upgrade legacy hashes, isolate cloud accounts, and preserve profiles`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val reg = repo.registerInGame(
                username = "elif_yazar",
                displayName = "Elif",
                password = "strongPassword1!"
            )
            assertTrue(reg.isSuccess)
            val uid = reg.getOrThrow()
            val stored = repo.getAccountSummary(uid)!!
            assertTrue(stored.passwordHash.startsWith("pbkdf2_"))
            assertTrue(stored.passwordHash != "strongPassword1!")

            // Passwordless switch and wrong password must both fail
            assertTrue(repo.loginQuickSavedAccount(uid).isFailure)
            assertTrue(repo.loginQuickSavedAccount(uid, "wrongPass").isFailure)
            assertTrue(repo.loginQuickSavedAccount(uid, "strongPassword1!").isSuccess)

            // Legacy SHA-256 account logs in and upgrades transparently to PBKDF2
            val legacySalt = "0011223344556677"
            val legacyPass = "eskiSifre99"
            val legacyHash = java.security.MessageDigest.getInstance("SHA-256")
                .digest("$legacySalt:$legacyPass".toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            db.dao().upsertAccount(
                com.example.data.local.LocalAccountEntity(
                    userId = "usr_legacy",
                    username = "eski_yazar",
                    displayName = "Eski Yazar",
                    passwordHash = legacyHash,
                    salt = legacySalt,
                    isQuickGuest = false,
                    createdAtMs = 1L
                )
            )
            assertTrue(repo.loginInGame("eski_yazar", legacyPass).isSuccess)
            val upgraded = repo.getAccountSummary("usr_legacy")!!
            assertTrue(upgraded.passwordHash.startsWith("pbkdf2_"))

            // Cloud account cannot be opened through password or passwordless switch
            val cloudUid = repo.activateCloudAccount("fb_uid_123", "Bulut Yazar").getOrThrow()
            assertTrue(repo.loginQuickSavedAccount(cloudUid).isFailure)
            assertTrue(repo.loginInGame("cloud_fb_uid_1", "anything").isFailure)

            // Existing saved profile is never overwritten by a duplicate createProfile call
            repo.createProfile(
                PlayerProfile(
                    id = uid,
                    userId = uid,
                    fullName = "Elif Yılmaz",
                    penName = "Elif Y.",
                    money = 9500L
                )
            )
            repo.createProfile(
                PlayerProfile(
                    id = uid,
                    userId = uid,
                    fullName = "Reset Attempt",
                    penName = "Reset",
                    money = 500L
                )
            )
            val preserved = db.dao().getProfile(uid)!!
            assertEquals("Elif Yılmaz", preserved.fullName)
            assertEquals("Elif Y.", preserved.penName)
            assertEquals(9500L, preserved.money)
        } finally {
            db.close()
        }
    }
}
