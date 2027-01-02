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
                preferredGender = GenderIdentity.WOMAN.name
            )
            assertTrue(reg.isSuccess)
            val uid = reg.getOrThrow()

            val acc = repo.getAccountSummary(uid)
            assertNotNull(acc)
            assertEquals(GenderIdentity.WOMAN.name, acc?.preferredGender)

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
            assertEquals(GenderIdentity.WOMAN.name, saved?.gender)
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

    @Test
    fun `expanded karakoy district allows walking through kamondo steps and blocks solid buildings`() {
        val spots = com.example.data.model.ferrySpotsForRoute(com.example.data.model.FerryRoute.KARAKOY)
        assertTrue(spots.size >= 8)

        // Player can walk straight through Kamondo Steps along central avenue (-14.0, z: 68 -> 73)
        val (stepX, stepZ) = com.example.data.model.clampAndResolveFerryWalk(
            route = com.example.data.model.FerryRoute.KARAKOY,
            oldX = -14.0f, oldZ = 68.5f,
            targetX = -14.0f, targetZ = 71.2f
        )
        assertEquals(-14.0f, stepX, 0.05f)
        assertEquals(71.2f, stepZ, 0.05f)

        // Player cannot walk straight inside Karaköy Art Café (-20.2, 66.0, w=4.4, d=4.0)
        val (blockedX, blockedZ) = com.example.data.model.clampAndResolveFerryWalk(
            route = com.example.data.model.FerryRoute.KARAKOY,
            oldX = -20.2f, oldZ = 62.6f,
            targetX = -20.2f, targetZ = 66.0f
        )
        assertTrue("Expected player stopped before café front wall, got z=$blockedZ", blockedZ <= 63.8f)

        // Nearest spot at Kamondo door finds Kamondo Steps
        val near = com.example.data.model.findNearestFerrySpot(
            com.example.data.model.FerryRoute.KARAKOY, -14.0f, 69.2f
        )
        assertEquals("karakoy_kamondo", near?.id)

        // Ambient Karaköy residents stay within walkable bounds and move over time
        val bounds = com.example.data.model.ferryDistrictBounds(com.example.data.model.FerryRoute.KARAKOY)
        val r0 = com.example.data.model.ferryDistrictResidentsAt(com.example.data.model.FerryRoute.KARAKOY, 0f)
        val r5 = com.example.data.model.ferryDistrictResidentsAt(com.example.data.model.FerryRoute.KARAKOY, 5f)
        assertTrue(r0.size >= 3)
        r0.forEach {
            assertTrue(it.x in bounds.minX..bounds.maxX)
            assertTrue(it.z in bounds.minZ..bounds.maxZ)
        }
        assertTrue(r0.first().x != r5.first().x || r0.first().z != r5.first().z)
    }

    @Test
    fun `all four foreign countries support walkable central passage, solid walls, door prompts, and strolling locals`() {
        for (route in com.example.data.model.InternationalTrainRoute.entries) {
            val spots = com.example.data.model.foreignSpotsForRoute(route)
            assertEquals("Expected 8 spots for ${route.name}", 8, spots.size)

            val passage = spots.first { it.isWalkable }
            val (passX, passZ) = com.example.data.model.clampAndResolveForeignWalk(
                route = route,
                oldX = passage.x, oldZ = -71.2f,
                targetX = passage.x, targetZ = passage.z
            )
            assertEquals(passage.x, passX, 0.05f)
            assertEquals(passage.z, passZ, 0.05f)

            // Cannot clip into literary café (-9.5, -74.5, d=4.2)
            val (_, cafeBlockedZ) = com.example.data.model.clampAndResolveForeignWalk(
                route = route,
                oldX = -9.5f, oldZ = -71.0f,
                targetX = -9.5f, targetZ = -74.5f
            )
            assertTrue("Player must stop outside café wall in ${route.name}, got z=$cafeBlockedZ", cafeBlockedZ >= -72.2f)

            // Cannot clip into bookstore (-14.8, -82.4, d=3.8)
            val (_, bookBlockedZ) = com.example.data.model.clampAndResolveForeignWalk(
                route = route,
                oldX = -14.8f, oldZ = -79.2f,
                targetX = -14.8f, targetZ = -82.4f
            )
            assertTrue("Player must stop outside bookstore wall in ${route.name}, got z=$bookBlockedZ", bookBlockedZ >= -80.3f)

            // Door proximity detects bookstore accurately
            val nearBook = com.example.data.model.findNearestForeignSpot(route, -14.8f, -79.2f)
            assertEquals(com.example.data.model.FerrySpotCategory.BOOKSTORE, nearBook?.category)

            // Strolling locals stay inside bounds and clear of every solid building at multiple times
            val bounds = com.example.data.model.foreignDistrictBounds(route)
            val solid = spots.filter { !it.isWalkable }
            val r0 = com.example.data.model.foreignDistrictResidentsAt(route, 0f)
            val r6 = com.example.data.model.foreignDistrictResidentsAt(route, 6f)
            assertTrue(r0.size >= 4)
            for (t in listOf(0f, 3f, 6f, 12f, 20f)) {
                com.example.data.model.foreignDistrictResidentsAt(route, t).forEach { res ->
                    assertTrue(res.x in bounds.minX..bounds.maxX)
                    assertTrue(res.z in bounds.minZ..bounds.maxZ)
                    solid.forEach { s ->
                        val inside = res.x in (s.x - s.width * 0.5f)..(s.x + s.width * 0.5f) &&
                            res.z in (s.z - s.depth * 0.5f)..(s.z + s.depth * 0.5f)
                        assertFalse("Resident ${res.name} clipped into ${s.id} at t=$t", inside)
                    }
                }
            }
            assertTrue(r0.first().x != r6.first().x || r0.first().z != r6.first().z)
        }
    }

    @Test
    fun `karakoy and all docked districts walk freely inland past home wall clamp boundary`() {
        // Home-lot wall collision clamps to [-58f, 58f], which would pin players at the pier edge if run while docked.
        val (_, clampedKarakoyZ) = com.example.data.model.resolveWallCollision(
            oldX = -14.0f, oldZ = 60.2f, targetX = -14.0f, targetZ = 62.0f, walls = emptyList()
        )
        assertEquals(58.0f, clampedKarakoyZ, 0.01f)

        // All 4 mainland ferry districts spawn at z = 60.2f and must advance smoothly inland via clampAndResolveFerryWalk.
        val ferrySpawns = listOf(
            com.example.data.model.FerryRoute.KARAKOY to (-14.0f to 60.2f),
            com.example.data.model.FerryRoute.BESIKTAS to (18.0f to 60.2f),
            com.example.data.model.FerryRoute.USKUDAR to (4.0f to 60.2f),
            com.example.data.model.FerryRoute.EMINONU to (-32.0f to 60.2f)
        )
        for ((route, spawn) in ferrySpawns) {
            val (_, nextZ) = com.example.data.model.clampAndResolveFerryWalk(
                route = route,
                oldX = spawn.first,
                oldZ = spawn.second,
                targetX = spawn.first,
                targetZ = spawn.second + 2.0f
            )
            assertTrue(
                "Expected ${route.name} to advance inland past z=60.2f, got z=$nextZ",
                nextZ > spawn.second + 1.5f
            )
        }

        // Karaköy player can walk from pier spawn straight through Kamondo Steps to Galata terrace entrance.
        val (_, kamondoZ) = com.example.data.model.clampAndResolveFerryWalk(
            route = com.example.data.model.FerryRoute.KARAKOY,
            oldX = -14.0f,
            oldZ = 60.2f,
            targetX = -14.0f,
            targetZ = 71.2f
        )
        assertEquals(71.2f, kamondoZ, 0.05f)
    }

    @Test
    fun `all ferry districts have reachable bakkal shops with products and npc shopping timeline`() {
        // Moda neighborhood bakkal sits clear of the home footprint and north of the sea
        val modaBakkal = com.example.data.model.DistrictVenue.BAKKAL
        assertTrue(modaBakkal.z + modaBakkal.depth * 0.5f < 21.5f)
        assertEquals(6, com.example.data.model.modaBakkalProducts().size)

        // All 5 ferry routes include a reachable GROCERY bakkal inside bounds with a unique specialty item
        val specialtyIds = mutableSetOf<String>()
        for (route in com.example.data.model.FerryRoute.entries) {
            val spots = com.example.data.model.ferrySpotsForRoute(route)
            val bounds = com.example.data.model.ferryDistrictBounds(route)
            val bakkal = spots.firstOrNull { it.category == com.example.data.model.FerrySpotCategory.GROCERY }
            assertTrue("Expected a bakkal shop in ${route.name}", bakkal != null)
            bakkal!!
            assertTrue(
                "Bakkal ${bakkal.id} outside ${route.name} bounds",
                bakkal.x in bounds.minX..bounds.maxX && bakkal.z in bounds.minZ..bounds.maxZ
            )
            assertTrue(
                "Bakkal door (${bakkal.doorX}, ${bakkal.doorZ}) outside ${route.name} bounds",
                bakkal.doorX in bounds.minX..bounds.maxX && bakkal.doorZ in bounds.minZ..bounds.maxZ
            )
            val solid = spots.filter { !it.isWalkable }
            solid.forEach { s ->
                val doorInside = bakkal.doorX in (s.x - s.width * 0.5f)..(s.x + s.width * 0.5f) &&
                    bakkal.doorZ in (s.z - s.depth * 0.5f)..(s.z + s.depth * 0.5f)
                assertFalse("Bakkal door ${bakkal.id} clips into ${s.id}", doorInside)
            }
            val products = com.example.data.model.groceryProductsForFerrySpot(bakkal)
            assertEquals(6, products.size)
            assertTrue("Expected unique regional specialty for ${route.name}", specialtyIds.add(products.first().id))
        }

        // evaluateResidentTimeline transitions through BROWSING -> SHOPPING (with bag) -> CARRYING_BAG
        val waypoints = listOf(0f to 0f, 10f to 0f)
        val stop = com.example.data.model.ResidentShopStop(
            waypointIndex = 0,
            shopId = "test_bakkal",
            shopTitle = "Test Bakkal",
            faceX = 0f,
            faceZ = 4f,
            pauseSec = 4.0f,
            boughtText = "taze ekmek aldı",
            tipText = "Sabah erken gel!",
            bagColorHex = "#2E8B57"
        )
        val browsing = com.example.data.model.evaluateResidentTimeline(
            id = "t1", name = "Test", waypoints = waypoints, shopStops = listOf(stop),
            speed = 2f, phaseOffset = 0f, timeSec = 0.5f,
            skinTone = "#E0B695", hairStyle = "SHORT", hairColor = "#2B1E16",
            outfitStyle = "JACKET", outfitColor = "#2E8B57"
        )
        assertEquals(com.example.data.model.NpcShopState.BROWSING, browsing.shopState)
        assertFalse(browsing.carryingBag)

        val shopping = com.example.data.model.evaluateResidentTimeline(
            id = "t1", name = "Test", waypoints = waypoints, shopStops = listOf(stop),
            speed = 2f, phaseOffset = 0f, timeSec = 2.5f,
            skinTone = "#E0B695", hairStyle = "SHORT", hairColor = "#2B1E16",
            outfitStyle = "JACKET", outfitColor = "#2E8B57"
        )
        assertEquals(com.example.data.model.NpcShopState.SHOPPING, shopping.shopState)
        assertTrue(shopping.carryingBag)
        assertEquals("test_bakkal", shopping.currentShopId)

        val carrying = com.example.data.model.evaluateResidentTimeline(
            id = "t1", name = "Test", waypoints = waypoints, shopStops = listOf(stop),
            speed = 2f, phaseOffset = 0f, timeSec = 5.5f,
            skinTone = "#E0B695", hairStyle = "SHORT", hairColor = "#2B1E16",
            outfitStyle = "JACKET", outfitColor = "#2E8B57"
        )
        assertEquals(com.example.data.model.NpcShopState.CARRYING_BAG, carrying.shopState)
        assertTrue(carrying.carryingBag)
        assertTrue(carrying.isMoving)
    }

    @Test
    fun `all ten bakkal and foreign shopkeepers stand clear of walls inside bounds with loyalty discounts`() {
        val all = com.example.data.model.ALL_SHOPKEEPERS
        assertEquals(10, all.size)
        assertEquals(10, all.map { it.id }.toSet().size)
        assertEquals(10, all.map { it.shopId }.toSet().size)

        // Moda's Rıza Amca stands north of the sea and south of Moda Bakkalı wall
        val moda = com.example.data.model.modaShopkeeper()
        val modaVenue = com.example.data.model.DistrictVenue.BAKKAL
        assertTrue(moda.z > modaVenue.z + modaVenue.depth * 0.5f)
        assertTrue(moda.z < 21.5f)

        // Each ferry district's shopkeeper is inside bounds and clear of every solid building
        for (route in com.example.data.model.FerryRoute.entries) {
            val keepers = com.example.data.model.shopkeepersForFerryRoute(route)
            assertEquals("Expected 1 shopkeeper in ${route.name}", 1, keepers.size)
            val keeper = keepers.first()
            val bounds = com.example.data.model.ferryDistrictBounds(route)
            assertTrue(
                "${keeper.name} outside ${route.name} bounds",
                keeper.x in bounds.minX..bounds.maxX && keeper.z in bounds.minZ..bounds.maxZ
            )
            val solid = com.example.data.model.ferrySpotsForRoute(route).filter { !it.isWalkable }
            solid.forEach { s ->
                val inside = keeper.x in (s.x - s.width * 0.5f)..(s.x + s.width * 0.5f) &&
                    keeper.z in (s.z - s.depth * 0.5f)..(s.z + s.depth * 0.5f)
                assertFalse("${keeper.name} clips into ${s.id}", inside)
            }
            assertEquals(keeper.id, com.example.data.model.shopkeeperForShopId(keeper.shopId)?.id)
        }

        // Each foreign country's shopkeeper stands clear of solid walls with 6 regional products
        val foreignSpecialtyIds = mutableSetOf<String>()
        for (route in com.example.data.model.InternationalTrainRoute.entries) {
            val keepers = com.example.data.model.shopkeepersForForeignRoute(route)
            assertEquals("Expected 1 shopkeeper in ${route.name}", 1, keepers.size)
            val keeper = keepers.first()
            val bounds = com.example.data.model.foreignDistrictBounds(route)
            assertTrue(
                "${keeper.name} outside ${route.name} bounds",
                keeper.x in bounds.minX..bounds.maxX && keeper.z in bounds.minZ..bounds.maxZ
            )
            val solid = com.example.data.model.foreignSpotsForRoute(route).filter { !it.isWalkable }
            solid.forEach { s ->
                val inside = keeper.x in (s.x - s.width * 0.5f)..(s.x + s.width * 0.5f) &&
                    keeper.z in (s.z - s.depth * 0.5f)..(s.z + s.depth * 0.5f)
                assertFalse("${keeper.name} clips into ${s.id}", inside)
            }
            val products = com.example.data.model.productsForForeignShopkeeper(keeper)
            assertEquals(6, products.size)
            assertTrue("Unique specialty expected for ${route.name}", foreignSpecialtyIds.add(products.first().id))
        }

        // Loyalty tier progression and discounts
        assertEquals(com.example.data.model.LoyaltyTier.NEW, com.example.data.model.shopkeeperLoyaltyTier(0))
        assertEquals(com.example.data.model.LoyaltyTier.FAMILIAR, com.example.data.model.shopkeeperLoyaltyTier(2))
        assertEquals(com.example.data.model.LoyaltyTier.REGULAR, com.example.data.model.shopkeeperLoyaltyTier(4))
        assertEquals(com.example.data.model.LoyaltyTier.FAMILY, com.example.data.model.shopkeeperLoyaltyTier(7))

        assertEquals(100L, com.example.data.model.discountedShopPrice(100L, 0))
        assertEquals(90L, com.example.data.model.discountedShopPrice(100L, 10))
        assertEquals(85L, com.example.data.model.discountedShopPrice(100L, 15))
        assertEquals(80L, com.example.data.model.discountedShopPrice(100L, 20))
    }

    @Test
    fun `work gigs, shift streaks, home bills, and tenant leases behave consistently`() {
        // Shift streak bonuses scale smoothly
        assertEquals(0, com.example.data.model.workStreakBonusPct(1))
        assertEquals(10, com.example.data.model.workStreakBonusPct(2))
        assertEquals(20, com.example.data.model.workStreakBonusPct(4))
        assertEquals(30, com.example.data.model.workStreakBonusPct(6))

        // Work shift events and gigs reference valid employers
        assertTrue(com.example.data.model.WORK_SHIFT_EVENTS.size >= 4)
        val keeperIds = com.example.data.model.ALL_SHOPKEEPERS.map { it.id }.toSet()
        com.example.data.model.NEIGHBORHOOD_GIGS.forEach { gig ->
            assertTrue(gig.pay > 0L)
            val req = gig.requiredShopkeeperId
            if (req != null) {
                assertTrue("Gig ${gig.id} references unknown shopkeeper $req", req in keeperIds)
            }
        }

        // Home bills scale up with season tax multiplier and home tier
        val springBills = com.example.data.model.buildCycleHomeBills(1, 1, com.example.data.model.GameSeason.SPRING)
        val winterTier3Bills = com.example.data.model.buildCycleHomeBills(2, 3, com.example.data.model.GameSeason.WINTER)
        assertEquals(3, springBills.size)
        assertTrue(winterTier3Bills.sumOf { it.amount } > springBills.sumOf { it.amount })

        // Tenant leases calculate rent, apply raises/maintenance, and detect overdue risk
        val estate = com.example.data.model.RealEstateType.VILLA
        val baseLease = com.example.data.model.createDefaultTenantLease(estate, com.example.data.model.TenantProfile.CIVIL_SERVANT)
        val baseRent = com.example.data.model.computeTenantDailyRent(estate, baseLease, com.example.data.model.GameSeason.SPRING)
        val raisedLease = com.example.data.model.applyRentRaiseToLease(baseLease)
        assertTrue(raisedLease.rentRaisedPct == 10)
        assertTrue(raisedLease.satisfaction < baseLease.satisfaction)
        val raisedRent = com.example.data.model.computeTenantDailyRent(estate, raisedLease, com.example.data.model.GameSeason.SPRING)
        assertTrue("Expected rent raise to increase daily rent", raisedRent > baseRent)

        var worn = raisedLease
        repeat(14) { worn = com.example.data.model.advanceTenantLeaseCycle(worn) }
        assertTrue(worn.maintenanceNeeded)
        assertTrue(worn.overdueRent > 0L)

        val fixed = com.example.data.model.applyMaintenanceToLease(worn)
        assertFalse(fixed.maintenanceNeeded)
        assertEquals(0L, fixed.overdueRent)
        assertTrue(fixed.satisfaction > worn.satisfaction)
    }

    @Test
    fun `walkable building interiors and shopping cart pricing validate cleanly`() {
        val modaBakkal = com.example.data.model.buildInteriorForModaVenue(
            com.example.data.model.DistrictVenue.BAKKAL,
            returnX = 9.8f, returnZ = 20.3f, returnFacing = 0f
        )
        assertEquals(com.example.data.model.InteriorKind.BAKKAL, modaBakkal.kind)
        assertEquals("keeper_moda", modaBakkal.shopkeeper?.id)
        assertTrue(modaBakkal.stations.any { it.kind == com.example.data.model.InteriorStationKind.EXIT_DOOR })
        assertTrue(modaBakkal.stations.any { it.kind == com.example.data.model.InteriorStationKind.COUNTER })

        // Spawn position must be clear of colliders and inside interior walk bounds
        val (sx, sz) = com.example.data.model.clampAndResolveInteriorWalk(
            modaBakkal,
            com.example.data.model.INTERIOR_SPAWN_X,
            com.example.data.model.INTERIOR_SPAWN_Z,
            com.example.data.model.INTERIOR_SPAWN_X,
            com.example.data.model.INTERIOR_SPAWN_Z
        )
        assertEquals(com.example.data.model.INTERIOR_SPAWN_X, sx, 0.01f)
        assertEquals(com.example.data.model.INTERIOR_SPAWN_Z, sz, 0.01f)

        // Walking far outside room clamps smoothly inside wall bounds
        val (clampedX, clampedZ) = com.example.data.model.clampAndResolveInteriorWalk(modaBakkal, 0f, 0f, 25f, -25f)
        assertTrue(clampedX <= com.example.data.model.INTERIOR_MAX_X)
        assertTrue(clampedZ >= com.example.data.model.INTERIOR_MIN_Z)

        // Ferry & Foreign shops build matching interiors cleanly
        val karakoyBakkal = com.example.data.model.ferrySpotsForRoute(com.example.data.model.FerryRoute.KARAKOY)
            .first { it.category == com.example.data.model.FerrySpotCategory.GROCERY }
        val ferryInterior = com.example.data.model.buildInteriorForFerrySpot(karakoyBakkal, karakoyBakkal.doorX, karakoyBakkal.doorZ, 0f)
        assertEquals(com.example.data.model.InteriorKind.BAKKAL, ferryInterior.kind)
        assertEquals("keeper_karakoy", ferryInterior.shopkeeper?.id)

        val parisBakery = com.example.data.model.foreignSpotsForRoute(com.example.data.model.InternationalTrainRoute.PARIS_MILAN)
            .first { it.category == com.example.data.model.FerrySpotCategory.BAKERY }
        val foreignInterior = com.example.data.model.buildInteriorForForeignSpot(parisBakery, parisBakery.doorX, parisBakery.doorZ, 0f)
        assertEquals(com.example.data.model.InteriorKind.CAFE_BAKERY, foreignInterior.kind)
        assertEquals("keeper_paris", foreignInterior.shopkeeper?.id)

        // Realistic shopping cart pricing: loyalty + evening freshness discounts + daily stock bounds
        val products = com.example.data.model.modaBakkalProducts()
        val bread = products.first { it.icon == com.example.data.model.ShopProductIcon.BREAD }
        val tea = products.first { it.icon == com.example.data.model.ShopProductIcon.TEA }
        assertTrue(com.example.data.model.dailyStockLimitForProduct(bread, "moda_bakkal") in 2..8)

        assertFalse(com.example.data.model.isEveningFreshnessDiscount(12 * 60))
        assertTrue(com.example.data.model.isEveningFreshnessDiscount(20 * 60))

        val daySummary = com.example.data.model.computeCartPricing(
            cart = listOf(com.example.data.model.CartLineItem(bread, 2), com.example.data.model.CartLineItem(tea, 1)),
            loyaltyDiscountPct = 10,
            minuteOfDay = 12 * 60
        )
        assertEquals(3, daySummary.itemCount)
        assertFalse(daySummary.eveningDiscountActive)
        assertTrue(daySummary.loyaltyDiscountAmount > 0L)

        val nightSummary = com.example.data.model.computeCartPricing(
            cart = listOf(com.example.data.model.CartLineItem(bread, 2), com.example.data.model.CartLineItem(tea, 1)),
            loyaltyDiscountPct = 10,
            minuteOfDay = 20 * 60
        )
        assertTrue(nightSummary.eveningDiscountActive)
        assertTrue(nightSummary.eveningDiscountAmount > 0L)
        assertTrue(nightSummary.totalToPay < daySummary.totalToPay)
    }

    @Test
    fun `needs decay balance slows depletion, pauses while resting, and honors protection shields`() {
        val normalInterval = com.example.data.model.computeNeedsTickIntervalMs(1.0f)
        val ultraInterval = com.example.data.model.computeNeedsTickIntervalMs(5.0f)
        assertEquals(72_000L, normalInterval)
        assertTrue("Ultra speed interval must remain >= 45s", ultraInterval >= 45_000L)

        // Sleeping pauses all need drain
        val sleepDecay = com.example.data.model.computeNeedsDecay(
            com.example.data.model.NeedsDecayContext(
                tickNumber = 6,
                traits = emptySet(),
                isSleeping = true,
                isBathing = false,
                isSeated = false,
                hasActiveHomeActivity = true,
                isInsideHouse = true,
                isInsideBuildingInterior = false,
                isWorking = false,
                satietyShieldTicks = 0,
                energyShieldTicks = 0
            )
        )
        assertEquals(0, sleepDecay.hungerDelta)
        assertEquals(0, sleepDecay.energyDelta)
        assertEquals(0, sleepDecay.hygieneDelta)

        // Satiety & Energy shields protect bars and mark shields for consumption
        val shieldedDecay = com.example.data.model.computeNeedsDecay(
            com.example.data.model.NeedsDecayContext(
                tickNumber = 1,
                traits = emptySet(),
                isSleeping = false,
                isBathing = false,
                isSeated = false,
                hasActiveHomeActivity = false,
                isInsideHouse = false,
                isInsideBuildingInterior = false,
                isWorking = false,
                satietyShieldTicks = 3,
                energyShieldTicks = 2
            )
        )
        assertEquals(0, shieldedDecay.hungerDelta)
        assertEquals(0, shieldedDecay.energyDelta)
        assertTrue(shieldedDecay.consumeSatietyShield)
        assertTrue(shieldedDecay.consumeEnergyShield)

        // Seated/working pauses energy drain even without shields
        val seatedDecay = com.example.data.model.computeNeedsDecay(
            com.example.data.model.NeedsDecayContext(
                tickNumber = 1,
                traits = emptySet(),
                isSleeping = false,
                isBathing = false,
                isSeated = true,
                hasActiveHomeActivity = false,
                isInsideHouse = false,
                isInsideBuildingInterior = true,
                isWorking = false,
                satietyShieldTicks = 0,
                energyShieldTicks = 0
            )
        )
        assertEquals(0, seatedDecay.energyDelta)
        assertEquals(0, seatedDecay.hungerDelta) // odd tick indoors halves hunger drain
    }

    @Test
    fun `online home regions cover moda, ferry districts, and international cities with valid transport routes`() {
        assertEquals(10, com.example.data.model.ALL_HOME_REGIONS.size)
        val moda = com.example.data.model.resolveHomeRegion("MODA")
        assertEquals(com.example.data.model.RegionTransportKind.HOME_MODA, moda.transportKind)

        val karakoy = com.example.data.model.resolveHomeRegion("FERRY_KARAKOY")
        assertEquals(com.example.data.model.RegionTransportKind.FERRY, karakoy.transportKind)
        assertEquals(com.example.data.model.FerryRoute.KARAKOY, karakoy.ferryRoute)

        val vienna = com.example.data.model.resolveHomeRegion("TRAIN_VIENNA")
        assertEquals(com.example.data.model.RegionTransportKind.EXPRESS_TRAIN, vienna.transportKind)
        assertEquals(com.example.data.model.InternationalTrainRoute.VIENNA_BUDAPEST, vienna.trainRoute)

        val fallback = com.example.data.model.resolveHomeRegion("UNKNOWN_ID")
        assertEquals("MODA", fallback.id)
    }

    @Test
    fun `presence worldMeta roundtrips cleanly inside appearanceJson within 2500 char limit`() {
        val baseAppearance = """{"eyebrows":"ARCHED","blush":"SOFT"}"""
        val meta = com.example.data.model.PresenceWorldMeta(
            activeRegionId = "TRAIN_PARIS",
            homeRegionId = "FERRY_ADALAR",
            homeTier = 3,
            homeFloorStyle = "WALNUT_HERRINGBONE",
            homeWallStyle = "BOSPHORUS_BLUE",
            furnitureSummary = "Koltuk, Piyano, Masa"
        )
        val encoded = com.example.data.model.embedWorldMetaInAppearanceJson(baseAppearance, meta)
        assertTrue(encoded.length <= 2500)
        assertTrue(encoded.contains("ARCHED"))

        val parsed = com.example.data.model.parseWorldMetaFromAppearanceJson(encoded)
        assertNotNull(parsed)
        assertEquals("TRAIN_PARIS", parsed?.activeRegionId)
        assertEquals("FERRY_ADALAR", parsed?.homeRegionId)
        assertEquals(3, parsed?.homeTier)
        assertEquals("WALNUT_HERRINGBONE", parsed?.homeFloorStyle)
        assertEquals("BOSPHORUS_BLUE", parsed?.homeWallStyle)
        assertEquals("Koltuk, Piyano, Masa", parsed?.furnitureSummary)
    }

    @Test
    fun `isPresenceVisibleInZone matches only players in the same district or country`() {
        val viennaPresence = com.example.data.model.PlayerPresence(
            userId = "u_vienna",
            penName = "Lina",
            appearanceJson = com.example.data.model.embedWorldMetaInAppearanceJson(
                "",
                com.example.data.model.PresenceWorldMeta(
                    activeRegionId = "TRAIN_VIENNA",
                    homeRegionId = "TRAIN_VIENNA"
                )
            )
        )
        assertFalse(com.example.data.model.isPresenceVisibleInZone(viennaPresence, null, null))
        assertFalse(
            com.example.data.model.isPresenceVisibleInZone(
                viennaPresence,
                com.example.data.model.FerryRoute.KARAKOY,
                null
            )
        )
        assertTrue(
            com.example.data.model.isPresenceVisibleInZone(
                viennaPresence,
                null,
                com.example.data.model.InternationalTrainRoute.VIENNA_BUDAPEST
            )
        )
    }

    @Test
    fun `buildInteriorForOnlinePlayerHome builds walkable interior with host and meetup tokens roundtrip`() {
        val host = com.example.data.model.PlayerPresence(
            userId = "u_host",
            penName = "Deniz",
            appearanceJson = com.example.data.model.embedWorldMetaInAppearanceJson(
                "",
                com.example.data.model.PresenceWorldMeta(
                    activeRegionId = "FERRY_ADALAR",
                    homeRegionId = "FERRY_ADALAR",
                    homeTier = 4,
                    furnitureSummary = "Piyano, Okuma Koltuğu"
                )
            )
        )
        val interior = com.example.data.model.buildInteriorForOnlinePlayerHome(
            host = host,
            returnX = 38.0f,
            returnZ = 47.4f,
            returnFacing = 0f
        )
        assertEquals(com.example.data.model.InteriorKind.PLAYER_HOME, interior.kind)
        assertEquals(host.userId, interior.hostPresence?.userId)
        assertEquals("FERRY_ADALAR", interior.hostHomeRegion?.id)
        assertTrue(interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.HOME_SOFA })
        assertTrue(interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.HOME_COFFEE_TABLE })
        assertTrue(interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.EXIT_DOOR })

        val token = com.example.data.model.buildMeetupInviteVenueToken("TRAIN_PARIS", com.example.data.model.MeetupInviteMode.AT_MY_HOME)
        val (reg, mode) = com.example.data.model.parseMeetupInviteVenueToken(token)
        assertEquals("TRAIN_PARIS", reg.id)
        assertEquals(com.example.data.model.MeetupInviteMode.AT_MY_HOME, mode)
    }

    @Test
    fun `room persists relocated homeRegionId in PlayerProfile`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val profile = PlayerProfile(
                userId = "u_region_test",
                fullName = "Ece Kaya",
                penName = "EceK",
                homeRegionId = "MODA"
            )
            repo.createProfile(profile)
            repo.updateProfileFields("u_region_test", mapOf("homeRegionId" to "TRAIN_VIENNA"))
            val updated = repo.observeProfile("u_region_test").first()
            assertEquals("TRAIN_VIENNA", updated?.homeRegionId)
        } finally {
            db.close()
        }
    }

    @Test
    fun `fictional city council venue, interior stations, and politicians are walkable and non-overlapping`() {
        val council = com.example.data.model.DistrictVenue.CITY_COUNCIL
        assertTrue(com.example.data.model.canEnterModaVenueInterior(council))
        val interior = com.example.data.model.buildInteriorForModaVenue(council, 42.4f, 3.6f, 0f)
        assertEquals(com.example.data.model.InteriorKind.CITY_COUNCIL, interior.kind)
        assertTrue(interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.COUNCIL_PODIUM })
        assertTrue(interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.CAMPAIGN_DESK })
        assertTrue(interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.PRESS_CORNER })

        // Council building sits east of the N-S cross avenue (x = 33.9..37.7) and clear of Courthouse (25.9..34.1)
        assertTrue(council.x - council.width * 0.5f > 37.8f)

        // All 5 fictional politicians have unique IDs and stand in the plaza south of buildings
        val pols = com.example.data.model.FICTIONAL_POLITICIANS
        assertEquals(5, pols.size)
        assertEquals(5, pols.map { it.id }.toSet().size)
        pols.forEach { p ->
            assertTrue("${p.name} z=${p.worldZ} must stand clear of northern facades", p.worldZ in 3.5f..5.2f)
        }
    }

    @Test
    fun `civic ranks, city policies, mayor election, and civicRoleLabel presence metadata work as designed`() {
        // Without winning election, support caps rank at COUNCIL_MEMBER
        assertEquals(com.example.data.model.CivicRank.VOLUNTEER, com.example.data.model.CivicRank.forSupport(10, false))
        assertEquals(com.example.data.model.CivicRank.NEIGHBORHOOD_REP, com.example.data.model.CivicRank.forSupport(40, false))
        assertEquals(com.example.data.model.CivicRank.COUNCIL_MEMBER, com.example.data.model.CivicRank.forSupport(250, false))
        assertEquals(com.example.data.model.CivicRank.MAYOR, com.example.data.model.CivicRank.forSupport(160, true))
        assertEquals(com.example.data.model.CivicRank.CULTURE_ENVOY, com.example.data.model.CivicRank.forSupport(230, true))

        // City policies apply real fare, grocery, bill, and royalty math
        val allPolicies = com.example.data.model.CityPolicyId.entries.toSet()
        assertEquals(70L, com.example.data.model.discountedTransportFare(100L, allPolicies))
        assertEquals(85L, com.example.data.model.discountedPolicyGroceryPrice(100L, allPolicies))
        assertEquals(80L, com.example.data.model.adjustedPolicyBillAmount(100L, allPolicies))
        assertEquals(1.20, com.example.data.model.policyRoyaltyMultiplier(allPolicies), 0.001)
        assertEquals(1.0, com.example.data.model.policyRoyaltyMultiplier(emptySet()), 0.001)

        // Election threshold requires strong support + endorsements
        val (lostLow, shareLow) = com.example.data.model.evaluateMayorElection(10, mapOf("a" to 20), 0)
        assertFalse(lostLow)
        assertTrue(shareLow < 51)
        val (wonHigh, shareHigh) = com.example.data.model.evaluateMayorElection(150, mapOf("a" to 80, "b" to 80), 4)
        assertTrue(wonHigh)
        assertTrue(shareHigh >= 51)

        // civicRoleLabel roundtrips cleanly in PresenceWorldMeta within 2500 chars
        val encoded = com.example.data.model.embedWorldMetaInAppearanceJson(
            "{}",
            com.example.data.model.PresenceWorldMeta(civicRoleLabel = "Belediye Başkanı")
        )
        assertTrue(encoded.length <= 2500)
        assertEquals("Belediye Başkanı", com.example.data.model.parseWorldMetaFromAppearanceJson(encoded)?.civicRoleLabel)
    }

    @Test
    fun `cafe menu items provide positive stats and valid prices`() {
        val items = com.example.data.model.CAFE_MENU_ITEMS
        assertTrue(items.size >= 4)
        assertEquals(items.size, items.map { it.id }.toSet().size)
        items.forEach { item ->
            assertTrue(item.price > 0L)
            assertTrue(item.energyDelta > 0)
            assertTrue(item.inspirationDelta > 0)
            assertTrue(item.title.isNotBlank())
        }
    }

    @Test
    fun `starter house has all 6 rooms balcony hinged doors and unobstructed furniture`() {
        val walls = com.example.data.model.buildStarterHouseWalls("u_house")
        val furniture = com.example.data.model.buildStarterHouseFurniture("u_house")
        val doors = walls.filter { it.kind == com.example.data.model.WallKind.DOOR }
        val windows = walls.filter { it.kind == com.example.data.model.WallKind.WINDOW }

        assertEquals("Expected 6 hinged doors (front, balcony, bedroom, bathroom, salon, kitchen)", 6, doors.size)
        assertTrue("Expected multiple windows for natural light", windows.size >= 8)

        // Check room zone labels
        assertEquals(com.example.data.model.HomeRoomZone.BEDROOM, com.example.data.model.homeRoomZoneAt(2, 2))
        assertEquals(com.example.data.model.HomeRoomZone.BATHROOM, com.example.data.model.homeRoomZoneAt(7, 2))
        assertEquals(com.example.data.model.HomeRoomZone.LIVING, com.example.data.model.homeRoomZoneAt(2, 5))
        assertEquals(com.example.data.model.HomeRoomZone.HALLWAY, com.example.data.model.homeRoomZoneAt(4, 5))
        assertEquals(com.example.data.model.HomeRoomZone.KITCHEN, com.example.data.model.homeRoomZoneAt(7, 5))
        assertEquals(com.example.data.model.HomeRoomZone.BALCONY, com.example.data.model.homeRoomZoneAt(2, 7))
        assertEquals(com.example.data.model.HomeRoomZone.PORCH, com.example.data.model.homeRoomZoneAt(4, 7))

        // Every doorway's adjacent walking tiles must stay free of solid furniture
        val solidTiles = furniture.filter { it.kind != FurnitureKind.RUG }.map { it.gridX to it.gridZ }.toSet()
        for (door in doors) {
            val (t1, t2) = if (door.orientation == com.example.data.model.WallOrientation.NORTH) {
                (door.gridX to door.gridZ - 1) to (door.gridX to door.gridZ)
            } else {
                (door.gridX - 1 to door.gridZ) to (door.gridX to door.gridZ)
            }
            assertFalse("Furniture blocks door ${door.id} tile $t1", t1 in solidTiles)
            assertFalse("Furniture blocks door ${door.id} tile $t2", t2 in solidTiles)
        }
    }

    @Test
    fun `closed door blocks walking and open door allows smooth passage`() {
        val walls = com.example.data.model.buildStarterHouseWalls("u_door")
        val frontDoor = walls.first {
            it.kind == com.example.data.model.WallKind.DOOR &&
                it.orientation == com.example.data.model.WallOrientation.NORTH &&
                it.gridX == 4 && it.gridZ == 7
        }
        val (porchX, porchZ) = homeGridToWorld(4, 7)
        val (hallX, hallZ) = homeGridToWorld(4, 6)

        // With blockClosedDoors = true and door closed, player stays on the porch side
        val (_, blockedZ) = com.example.data.model.resolveWallCollision(
            oldX = porchX,
            oldZ = porchZ,
            targetX = hallX,
            targetZ = hallZ,
            walls = walls,
            radius = 0.28f,
            openDoorIds = emptySet(),
            blockClosedDoors = true
        )
        assertTrue("Closed front door must block entry (got z=$blockedZ, hallZ=$hallZ)", blockedZ > hallZ + 0.45f)

        // With door ID inside openDoorIds, player walks cleanly into the hallway
        val (_, passedZ) = com.example.data.model.resolveWallCollision(
            oldX = porchX,
            oldZ = porchZ,
            targetX = hallX,
            targetZ = hallZ,
            walls = walls,
            radius = 0.28f,
            openDoorIds = setOf(frontDoor.id),
            blockClosedDoors = true
        )
        assertEquals("Open front door must allow full passage", hallZ, passedZ, 0.05f)

        // Interior bedroom door (4,4,N) behaves identically
        val bedroomDoor = walls.first {
            it.kind == com.example.data.model.WallKind.DOOR &&
                it.orientation == com.example.data.model.WallOrientation.NORTH &&
                it.gridX == 4 && it.gridZ == 4
        }
        val (hallTopX, hallTopZ) = homeGridToWorld(4, 4)
        val (bedEntryX, bedEntryZ) = homeGridToWorld(4, 3)
        val (_, bedBlockedZ) = com.example.data.model.resolveWallCollision(
            oldX = hallTopX, oldZ = hallTopZ, targetX = bedEntryX, targetZ = bedEntryZ,
            walls = walls, radius = 0.28f, openDoorIds = emptySet(), blockClosedDoors = true
        )
        assertTrue("Closed bedroom door must block entry", bedBlockedZ > bedEntryZ + 0.45f)

        val (_, bedOpenZ) = com.example.data.model.resolveWallCollision(
            oldX = hallTopX, oldZ = hallTopZ, targetX = bedEntryX, targetZ = bedEntryZ,
            walls = walls, radius = 0.28f, openDoorIds = setOf(bedroomDoor.id), blockClosedDoors = true
        )
        assertEquals(bedEntryZ, bedOpenZ, 0.05f)
    }

    @Test
    fun `all 6 house rooms are reachable from porch when doors open via BFS`() {
        val walls = com.example.data.model.buildStarterHouseWalls("u_bfs")
        val furniture = com.example.data.model.buildStarterHouseFurniture("u_bfs")
        val openDoorIds = walls.filter { it.kind == com.example.data.model.WallKind.DOOR }.map { it.id }.toSet()
        val solidFurnitureTiles = furniture.filter { it.kind != FurnitureKind.RUG }.map { it.gridX to it.gridZ }.toSet()

        fun canStep(from: Pair<Int, Int>, to: Pair<Int, Int>): Boolean {
            if (to.first !in 0 until com.example.data.model.HOME_GRID_COLS ||
                to.second !in 0 until com.example.data.model.HOME_GRID_ROWS
            ) return false
            if (to in solidFurnitureTiles) return false
            val (fx, fz) = homeGridToWorld(from.first, from.second)
            val (tx, tz) = homeGridToWorld(to.first, to.second)
            val (rx, rz) = com.example.data.model.resolveWallCollision(
                oldX = fx, oldZ = fz, targetX = tx, targetZ = tz,
                walls = walls, radius = 0.24f, openDoorIds = openDoorIds, blockClosedDoors = true
            )
            return abs(rx - tx) < 0.08f && abs(rz - tz) < 0.08f
        }

        val queue = ArrayDeque<Pair<Int, Int>>()
        val visited = mutableSetOf<Pair<Int, Int>>()
        val start = 4 to 7 // Giriş Verandası
        queue.add(start)
        visited.add(start)

        val dirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for ((dx, dz) in dirs) {
                val next = (cur.first + dx) to (cur.second + dz)
                if (next !in visited && canStep(cur, next)) {
                    visited.add(next)
                    queue.add(next)
                }
            }
        }

        val reachedZones = visited.map { com.example.data.model.homeRoomZoneAt(it.first, it.second) }.toSet()
        assertTrue("Koridor must be reachable", com.example.data.model.HomeRoomZone.HALLWAY in reachedZones)
        assertTrue("Salon must be reachable", com.example.data.model.HomeRoomZone.LIVING in reachedZones)
        assertTrue("Mutfak must be reachable", com.example.data.model.HomeRoomZone.KITCHEN in reachedZones)
        assertTrue("Yatak Odası must be reachable", com.example.data.model.HomeRoomZone.BEDROOM in reachedZones)
        assertTrue("Banyo must be reachable", com.example.data.model.HomeRoomZone.BATHROOM in reachedZones)
        assertTrue("Balkon must be reachable", com.example.data.model.HomeRoomZone.BALCONY in reachedZones)
    }

    @Test
    fun `resetToModernStarterHome persists full starter house walls and furniture in Room`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val uid = "u_modern_home"
            repo.createProfile(PlayerProfile(id = uid, userId = uid, fullName = "Test Yazar", penName = "Test"))

            val result = repo.resetToModernStarterHome(uid)
            assertTrue(result.isSuccess)

            val savedWalls = repo.observeHomeWalls(uid).first()
            val savedFurniture = repo.observeHomeFurniture(uid).first()
            assertEquals(6, savedWalls.count { it.kind == com.example.data.model.WallKind.DOOR })
            assertTrue(savedFurniture.any { it.kind == FurnitureKind.BED })
            assertTrue(savedFurniture.any { it.kind == FurnitureKind.SOFA })
            assertTrue(savedFurniture.any { it.kind == FurnitureKind.STOVE })
            assertTrue(savedFurniture.any { it.kind == FurnitureKind.SHOWER })
        } finally {
            db.close()
        }
    }

    @Test
    fun `apartment library and restaurant venues sit clear of all other buildings and roads`() {
        val newVenues = listOf(
            DistrictVenue.APARTMENT,
            DistrictVenue.LIBRARY,
            DistrictVenue.RESTAURANT
        )
        val allVenues = DistrictVenue.entries

        for (v in newVenues) {
            val vMinX = v.x - v.width * 0.5f
            val vMaxX = v.x + v.width * 0.5f
            val vMinZ = v.z - v.depth * 0.5f
            val vMaxZ = v.z + v.depth * 0.5f

            for (other in allVenues) {
                if (other == v) continue
                val oMinX = other.x - other.width * 0.5f
                val oMaxX = other.x + other.width * 0.5f
                val oMinZ = other.z - other.depth * 0.5f
                val oMaxZ = other.z + other.depth * 0.5f

                val overlapsX = vMinX < oMaxX && vMaxX > oMinX
                val overlapsZ = vMinZ < oMaxZ && vMaxZ > oMinZ
                assertFalse("${v.name} overlaps ${other.name}", overlapsX && overlapsZ)
            }

            // Must stay clear of east-west roads (Sahil z=8.3..12.9, Cagaloglu z=-12.9..-8.7, Pera z=-26.5..-22.5)
            assertFalse("${v.name} overlaps Sahil road", vMinZ < 12.9f && vMaxZ > 8.3f)
            assertFalse("${v.name} overlaps Cagaloglu road", vMinZ < -8.7f && vMaxZ > -12.9f)
            assertFalse("${v.name} overlaps Pera road", vMinZ < -22.5f && vMaxZ > -26.5f)
        }
    }

    @Test
    fun `all five requested city buildings have enterable walkable interiors with clear spawn and stations`() {
        val targets = listOf(
            DistrictVenue.APARTMENT to com.example.data.model.InteriorKind.APARTMENT_LOBBY,
            DistrictVenue.LIBRARY to com.example.data.model.InteriorKind.LIBRARY,
            DistrictVenue.RESTAURANT to com.example.data.model.InteriorKind.RESTAURANT,
            DistrictVenue.CAFE to com.example.data.model.InteriorKind.CAFE_BAKERY,
            DistrictVenue.BOOKSTORE to com.example.data.model.InteriorKind.BOOKSTORE_PUBLISHER
        )
        for ((venue, expectedKind) in targets) {
            assertTrue("${venue.name} must be enterable", com.example.data.model.canEnterModaVenueInterior(venue))
            val interior = com.example.data.model.buildInteriorForModaVenue(venue, venue.x, venue.z + venue.depth * 0.5f + 1.5f, 0f)
            assertEquals("InteriorKind mismatch for ${venue.name}", expectedKind, interior.kind)
            assertTrue("${venue.name} missing EXIT_DOOR", interior.stations.any { it.kind == com.example.data.model.InteriorStationKind.EXIT_DOOR })
            assertTrue("${venue.name} needs >= 2 interactive stations", interior.stations.size >= 3)

            // Spawn position must be unobstructed inside the room
            val (sx, sz) = com.example.data.model.clampAndResolveInteriorWalk(
                interior,
                com.example.data.model.INTERIOR_SPAWN_X,
                com.example.data.model.INTERIOR_SPAWN_Z,
                com.example.data.model.INTERIOR_SPAWN_X,
                com.example.data.model.INTERIOR_SPAWN_Z
            )
            assertEquals("${venue.name} spawn X blocked", com.example.data.model.INTERIOR_SPAWN_X, sx, 0.01f)
            assertEquals("${venue.name} spawn Z blocked", com.example.data.model.INTERIOR_SPAWN_Z, sz, 0.01f)

            // Every station center must be clear of colliders so player can stand and trigger it
            for (st in interior.stations) {
                val (rx, rz) = com.example.data.model.clampAndResolveInteriorWalk(interior, st.x, st.z, st.x, st.z, radius = 0.1f)
                assertEquals("${venue.name} station ${st.id} X blocked", st.x, rx, 0.02f)
                assertEquals("${venue.name} station ${st.id} Z blocked", st.z, rz, 0.02f)
            }
        }
    }

    @Test
    fun `registerInGameWithRecovery generates hashed code, resets password, and rotates code`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val reg = repo.registerInGameWithRecovery(
                username = "kurtarma_yazar",
                displayName = "Deniz",
                password = "initialPassword1"
            )
            assertTrue(reg.isSuccess)
            val created = reg.getOrThrow()
            assertTrue(created.recoveryCode.startsWith("INK-"))

            // Stored recovery code must be PBKDF2-hashed, never plaintext
            val stored = repo.getAccountSummary(created.userId)!!
            assertTrue(stored.recoveryCodeHash.startsWith("pbkdf2_"))
            assertFalse(stored.recoveryCodeHash.contains(created.recoveryCode))
            assertTrue(stored.recoveryCodeSalt.isNotBlank())

            // Reset using lowercase code without hyphens should succeed and return a rotated code
            val relaxedCode = created.recoveryCode.lowercase().replace("-", "")
            val reset1 = repo.resetPasswordWithRecoveryCode("kurtarma_yazar", relaxedCode, "newPassword2")
            assertTrue(reset1.isSuccess)
            val rotatedCode = reset1.getOrThrow()
            assertTrue(rotatedCode.startsWith("INK-"))
            assertFalse("Recovery code must rotate on use", rotatedCode == created.recoveryCode)

            // Old password fails, new password succeeds
            assertTrue(repo.loginInGame("kurtarma_yazar", "initialPassword1").isFailure)
            assertTrue(repo.loginInGame("kurtarma_yazar", "newPassword2").isSuccess)

            // Old recovery code is invalidated; rotated code works
            assertTrue(repo.resetPasswordWithRecoveryCode("kurtarma_yazar", created.recoveryCode, "badTry3").isFailure)
            assertTrue(repo.resetPasswordWithRecoveryCode("kurtarma_yazar", rotatedCode, "finalPassword3").isSuccess)
            assertTrue(repo.loginInGame("kurtarma_yazar", "finalPassword3").isSuccess)
        } finally {
            db.close()
        }
    }

    @Test
    fun `security question reset normalizes Turkish case and rejects wrong answers`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val question = LocalInkDreamsRepository.SECURITY_QUESTIONS.first()
            val reg = repo.registerInGameWithRecovery(
                username = "soru_test",
                displayName = "Merve",
                password = "passBefore1",
                securityQuestion = question,
                securityAnswer = "İstanbul İmam Hatip"
            )
            assertTrue(reg.isSuccess)
            val uid = reg.getOrThrow().userId

            // Stored answer must be PBKDF2-hashed
            val stored = repo.getAccountSummary(uid)!!
            assertEquals(question, stored.securityQuestion)
            assertTrue(stored.securityAnswerHash.startsWith("pbkdf2_"))
            assertFalse(stored.securityAnswerHash.contains("İstanbul"))

            // Fetch question returns saved question
            assertEquals(question, repo.getSecurityQuestionForUsername("soru_test").getOrThrow())

            // Wrong answer must fail and preserve original password
            assertTrue(repo.resetPasswordWithSecurityQuestion("soru_test", "Yanlis Cevap", "hacked123").isFailure)
            assertTrue(repo.loginInGame("soru_test", "passBefore1").isSuccess)

            // Turkish lowercase/uppercase + extra spaces should match
            val resetOk = repo.resetPasswordWithSecurityQuestion("soru_test", "  istanbul   imam hatip  ", "passAfter2")
            assertTrue(resetOk.isSuccess)
            assertTrue(repo.loginInGame("soru_test", "passBefore1").isFailure)
            assertTrue(repo.loginInGame("soru_test", "passAfter2").isSuccess)

            // Account registered without security question fails cleanly
            assertTrue(repo.registerInGame("sorusuz_user", "Ali", "pass1234").isSuccess)
            assertTrue(repo.getSecurityQuestionForUsername("sorusuz_user").isFailure)
        } finally {
            db.close()
        }
    }

    @Test
    fun `forgot password rejects cloud accounts and enforces lockout after repeated failures`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            // Cloud account isolation
            val cloudRes = repo.activateCloudAccount("firebaseUid999", "Bulut Yazar")
            assertTrue(cloudRes.isSuccess)
            val cloudUsername = "cloud_firebase"
            assertTrue(repo.getSecurityQuestionForUsername(cloudUsername).isFailure)
            assertTrue(repo.resetPasswordWithRecoveryCode(cloudUsername, "INK-AAAA-AA", "newPass1").isFailure)
            assertTrue(repo.resetPasswordWithSecurityQuestion(cloudUsername, "cevap", "newPass1").isFailure)

            // Lockout after 5 wrong recovery code attempts
            val reg = repo.registerInGameWithRecovery(
                username = "kilit_test",
                displayName = "Kerem",
                password = "safePassword1"
            ).getOrThrow()
            repeat(5) {
                assertTrue(repo.resetPasswordWithRecoveryCode("kilit_test", "INK-ZZZZ-99", "tryPass1").isFailure)
            }
            // Even the real code must be rejected while locked out
            val lockedAttempt = repo.resetPasswordWithRecoveryCode("kilit_test", reg.recoveryCode, "newSafe2")
            assertTrue(lockedAttempt.isFailure)
            assertTrue(lockedAttempt.exceptionOrNull()?.localizedMessage?.contains("saniye") == true)
        } finally {
            db.close()
        }
    }

    @Test
    fun `regenerateRecoveryCode requires password, supports legacy accounts, and invalidates old code`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val reg = repo.registerInGameWithRecovery(
                username = "eski_yazar",
                displayName = "Selin",
                password = "currentPass1"
            ).getOrThrow()

            // Wrong password must fail and keep previous code valid
            assertTrue(repo.regenerateRecoveryCode(reg.userId, "wrongPass").isFailure)

            // Correct password produces a new code and invalidates the old one
            val freshRes = repo.regenerateRecoveryCode(reg.userId, "currentPass1")
            assertTrue(freshRes.isSuccess)
            val freshCode = freshRes.getOrThrow()
            assertTrue(freshCode.startsWith("INK-"))
            assertFalse(freshCode == reg.recoveryCode)

            assertTrue(repo.resetPasswordWithRecoveryCode("eski_yazar", reg.recoveryCode, "nextPass2").isFailure)
            assertTrue(repo.resetPasswordWithRecoveryCode("eski_yazar", freshCode, "nextPass2").isSuccess)
            assertTrue(repo.loginInGame("eski_yazar", "nextPass2").isSuccess)

            // Guest and cloud accounts are excluded
            val guestUid = repo.quickStartGuest().getOrThrow()
            assertFalse(repo.isLocalPasswordAccount(repo.getAccountSummary(guestUid)!!))
            assertTrue(repo.regenerateRecoveryCode(guestUid, "anyPass").isFailure)

            val cloudUid = repo.activateCloudAccount("cloudUid777", "Bulut").getOrThrow()
            assertFalse(repo.isLocalPasswordAccount(repo.getAccountSummary(cloudUid)!!))
            assertTrue(repo.regenerateRecoveryCode(cloudUid, "anyPass").isFailure)
        } finally {
            db.close()
        }
    }

    @Test
    fun `backup export and import preserves purchases and progress, strips auth secrets, rejects tampering, and isolates userId`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val repo = LocalInkDreamsRepository(dao)

            // Create source account with password + recovery code + security question
            val src = repo.registerInGameWithRecovery(
                username = "yedek_kaynak",
                displayName = "Deniz",
                password = "secretPassword99",
                securityQuestion = "İlk evcil hayvan?",
                securityAnswer = "Pamuk"
            ).getOrThrow()

            val now = System.currentTimeMillis()
            fun starterProfile(uid: String, name: String, money: Long = 1000L, rep: Int = 10, readers: Int = 5, tier: Int = 1) =
                com.example.data.local.PlayerProfileEntity(
                    userId = uid,
                    fullName = name,
                    penName = name,
                    background = "ROMANCI",
                    aspiration = "BESTSELLER",
                    personalityTraits = "CREATIVE",
                    careerId = "WRITER",
                    careerLevel = 1,
                    workProgress = 0,
                    isWorking = false,
                    money = money,
                    hunger = 80,
                    energy = 80,
                    inspiration = 80,
                    hygiene = 80,
                    funNeed = 80,
                    socialNeed = 80,
                    reputation = rep,
                    readers = readers,
                    posX = 0.0,
                    posZ = 0.0,
                    facing = 0.0,
                    bodyHeight = 1.0f,
                    bodyBuild = 0.5f,
                    shoulderWidth = 0.5f,
                    faceRoundness = 0.5f,
                    skinTone = "#E4B896",
                    hairStyle = "WAVY",
                    hairColor = "#2C1E1A",
                    eyeColor = "#4A3728",
                    outfitStyle = "TRENCH",
                    outfitColor = "#2F6E7E",
                    glassesOn = false,
                    ownedRing = "",
                    spouseName = "",
                    spouseUid = "",
                    weddingVenue = "",
                    childName = "",
                    childAgeStage = "",
                    homeFloorStyle = com.example.data.model.HomeFloorStyle.entries.first().name,
                    homeWallStyle = com.example.data.model.HomeWallStyle.entries.first().name,
                    homeTier = tier,
                    lastSeenMs = now,
                    createdAtMs = now,
                    updatedAtMs = now
                )

            dao.upsertProfile(
                starterProfile(src.userId, "Deniz", money = 42500L, rep = 340, readers = 12800, tier = 3).copy(
                    ownedRing = "Pırlanta Tektaş",
                    spouseName = "Kaan"
                )
            )
            dao.upsertInventoryItem(
                com.example.data.local.InventoryItemEntity(
                    id = "inv_src_1",
                    userId = src.userId,
                    category = com.example.data.model.InventoryCategory.GIFT.name,
                    refKey = "ring_diamond_src",
                    title = "Pırlanta Tektaş",
                    value = 18000L,
                    quantity = 2,
                    createdAtMs = now
                )
            )
            dao.upsertHomeFurniture(
                com.example.data.local.HomeFurnitureEntity(
                    id = "furn_src_1",
                    userId = src.userId,
                    kind = com.example.data.model.FurnitureKind.BOOKCASE.name,
                    gridX = 3,
                    gridZ = 2,
                    rotationQuarter = 1,
                    createdAtMs = now
                )
            )
            dao.upsertHomeWall(
                com.example.data.local.HomeWallEntity(
                    id = "wall_src_1",
                    userId = src.userId,
                    gridX = 1,
                    gridZ = 0,
                    orientation = com.example.data.model.WallOrientation.NORTH.name,
                    wallKind = com.example.data.model.WallKind.DOOR.name,
                    createdAtMs = now
                )
            )
            dao.upsertManuscript(
                com.example.data.local.ManuscriptEntity(
                    id = "ms_src_1",
                    userId = src.userId,
                    title = "Moda Sahilinde Kış",
                    genre = "Roman",
                    synopsis = "Özet",
                    chapterText = "İlk bölüm metni.",
                    wordCount = 240,
                    quality = 88,
                    stage = "PUBLISHED",
                    stageProgress = 100,
                    publisherMode = "SELF_PUBLISH",
                    publisherName = "Ink Press",
                    authorName = "Deniz",
                    royaltyRate = 70,
                    advanceAmount = 5000,
                    paperType = "Ivory 70gr",
                    bindingType = "Karton Kapak",
                    printRun = 1000,
                    unitPrice = 220,
                    isbn = "978-625-000-010-3",
                    bandrolCode = "",
                    copiesSold = 650,
                    totalRevenue = 14300,
                    venueBonus = 0,
                    coverHex = "#2F6E7E",
                    contractYears = 3,
                    edition = 1,
                    revisionRequired = false,
                    revisionNote = "",
                    signingEventDone = false,
                    pendingRoyalty = 0,
                    translatedLanguages = "EN",
                    createdAtMs = now,
                    updatedAtMs = now
                )
            )

            // Export JSON and verify auth secrets are strictly excluded
            val exported = repo.exportBackupJson(src.userId).getOrThrow()
            assertFalse(exported.contains("passwordHash"))
            assertFalse(exported.contains("passwordSalt"))
            assertFalse(exported.contains("recoveryCodeHash"))
            assertFalse(exported.contains("securityAnswerHash"))
            assertFalse(exported.contains("secretPassword99"))
            assertFalse(exported.contains(src.recoveryCode))
            assertFalse(exported.contains("Pamuk"))

            // Tampered payload must be rejected by SHA-256 check
            val tampered = exported.replace("42500", "99999999")
            assertTrue(repo.importBackupJson(src.userId, tampered).isFailure)

            // Import into a brand-new account and verify foreign userId isolation + full restoration
            val destUid = repo.quickStartGuest().getOrThrow()
            dao.upsertProfile(starterProfile(destUid, "Misafir", money = 1000L, rep = 5, readers = 1, tier = 1))
            val summary = repo.importBackupJson(destUid, exported).getOrThrow()
            assertEquals(42500L, summary.restoredMoney)
            assertEquals(1, summary.inventoryMerged)
            assertEquals(1, summary.furnitureRestored)
            assertEquals(1, summary.wallsRestored)
            assertEquals(1, summary.manuscriptsRestored)

            val destProfile = dao.getProfile(destUid)!!
            assertEquals(42500L, destProfile.money)
            assertEquals(340, destProfile.reputation)
            assertEquals(12800, destProfile.readers)
            assertEquals(3, destProfile.homeTier)
            assertEquals("Pırlanta Tektaş", destProfile.ownedRing)

            val destInv = repo.getInventorySnapshot(destUid)
            assertEquals(1, destInv.size)
            assertEquals(destUid, destInv.first().userId)
            assertEquals(2, destInv.first().quantity)

            val destFurn = repo.getHomeFurnitureSnapshot(destUid)
            assertTrue(destFurn.all { it.userId == destUid })
            assertTrue(destFurn.any { it.kind == com.example.data.model.FurnitureKind.BOOKCASE && it.gridX == 3 && it.gridZ == 2 })

            val destWalls = repo.getHomeWallsSnapshot(destUid)
            assertTrue(destWalls.all { it.userId == destUid })
            assertTrue(destWalls.any { it.orientation == com.example.data.model.WallOrientation.NORTH && it.kind == com.example.data.model.WallKind.DOOR })

            val destMs = repo.getManuscriptsSnapshot(destUid)
            assertTrue(destMs.any { it.title == "Moda Sahilinde Kış" && it.userId == destUid })
        } finally {
            db.close()
        }
    }

    @Test
    fun `cloud merge preserves higher local progress and restores higher cloud purchases`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val repo = LocalInkDreamsRepository(dao)
            val uid = repo.activateCloudAccount("cloudMerge01", "Yazar").getOrThrow()
            val now = System.currentTimeMillis()
            dao.upsertProfile(
                com.example.data.local.PlayerProfileEntity(
                    userId = uid,
                    fullName = "Yazar",
                    penName = "Yazar",
                    background = "ROMANCI",
                    aspiration = "BESTSELLER",
                    personalityTraits = "CREATIVE",
                    careerId = "WRITER",
                    careerLevel = 1,
                    workProgress = 0,
                    isWorking = false,
                    money = 5000L,
                    hunger = 80,
                    energy = 80,
                    inspiration = 80,
                    hygiene = 80,
                    funNeed = 80,
                    socialNeed = 80,
                    reputation = 120,
                    readers = 400,
                    posX = 0.0,
                    posZ = 0.0,
                    facing = 0.0,
                    bodyHeight = 1.0f,
                    bodyBuild = 0.5f,
                    shoulderWidth = 0.5f,
                    faceRoundness = 0.5f,
                    skinTone = "#E4B896",
                    hairStyle = "WAVY",
                    hairColor = "#2C1E1A",
                    eyeColor = "#4A3728",
                    outfitStyle = "TRENCH",
                    outfitColor = "#2F6E7E",
                    glassesOn = false,
                    ownedRing = "",
                    spouseName = "",
                    spouseUid = "",
                    weddingVenue = "",
                    childName = "",
                    childAgeStage = "",
                    homeFloorStyle = com.example.data.model.HomeFloorStyle.entries.first().name,
                    homeWallStyle = com.example.data.model.HomeWallStyle.entries.first().name,
                    homeTier = 2,
                    lastSeenMs = now,
                    createdAtMs = now,
                    updatedAtMs = now
                )
            )

            // Stale cloud doc with lower balance must NOT downgrade local progress
            val mergedFromStale = repo.mergeProfileFromCloud(
                userId = uid,
                cloudMoney = 1000L,
                cloudReputation = 50,
                cloudReaders = 100,
                cloudHomeTier = 1,
                cloudSpouseName = "Can",
                cloudBackground = "ROMANCI",
                cloudAppearanceJson = "",
                cloudUpdatedAtMs = now - 5_000L
            )
            assertTrue(mergedFromStale.isSuccess)
            assertFalse(mergedFromStale.getOrThrow())
            val afterStale = dao.getProfile(uid)!!
            assertEquals(5000L, afterStale.money)
            assertEquals(120, afterStale.reputation)
            assertEquals(2, afterStale.homeTier)

            // Newer cloud doc with higher balance restores wealth while preserving existing fields
            val mergedFromRich = repo.mergeProfileFromCloud(
                userId = uid,
                cloudMoney = 82000L,
                cloudReputation = 500,
                cloudReaders = 15000,
                cloudHomeTier = 4,
                cloudSpouseName = "Can",
                cloudBackground = "ROMANCI",
                cloudAppearanceJson = "",
                cloudUpdatedAtMs = now + 10_000L
            )
            assertTrue(mergedFromRich.isSuccess)
            assertTrue(mergedFromRich.getOrThrow())
            val afterRich = dao.getProfile(uid)!!
            assertEquals(82000L, afterRich.money)
            assertEquals(500, afterRich.reputation)
            assertEquals(4, afterRich.homeTier)
            assertEquals("Can", afterRich.spouseName)

            // Cloud inventory merge keeps higher quantity & value
            assertTrue(
                repo.mergeInventoryItemFromCloud(
                    userId = uid,
                    item = com.example.data.model.InventoryItem(
                        id = "inv_c1",
                        userId = uid,
                        category = com.example.data.model.InventoryCategory.ART,
                        refKey = "art_bosphorus",
                        title = "Boğaz Tablosu",
                        value = 7500L,
                        quantity = 3
                    )
                ).getOrThrow()
            )
            assertFalse(
                repo.mergeInventoryItemFromCloud(
                    userId = uid,
                    item = com.example.data.model.InventoryItem(
                        id = "inv_c1",
                        userId = uid,
                        category = com.example.data.model.InventoryCategory.ART,
                        refKey = "art_bosphorus",
                        title = "Boğaz Tablosu",
                        value = 5000L,
                        quantity = 1
                    )
                ).getOrThrow()
            )
            val inv = repo.getInventorySnapshot(uid)
            assertEquals(1, inv.size)
            assertEquals(3, inv.first().quantity)
            assertEquals(7500L, inv.first().value)
        } finally {
            db.close()
        }
    }

    @Test
    fun `transit calculator computes taxi meter, rush hour traffic, fuel wear, and persists vehicle stats`() = runBlocking {
        val calc = com.example.data.model.TransitCalculator
        val calmFare = calc.computeTaxiFare(distanceMeters = 40f, traffic = com.example.data.model.TrafficDensity.CALM)
        val rushFare = calc.computeTaxiFare(distanceMeters = 40f, traffic = com.example.data.model.TrafficDensity.RUSH_HOUR)
        assertTrue(rushFare > calmFare)
        assertEquals(calc.TAXI_OPENING_FARE, calc.computeTaxiFare(0f, com.example.data.model.TrafficDensity.CALM))

        val spec = com.example.data.model.ROAD_VEHICLE_SPECS[com.example.data.model.LuxuryVehicleType.SPORTS_CAR]!!
        val fuelAfter = calc.computeFuelAfterTrip(currentPercent = 80, distanceMeters = 500f, spec = spec)
        assertTrue(fuelAfter in 1..79)
        assertTrue(calc.refuelCost(fuelAfter) > 0L)
        assertEquals(0L, calc.refuelCost(100))

        val maintAfter = calc.computeMaintenanceAfterTrip(currentPercent = 90, distanceMeters = 1000f, spec = spec)
        assertTrue(maintAfter in 10..89)
        assertTrue(calc.maintenanceCost(maintAfter) > 0L)

        // Minibus loop wraps cleanly back to stop 0
        val lastIdx = com.example.data.model.TransitStop.MINIBUS_LOOP.lastIndex
        assertEquals(0, calc.nextLoopStopIndex(lastIdx))

        // Vehicle state persistence keeps value=0 cleanly with quantity=1 for Firestore parity
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val uid = repo.quickStartGuest().getOrThrow()
            repo.setInventoryStateValue(
                userId = uid,
                category = com.example.data.model.InventoryCategory.FURNITURE,
                refKey = "vehicle_fuel_state",
                title = "Araç Yakıt Durumu",
                value = 0L
            ).getOrThrow()
            repo.setInventoryStateValue(
                userId = uid,
                category = com.example.data.model.InventoryCategory.FURNITURE,
                refKey = "vehicle_own_FAMILY_SEDAN",
                title = "Şehir Sedanı",
                value = 38000L
            ).getOrThrow()
            val inv = repo.getInventorySnapshot(uid)
            val fuelRow = inv.first { it.refKey == "vehicle_fuel_state" }
            assertEquals(0L, fuelRow.value)
            assertEquals(1, fuelRow.quantity)
            assertTrue(inv.any { it.refKey == "vehicle_own_FAMILY_SEDAN" && it.value == 38000L })
        } finally {
            db.close()
        }
    }

    @Test
    fun `home and work life calculator handles chores, recipes, commute, raises, payday, and persistence`() = runBlocking {
        val calc = com.example.data.model.HomeWorkLifeCalculator
        val baseHome = com.example.data.model.HomeLifeState(
            cleanliness = 50,
            dishesClean = 40,
            laundryClean = 45,
            stress = 50,
            activeBreakdown = com.example.data.model.HomeBreakdownKind.FAUCET_LEAK
        )
        val brokenComfort = calc.comfortScore(baseHome)
        val cleaned = calc.applyChore(baseHome.copy(activeBreakdown = com.example.data.model.HomeBreakdownKind.NONE), com.example.data.model.HouseholdChore.SWEEP_FLOORS)
        assertTrue(calc.comfortScore(cleaned) > brokenComfort)
        assertTrue(cleaned.stress < baseHome.stress)

        // Recipe ingredient consumption
        val menemen = com.example.data.model.KITCHEN_COOK_RECIPES.first()
        assertTrue(calc.canCook(baseHome.pantry, menemen))
        val afterCook = calc.consumeIngredients(baseHome.pantry, menemen)
        assertEquals(1, afterCook[com.example.data.model.PantryIngredient.EGGS])

        // Commute checks: on-time, late, and empty tank block
        val onTime = calc.computeCommuteOutcome(
            method = com.example.data.model.CommuteMethod.TAXI,
            minuteOfDay = 8 * 60 + 50,
            shiftStartHour = 9,
            hasOwnCar = false,
            carFuelPercent = 0
        )
        assertTrue(onTime.allowed)
        assertTrue(onTime.onTime)
        val late = calc.computeCommuteOutcome(
            method = com.example.data.model.CommuteMethod.WALK,
            minuteOfDay = 9 * 60 + 15,
            shiftStartHour = 9,
            hasOwnCar = false,
            carFuelPercent = 0
        )
        assertTrue(late.allowed)
        assertFalse(late.onTime)
        assertTrue(late.arrivedMinutesAfterStart > 0)
        val noFuel = calc.computeCommuteOutcome(
            method = com.example.data.model.CommuteMethod.OWN_CAR,
            minuteOfDay = 8 * 60 + 40,
            shiftStartHour = 9,
            hasOwnCar = true,
            carFuelPercent = 2
        )
        assertFalse(noFuel.allowed)

        // Career tasks and rank progression across all careers
        for (career in com.example.data.model.SimCareer.entries) {
            val task = calc.dailyTaskForCareer(career, simDay = 3)
            assertTrue(task.title.isNotBlank())
            assertTrue(calc.careerRankTitle(career, 5).isNotBlank())
        }
        assertTrue(calc.evaluateRaiseChance(performanceScore = 80, coworkerBond = 20))
        assertFalse(calc.evaluateRaiseChance(performanceScore = 50, coworkerBond = 20))
        assertTrue(
            calc.computePaydayPayout(
                career = com.example.data.model.SimCareer.WRITER,
                careerLevel = 3,
                salaryBonusPct = 16,
                performanceScore = 85,
                pendingPaycheck = 400L
            ) > 1000L
        )

        // Persistence round-trip via inventory_items
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val uid = repo.quickStartGuest().getOrThrow()
            repo.setInventoryStateValue(
                userId = uid,
                category = com.example.data.model.InventoryCategory.FURNITURE,
                refKey = "hw_stress",
                title = "Stres Seviyesi",
                value = 0L
            ).getOrThrow()
            repo.setInventoryStateValue(
                userId = uid,
                category = com.example.data.model.InventoryCategory.MEAL,
                refKey = com.example.data.model.PantryIngredient.EGGS.refKey,
                title = com.example.data.model.PantryIngredient.EGGS.title,
                value = 4L
            ).getOrThrow()
            val inv = repo.getInventorySnapshot(uid)
            assertEquals(0L, inv.first { it.refKey == "hw_stress" }.value)
            assertEquals(4L, inv.first { it.refKey == "hw_pantry_eggs" }.value)
        } finally {
            db.close()
        }
    }
}
