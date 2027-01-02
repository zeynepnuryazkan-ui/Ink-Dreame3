package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.InkDreamsDatabase
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.BagStyle
import com.example.data.model.BodyFrame
import com.example.data.model.BottomStyle
import com.example.data.model.EyeShape
import com.example.data.model.EyebrowShape
import com.example.data.model.GenderIdentity
import com.example.data.model.GlassesStyle
import com.example.data.model.JawShape
import com.example.data.model.LipShape
import com.example.data.model.NecklaceStyle
import com.example.data.model.NoseShape
import com.example.data.model.OutfitPresetSlot
import com.example.data.model.PiercingStyle
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.RingAccessory
import com.example.data.model.ShoeStyle
import com.example.data.model.SkinDetail
import com.example.data.model.TopStyle
import com.example.data.model.appearanceFromJson
import com.example.data.model.applyOutfitPreset
import com.example.data.model.buildPresetAppearances
import com.example.data.model.buildReferenceFashionIconAppearance
import com.example.data.model.randomizeAppearance
import com.example.data.model.toAppearanceParams
import com.example.ui.gl.MeshLibrary
import com.example.ui.gl.SimAppearanceParams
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CharacterAppearanceTest {

    @Test
    fun `reference fashion icon preset serializes and round-trips faithfully within Firestore size limit`() {
        val ref = buildReferenceFashionIconAppearance()
        val json = ref.toJsonString()
        assertTrue("Expected compact appearance JSON <= 2500 chars, was ${json.length}", json.length <= 2500)

        val decoded = appearanceFromJson(json)
        assertEquals(ref.skinTone, decoded.skinTone)
        assertEquals(ref.hairColor, decoded.hairColor)
        assertEquals(EyeShape.ALMOND.name, decoded.eyeShape)
        assertEquals(NoseShape.STRAIGHT.name, decoded.noseShape)
        assertEquals(LipShape.HEART.name, decoded.lipShape)
        assertEquals(EyebrowShape.ARCHED.name, decoded.eyebrowShape)
        assertEquals(JawShape.HEART.name, decoded.jawShape)
        assertEquals(SkinDetail.FRECKLES.name, decoded.skinDetail)
        assertEquals(TopStyle.CARDIGAN_LAYER.name, decoded.topStyle)
        assertEquals(BottomStyle.WIDE_JEANS.name, decoded.bottomStyle)
        assertEquals(ShoeStyle.PLATFORM_SNEAKER.name, decoded.shoeStyle)
        assertEquals(PiercingStyle.EYEBROW_SEPTUM_LIP.name, decoded.piercingStyle)
        assertEquals(NecklaceStyle.CHOKER_CROSS.name, decoded.necklaceStyle)
        assertEquals(RingAccessory.SILVER_RINGS.name, decoded.ringAccessory)
        assertEquals(ref.waistWidth, decoded.waistWidth, 0.001f)
        assertEquals(ref.legLength, decoded.legLength, 0.001f)
    }

    @Test
    fun `all presets and PlayerProfile PlayerPresence round-trip cleanly`() {
        val presets = buildPresetAppearances()
        assertTrue(presets.size >= 3)
        for (preset in presets) {
            val json = preset.appearance.toJsonString()
            val profile = PlayerProfile(
                userId = "u1",
                appearanceJson = json,
                bodyFrame = preset.bodyFrame.name
            )
            val presence = PlayerPresence(
                id = "u1",
                userId = "u1",
                penName = "Test",
                appearanceJson = json,
                genderFrame = preset.bodyFrame.name
            )
            assertEquals(preset.appearance.topStyle, profile.toAppearanceParams().topStyle)
            assertEquals(preset.appearance.piercingStyle, presence.toAppearanceParams().piercingStyle)
            assertEquals(preset.appearance.jawShape, presence.toAppearanceParams().jawShape)
        }
    }

    @Test
    fun `morph clamping enforces safe anatomical limits from corrupted JSON`() {
        val wildJson = """
            {"bodyHeight": 4.2, "waistWidth": 0.1, "hipWidth": 5.0, "noseSize": 9.0, "cheekboneProminence": 0.05}
        """.trimIndent()
        val parsed = appearanceFromJson(wildJson, SimAppearanceParams())
        assertTrue(parsed.bodyHeight in 0.68f..1.16f)
        assertTrue(parsed.waistWidth in 0.78f..1.22f)
        assertTrue(parsed.hipWidth in 0.84f..1.24f)
        assertTrue(parsed.noseSize in 0.80f..1.25f)
        assertTrue(parsed.cheekboneProminence in 0.85f..1.25f)
    }

    @Test
    fun `all procedural sculpted character meshes build valid non-empty triangle buffers`() {
        val lib = MeshLibrary()
        assertTrue(lib.sculptedHead.vertexCount > 500)
        assertTrue(lib.sculptedTorsoFem.vertexCount > 500)
        assertTrue(lib.sculptedTorsoMasc.vertexCount > 500)
        assertTrue(lib.sculptedPelvis.vertexCount > 300)
        assertTrue(lib.anatomicalLimb.vertexCount > 300)
        assertTrue(lib.sculptedHand.vertexCount >= 180)
        assertTrue(lib.sculptedShoe.vertexCount > 200)
        assertTrue(lib.hairCurtainWave.vertexCount > 300)
        assertTrue(lib.wideLegPant.vertexCount > 300)
        assertTrue(lib.openCardigan.vertexCount > 300)
        assertTrue(lib.pleatedSkirt.vertexCount > 300)
        assertEquals(0, lib.sculptedHead.vertexCount % 3)
        assertEquals(0, lib.openCardigan.vertexCount % 3)
        assertEquals(0, lib.sculptedHand.vertexCount % 3)
    }

    @Test
    fun `multi-character saved slots create edit switch and delete while keeping game progress`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, InkDreamsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LocalInkDreamsRepository(db.dao())
            val uid = "multi_char_u1"
            val initialAppearance = buildReferenceFashionIconAppearance()
            val p1 = PlayerProfile(
                id = uid,
                userId = uid,
                fullName = "Defne Demir",
                penName = "Defne",
                gender = GenderIdentity.WOMAN.name,
                bodyFrame = BodyFrame.FEMININE.name,
                money = 7500L,
                reputation = 42,
                appearanceJson = initialAppearance.toJsonString()
            )
            assertTrue(repo.createProfile(p1).isSuccess)
            val slotsAfterCreate = repo.observeSavedCharacters(uid).first()
            assertEquals(1, slotsAfterCreate.size)
            assertTrue(slotsAfterCreate.first().isActive)

            // Update existing active character
            val updatedApp = initialAppearance.copy(topStyle = TopStyle.CROP_TOP.name, outfitColor = "#A83B48")
            val editRes = repo.updateCharacterAppearance(
                uid,
                p1.copy(penName = "Defne V2", appearanceJson = updatedApp.toJsonString())
            )
            assertTrue(editRes.isSuccess)
            assertEquals("Defne V2", repo.observeProfile(uid).first()?.penName)
            assertEquals(7500L, repo.observeProfile(uid).first()?.money)

            // Create a second character slot (masculine)
            val p2App = buildPresetAppearances().first { it.id == "istanbul_gentleman" }.appearance
            val p2 = PlayerProfile(
                id = uid,
                userId = uid,
                fullName = "Kerem Aksoy",
                penName = "Kerem",
                gender = GenderIdentity.MAN.name,
                bodyFrame = BodyFrame.MASCULINE.name,
                appearanceJson = p2App.toJsonString()
            )
            val slot2Res = repo.createNewCharacterSlot(uid, p2, "Kerem Slot")
            assertTrue(slot2Res.isSuccess)
            val twoSlots = repo.observeSavedCharacters(uid).first()
            assertEquals(2, twoSlots.size)
            val activeNow = twoSlots.first { it.isActive }
            assertEquals("Kerem", activeNow.penName)
            // Money & reputation preserved when switching/creating slot
            assertEquals(7500L, repo.observeProfile(uid).first()?.money)
            assertEquals(42, repo.observeProfile(uid).first()?.reputation)

            // Switch back to slot 1
            val firstSlot = twoSlots.first { it.id != activeNow.id }
            assertTrue(repo.switchActiveCharacter(uid, firstSlot.id).isSuccess)
            assertEquals("Defne V2", repo.observeProfile(uid).first()?.penName)

            // Delete slot 2 succeeds; deleting last remaining slot fails safely
            assertTrue(repo.deleteSavedCharacter(uid, activeNow.id).isSuccess)
            assertEquals(1, repo.observeSavedCharacters(uid).first().size)
            assertFalse(repo.deleteSavedCharacter(uid, firstSlot.id).isSuccess)
        } finally {
            db.close()
        }
    }

    @Test
    fun `studio upgrades serialize cleanly and presets plus randomize stay valid`() {
        val base = buildReferenceFashionIconAppearance().copy(
            glassesOn = true,
            glassesStyle = GlassesStyle.CAT_EYE.name,
            glassesColor = "#7C2E35",
            shoeColor = "#F0ECE6",
            bagStyle = BagStyle.CROSSBODY.name,
            bagColor = "#C99A4E",
            hairHighlightColor = "#D6A96E",
            eyebrowColor = "#2C201C",
            lipGloss = true,
            eyelinerOn = true,
            blushOn = true
        )
        val json = base.toJsonString()
        assertTrue("Expected compact appearance JSON <= 2500 chars, was ${json.length}", json.length <= 2500)

        val decoded = appearanceFromJson(json)
        assertEquals(GlassesStyle.CAT_EYE.name, decoded.glassesStyle)
        assertEquals("#7C2E35", decoded.glassesColor)
        assertEquals("#F0ECE6", decoded.shoeColor)
        assertEquals("#C99A4E", decoded.bagColor)
        assertEquals("#D6A96E", decoded.hairHighlightColor)
        assertEquals("#2C201C", decoded.eyebrowColor)
        assertTrue(decoded.lipGloss)
        assertTrue(decoded.eyelinerOn)
        assertTrue(decoded.blushOn)

        for (slot in OutfitPresetSlot.entries) {
            val styled = applyOutfitPreset(base, slot)
            assertTrue(styled.topStyle.isNotBlank())
            assertTrue(styled.bottomStyle.isNotBlank())
            assertTrue(styled.shoeStyle.isNotBlank())
            assertTrue(styled.shoeColor.startsWith("#"))
        }

        val randFem = randomizeAppearance(base, seed = 42)
        assertEquals("NONE", randFem.facialHair)
        assertTrue(randFem.toJsonString().length <= 2500)

        val mascBase = base.copy(genderFrame = BodyFrame.MASCULINE.name)
        val randMasc = randomizeAppearance(mascBase, seed = 99)
        assertTrue(randMasc.facialHair in setOf("NONE", "STUBBLE", "BEARD", "MUSTACHE", "GOATEE"))
        assertTrue(randMasc.toJsonString().length <= 2500)
    }
}
