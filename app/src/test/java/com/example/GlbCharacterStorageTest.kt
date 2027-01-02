package com.example

import com.example.data.model.appearanceFromJson
import com.example.data.model.buildReferenceFashionIconAppearance
import com.example.ui.gl.GlbCharacterStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlbCharacterStorageTest {

    @Test
    fun `valid glb v2 header passes validation and invalid headers fail`() {
        val valid = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(0x46546C67) // "glTF"
            .putInt(2)          // version 2
            .putInt(16)         // length
            .putInt(0)
            .array()
        assertTrue(GlbCharacterStorage.isValidGlbHeader(valid))

        val wrongMagic = "NOT_A_GLB_FILE!!".toByteArray()
        assertFalse(GlbCharacterStorage.isValidGlbHeader(wrongMagic))

        val wrongVersion = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(0x46546C67)
            .putInt(1)
            .putInt(12)
            .array()
        assertFalse(GlbCharacterStorage.isValidGlbHeader(wrongVersion))

        assertFalse(GlbCharacterStorage.isValidGlbHeader(ByteArray(4)))
    }

    @Test
    fun `glb model ref parsing and filename sanitization prevent path traversal`() {
        val assetRef = GlbCharacterStorage.parseGlbModelRef("asset:female_base.glb")
        assertNotNull(assetRef)
        assertTrue(assetRef!!.isBundled)
        assertEquals("female_base.glb", assetRef.fileName)

        val importedRef = GlbCharacterStorage.parseGlbModelRef("imported:my_avatar.glb")
        assertNotNull(importedRef)
        assertFalse(importedRef!!.isBundled)
        assertEquals("my_avatar.glb", importedRef.fileName)

        assertNull(GlbCharacterStorage.parseGlbModelRef("imported:../secret.glb"))
        assertNull(GlbCharacterStorage.parseGlbModelRef("asset:dir/model.glb"))
        assertNull(GlbCharacterStorage.parseGlbModelRef("unknown:file.glb"))

        assertEquals("elif_avatar_2027.glb", GlbCharacterStorage.sanitizeFileName("C:\\tmp\\Elif Avatar 2027.GLB"))
        assertEquals("karakter.glb", GlbCharacterStorage.sanitizeFileName("..."))
    }

    @Test
    fun `glbModelId round-trips inside compact appearanceJson under Firestore limit`() {
        val base = buildReferenceFashionIconAppearance().copy(
            glbModelId = "imported:realistic_woman.glb"
        )
        val json = base.toJsonString()
        assertTrue("Expected compact appearance JSON <= 2500 chars, was ${json.length}", json.length <= 2500)
        val decoded = appearanceFromJson(json)
        assertEquals("imported:realistic_woman.glb", decoded.glbModelId)
    }
}
