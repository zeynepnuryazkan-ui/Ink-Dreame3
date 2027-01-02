package com.example.ui.gl

import android.opengl.GLES20
import com.example.data.model.ActiveBuildingInterior
import com.example.data.model.DistrictVenue
import com.example.data.model.FERRY_DISTRICT_SPOTS
import com.example.data.model.FerryDistrictSpot
import com.example.data.model.FerryRoute
import com.example.data.model.FerrySeatArea
import com.example.data.model.FerrySpotCategory
import com.example.data.model.ForeignDistrictSpot
import com.example.data.model.InteriorKind
import com.example.data.model.InteriorStationKind
import com.example.data.model.ferrySpotsForRoute
import com.example.data.model.foreignSpotsForRoute
import com.example.data.model.FurnitureKind
import com.example.data.model.HOME_GRID_COLS
import com.example.data.model.HOME_GRID_ROWS
import com.example.data.model.HOME_LOT_CENTER_X
import com.example.data.model.HOME_LOT_CENTER_Z
import com.example.data.model.HOME_LOT_DEPTH
import com.example.data.model.HOME_LOT_WIDTH
import com.example.data.model.HOME_TILE_SIZE
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeRoomZone
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.POOL_CENTER_X
import com.example.data.model.POOL_CENTER_Z
import com.example.data.model.POOL_HALF_D
import com.example.data.model.POOL_HALF_W
import com.example.data.model.PlacedFurniture
import com.example.data.model.SpecialDayTheme
import com.example.data.model.StreetCatState
import com.example.data.model.TimeMood
import com.example.data.model.TrainCarArea
import com.example.data.model.VehicleKind
import com.example.data.model.VehicleState
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.WallVisibilityMode
import com.example.data.model.homeGridToWorld
import com.example.data.model.homeRoomZoneAt
import com.example.data.model.wallEdgeWorldCenter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class FurnitureAndCity3DRenderer(
    private val shader: GlShaderProgram,
    private val meshes: MeshLibrary
) {
    private val grassCol = floatArrayOf(0.41f, 0.56f, 0.36f, 1f)
    private val grassDarkCol = floatArrayOf(0.34f, 0.48f, 0.30f, 1f)
    private val roadCol = floatArrayOf(0.20f, 0.22f, 0.25f, 1f)
    private val sidewalkCol = floatArrayOf(0.76f, 0.74f, 0.69f, 1f)
    private val roadLineCol = floatArrayOf(0.95f, 0.80f, 0.28f, 1f)
    private val seaCol = floatArrayOf(0.11f, 0.55f, 0.68f, 1f)
    private val sandCol = floatArrayOf(0.87f, 0.78f, 0.59f, 1f)
    private val mountainCol = floatArrayOf(0.39f, 0.46f, 0.48f, 1f)
    private val woodDark = floatArrayOf(0.36f, 0.23f, 0.14f, 1f)
    private val woodLight = floatArrayOf(0.62f, 0.44f, 0.28f, 1f)
    private val glassTint = floatArrayOf(0.62f, 0.86f, 0.94f, 0.46f)
    private val metalCol = floatArrayOf(0.72f, 0.75f, 0.79f, 1f)
    private val whiteMat = floatArrayOf(0.96f, 0.95f, 0.92f, 1f)
    private val blackMat = floatArrayOf(0.13f, 0.14f, 0.17f, 1f)
    private val goldMat = floatArrayOf(0.86f, 0.68f, 0.30f, 1f)
    private val greenPlant = floatArrayOf(0.22f, 0.52f, 0.30f, 1f)
    private val trunkCol = floatArrayOf(0.45f, 0.30f, 0.18f, 1f)
    private val selGreen = floatArrayOf(0.34f, 0.90f, 0.38f, 0.45f)

    fun drawEnvironment(
        vpMatrix: FloatArray,
        vehicles: List<VehicleState>,
        cats: List<StreetCatState>,
        timeSec: Float,
        specialDay: SpecialDayTheme = SpecialDayTheme.NONE,
        activeFerrySeatArea: FerrySeatArea = FerrySeatArea.OPEN_DECK,
        ferryTeaSimitServed: Boolean = false,
        activeTrainCarArea: TrainCarArea = TrainCarArea.COMPARTMENT,
        trainDiningServed: Boolean = false,
        activeForeignRoute: InternationalTrainRoute? = null,
        showForeignPlaza: Boolean = false
    ) {
        // Expansive Istanbul peninsula ground terrain (ends cleanly at beach shoreline z = 21.5)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.30f, -19.5f, sx = 158f, sy = 0.5f, sz = 82f),
            grassCol, specular = 0.02f
        )

        // Distant coastal hills along north horizon (Bosphorus ridge)
        val hills = arrayOf(
            floatArrayOf(-48f, 6.0f, -56f, 40f, 14f, 20f),
            floatArrayOf(-8f, 8.5f, -60f, 52f, 19f, 22f),
            floatArrayOf(38f, 6.5f, -56f, 44f, 15f, 20f)
        )
        for (h in hills) {
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(h[0], h[1] - 3f, h[2], sx = h[3], sy = h[4], sz = h[5]),
                mountainCol, specular = 0.03f
            )
        }

        // Golden beach & Marmara sea south of coastal venues (+Z > 20.5)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.14f, 22.8f, sx = 160f, sy = 0.25f, sz = 4.6f),
            sandCol, specular = 0.04f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.35f, 50f, sx = 190f, sy = 0.4f, sz = 52f),
            seaCol, specular = 0.65f
        )

        // Expanded multi-district Istanbul road network
        // 1. Moda–Kadıköy Sahil Caddesi (z = 10.6)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, 10.6f, sx = 128f, sy = 0.08f, sz = 4.6f),
            roadCol, specular = 0.12f
        )
        // 2. Cağaloğlu–Babıâli–Karaköy Bulvarı (z = -10.8)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -10.8f, sx = 128f, sy = 0.08f, sz = 4.2f),
            roadCol, specular = 0.12f
        )
        // 3. İstiklal / Pera – Boğaz Üst Bulvarı (z = -24.5)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -24.5f, sx = 128f, sy = 0.08f, sz = 4.0f),
            roadCol, specular = 0.12f
        )
        // Cross avenues linking all districts north-south (strictly outside home lot & buildings, ending at Sahil Caddesi z=12.9)
        for (ax in floatArrayOf(-45.5f, -11.4f, 11.4f, 35.8f)) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(ax, -0.02f, -10.8f, sx = 3.8f, sy = 0.08f, sz = 47.4f),
                roadCol, specular = 0.12f
            )
        }

        // Sidewalks around home lot & districts
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.01f, 8.0f, sx = 22f, sy = 0.09f, sz = 1.4f),
            sidewalkCol, specular = 0.05f
        )
        // Tramway steel tracks along Moda Sahil Caddesi (z = 10.6)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.022f, 11.45f, sx = 124f, sy = 0.02f, sz = 0.08f),
            metalCol, specular = 0.6f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.022f, 11.95f, sx = 124f, sy = 0.02f, sz = 0.08f),
            metalCol, specular = 0.6f
        )

        // Dashed center stripes along main front street & Pera avenue
        for (i in -11..11) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(i * 5.0f, 0.025f, 10.0f, sx = 2.0f, sy = 0.02f, sz = 0.16f),
                roadLineCol, specular = 0.1f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(i * 5.0f, 0.025f, -24.5f, sx = 2.0f, sy = 0.02f, sz = 0.16f),
                roadLineCol, specular = 0.1f
            )
        }

        // International Express Railway tracks & timber sleepers along z = -37.8 (Haydarpaşa / Sirkeci Corridor)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -37.8f, sx = 148f, sy = 0.08f, sz = 3.2f),
            floatArrayOf(0.32f, 0.29f, 0.26f, 1f), specular = 0.06f
        )
        for (rx in -66..66 step 2) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(rx.toFloat(), 0.025f, -37.8f, sx = 0.32f, sy = 0.05f, sz = 2.0f),
                woodDark, specular = 0.08f
            )
        }
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.06f, -37.15f, sx = 148f, sy = 0.06f, sz = 0.12f),
            metalCol, specular = 0.72f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.06f, -38.45f, sx = 148f, sy = 0.06f, sz = 0.12f),
            metalCol, specular = 0.72f
        )

        // Iconic Galata Tower landmark in the Beyoğlu / Karaköy skyline
        drawGalataTower(vpMatrix, -12.5f, -34.0f, timeSec)

        // District 3D Buildings, Tea Garden, Bookstore, Publishing Houses & Haydarpaşa Terminal
        for (venue in DistrictVenue.entries) {
            drawVenueBuilding(vpMatrix, venue, timeSec)
        }

        // Foreign Arrival Station Plaza & International Skyline (Sofia/Bucharest, Vienna/Budapest, Paris/Milan, Tbilisi/Baku)
        if (showForeignPlaza && activeForeignRoute != null) {
            drawForeignArrivalZone(vpMatrix, activeForeignRoute, timeSec)
        }

        // Neighborhood Palm, Plane & Park Trees across Istanbul (kept clear of roads & buildings)
        val treeSpots = arrayOf(
            -8.8f to 7.6f, 8.8f to 7.6f, -14.8f to 7.8f, 14.8f to 7.8f,
            -23.6f to 16.5f, -13.6f to 17.5f, 13.6f to 17.5f, -23.0f to -13.5f,
            23.4f to -13.5f, -6.8f to -8.0f, 6.8f to -8.0f, -35.5f to 16.8f,
            34.8f to 16.8f, -14.5f to -28.0f, 12.0f to -28.5f, -34.5f to -28.5f,
            34.5f to -28.5f, -49.2f to -13.0f, 48.0f to -13.5f
        )
        for ((idx, pos) in treeSpots.withIndex()) {
            drawTree(vpMatrix, pos.first, pos.second, isPalm = idx % 3 == 0, sway = sin(timeSec * 1.3f + idx) * 2.2f)
        }

        // Opposite shore piers & coastal skyline (Karaköy, Beşiktaş, Üsküdar, Eminönü, Adalar) across Marmara Sea
        drawOppositeShore(vpMatrix, timeSec)

        // Animated 3D Cars, Taxis, Historic Tram, Bosphorus Ferries & International Express Train
        for (v in vehicles) {
            drawVehicle3D(vpMatrix, v, timeSec, activeFerrySeatArea, ferryTeaSimitServed, activeTrainCarArea, trainDiningServed)
        }

        // Circling Marmara seagulls around the pier & ferries
        val leadFerry = vehicles.firstOrNull { it.kind == VehicleKind.FERRY && it.isPlayerControlled }
            ?: vehicles.firstOrNull { it.kind == VehicleKind.FERRY }
        val gullCenterX = leadFerry?.x ?: 0f
        val gullCenterZ = leadFerry?.z ?: 34f
        drawSeagulls(vpMatrix, gullCenterX, gullCenterZ, timeSec)

        // Animated 3D Istanbul Street Cats
        for (cat in cats) {
            drawStreetCat(vpMatrix, cat, timeSec)
        }

        // Special Day & Holiday 3D Decorations (no New Year/Christmas visuals)
        if (specialDay != SpecialDayTheme.NONE) {
            drawSpecialDayDecorations(vpMatrix, specialDay, timeSec)
        }
    }

    private fun drawSpecialDayDecorations(
        vpMatrix: FloatArray,
        day: SpecialDayTheme,
        timeSec: Float
    ) {
        val flagRed = floatArrayOf(0.84f, 0.11f, 0.16f, 1f)
        val warmGold = floatArrayOf(0.96f, 0.78f, 0.34f, 1f)
        val emeraldGlow = floatArrayOf(0.22f, 0.68f, 0.50f, 1f)
        val roseGlow = floatArrayOf(0.92f, 0.42f, 0.58f, 1f)
        val coralGlow = floatArrayOf(0.94f, 0.48f, 0.32f, 1f)
        val tealGlow = floatArrayOf(0.24f, 0.74f, 0.78f, 1f)
        val poleMat = floatArrayOf(0.82f, 0.68f, 0.32f, 1f)

        val polePositions = arrayOf(
            -7.6f to 8.1f,
            7.6f to 8.1f,
            -14.0f to 8.2f,
            14.0f to 8.2f,
            -4.2f to 13.4f,
            4.2f to 13.4f,
            -11.0f to -8.0f,
            11.0f to -8.0f
        )

        // Flag poles / lantern posts around Moda sidewalk & pier entrance
        for ((idx, pos) in polePositions.withIndex()) {
            val px = pos.first
            val pz = pos.second
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(px, 2.2f, pz, sx = 0.10f, sy = 4.4f, sz = 0.10f),
                poleMat, specular = 0.65f
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(px, 4.45f, pz, sx = 0.18f, sy = 0.18f, sz = 0.18f),
                goldMat, specular = 0.85f, emission = 0.25f
            )

            if (day.isNationalHoliday) {
                // Gently waving Turkish-style red banner with crisp white crescent/star accent
                val wave = sin(timeSec * 3.1f + idx * 0.9f) * 9f
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(px + 0.68f, 3.85f, pz, rotYDeg = wave, sx = 1.24f, sy = 0.82f, sz = 0.04f),
                    flagRed, specular = 0.08f
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(px + 0.56f, 3.85f, pz + 0.03f, rotYDeg = wave, sx = 0.30f, sy = 0.30f, sz = 0.03f),
                    whiteMat, specular = 0.1f, emission = 0.08f
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(px + 0.64f, 3.85f, pz + 0.045f, rotYDeg = wave, sx = 0.23f, sy = 0.23f, sz = 0.03f),
                    flagRed, specular = 0.08f
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(px + 0.84f, 3.85f, pz + 0.035f, rotYDeg = wave, sx = 0.11f, sy = 0.11f, sz = 0.03f),
                    whiteMat, specular = 0.1f, emission = 0.12f
                )
            } else {
                // Warm festive hanging lantern on each pole
                val lanternCol = when {
                    day == SpecialDayTheme.RAMADAN_EID -> if (idx % 2 == 0) warmGold else floatArrayOf(0.95f, 0.58f, 0.24f, 1f)
                    day == SpecialDayTheme.SACRIFICE_EID -> if (idx % 2 == 0) emeraldGlow else warmGold
                    day.isRomanticDay -> if (idx % 2 == 0) roseGlow else warmGold
                    else -> when (idx % 4) {
                        0 -> coralGlow
                        1 -> tealGlow
                        2 -> warmGold
                        else -> roseGlow
                    }
                }
                val glow = 0.48f + sin(timeSec * 2.4f + idx) * 0.16f
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(px + 0.25f, 3.85f, pz, sx = 0.36f, sy = 0.44f, sz = 0.36f),
                    lanternCol, specular = 0.2f, emission = glow
                )
            }
        }

        // Overhead lantern & bunting arches spanning the home lot frontage and Moda street
        val archSpecs = arrayOf(
            floatArrayOf(-7.6f, 8.1f, 7.6f, 8.1f, 4.15f),
            floatArrayOf(-4.2f, 13.4f, 4.2f, 13.4f, 4.10f)
        )
        for ((aIdx, arch) in archSpecs.withIndex()) {
            val x1 = arch[0]; val z1 = arch[1]; val x2 = arch[2]; val z2 = arch[3]; val baseY = arch[4]
            val steps = 11
            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val lx = x1 + (x2 - x1) * t
                val lz = z1 + (z2 - z1) * t
                val sag = sin(t * PI.toFloat()) * 0.65f
                val ly = baseY - sag + sin(timeSec * 1.8f + i + aIdx) * 0.03f
                val bulbCol = when {
                    day.isNationalHoliday -> if (i % 2 == 0) flagRed else whiteMat
                    day == SpecialDayTheme.RAMADAN_EID -> if (i % 2 == 0) warmGold else floatArrayOf(0.98f, 0.72f, 0.30f, 1f)
                    day == SpecialDayTheme.SACRIFICE_EID -> if (i % 2 == 0) emeraldGlow else warmGold
                    day.isRomanticDay -> if (i % 2 == 0) roseGlow else warmGold
                    else -> when (i % 4) {
                        0 -> coralGlow
                        1 -> warmGold
                        2 -> tealGlow
                        else -> whiteMat
                    }
                }
                val glow = if (day.isNationalHoliday && i % 2 == 0) 0.25f else 0.55f
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(lx, ly, lz, sx = 0.24f, sy = 0.24f, sz = 0.24f),
                    bulbCol, specular = 0.2f, emission = glow
                )
            }
        }

        // Decorative glowing crescent lamp over Moda frontage during Ramazan & Kurban Eid
        if (day.isReligiousEid) {
            val pulse = 0.6f + sin(timeSec * 2.2f) * 0.18f
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(0f, 5.15f, 8.1f, sx = 0.92f, sy = 0.92f, sz = 0.14f),
                warmGold, specular = 0.6f, emission = pulse
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(0.24f, 5.20f, 8.18f, sx = 0.72f, sy = 0.72f, sz = 0.14f),
                floatArrayOf(0.14f, 0.20f, 0.30f, 1f), specular = 0.1f
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(0.66f, 5.25f, 8.1f, sx = 0.22f, sy = 0.22f, sz = 0.14f),
                warmGold, specular = 0.7f, emission = pulse
            )
        }

        // Soft floating rose-gold orbs over Marmara Sea on Valentine's / Anniversary
        if (day.isRomanticDay) {
            for (i in 0 until 10) {
                val cycle = (timeSec * 0.22f + i * 0.11f) % 1f
                val ox = -14f + i * 3.1f + sin(timeSec + i) * 0.6f
                val oy = 1.6f + cycle * 9.5f
                val oz = 24f + (i % 3) * 3.2f
                val col = if (i % 2 == 0) roseGlow else warmGold
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(ox, oy, oz, sx = 0.34f, sy = 0.34f, sz = 0.34f),
                    col, specular = 0.2f, emission = 0.65f
                )
            }
        }

        // Expanding celebratory firework bursts over Galata & Marmara skyline on national holidays
        if (day.hasFireworks) {
            val centers = arrayOf(
                floatArrayOf(-12f, 17f, -26f),
                floatArrayOf(11f, 19f, -24f),
                floatArrayOf(0f, 18f, 34f)
            )
            for ((bIdx, c) in centers.withIndex()) {
                val phase = (timeSec * 0.45f + bIdx * 0.33f) % 1f
                val radius = 0.6f + phase * 4.2f
                val sparkSize = (1f - phase * 0.75f) * 0.42f
                val sparkCol = when (bIdx % 3) {
                    0 -> flagRed
                    1 -> whiteMat
                    else -> warmGold
                }
                for (s in 0 until 8) {
                    val ang = s * (PI.toFloat() * 2f / 8f)
                    val sx = c[0] + cos(ang) * radius
                    val sy = c[1] + sin(ang) * radius * 0.85f
                    val sz = c[2] + sin(ang + bIdx) * 0.8f
                    shader.drawMesh(
                        meshes.sphere, vpMatrix,
                        shader.buildModelMatrix(sx, sy, sz, sx = sparkSize, sy = sparkSize, sz = sparkSize),
                        sparkCol, specular = 0.2f, emission = 0.9f
                    )
                }
            }
        }
    }

    private fun drawOppositeShore(vpMatrix: FloatArray, timeSec: Float) {
        val stoneCol = floatArrayOf(0.74f, 0.70f, 0.63f, 1f)
        val stoneDark = floatArrayOf(0.48f, 0.45f, 0.40f, 1f)
        val mosqueDomeCol = floatArrayOf(0.45f, 0.52f, 0.55f, 1f)
        val ottomanBrick = floatArrayOf(0.70f, 0.32f, 0.24f, 1f)
        val pineGreen = floatArrayOf(0.18f, 0.42f, 0.22f, 1f)
        val roofTerracotta = floatArrayOf(0.78f, 0.35f, 0.22f, 1f)
        val warmLamp = floatArrayOf(1.0f, 0.88f, 0.58f, 1f)

        val cafeAwningCol = floatArrayOf(0.76f, 0.28f, 0.22f, 1f)
        val pubSignCol = floatArrayOf(0.16f, 0.24f, 0.34f, 1f)

        // 1. Distant opposite European & Asian mainland shore strip (expanded inland to z = 87 for Karaköy & Galata)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.1f, 73f, sx = 175f, sy = 0.6f, sz = 28f),
            grassDarkCol, specular = 0.03f
        )

        // 2. Karaköy & Galata (-28..-0.2, 58.5..83.8) — Expanded 2-street walkable district!
        drawExpandedKarakoyDistrict(vpMatrix, timeSec, warmLamp, stoneCol, stoneDark, pubSignCol)

        // 3. Beşiktaş Pier (18, 59.5) — Walkable Dolmabahçe Plaza, Clock Tower, Marmara Prestige & Bakkal
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(21f, 0.02f, 65.5f, sx = 24f, sy = 0.32f, sz = 13f), sidewalkCol, specular = 0.08f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(18f, 0.25f, 59.5f, sx = 7.4f, sy = 0.4f, sz = 6.2f), woodDark, specular = 0.1f)
        // Çınaraltı Sahil Kafesi (12.8, 66.0)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(12.8f, 1.8f, 66.2f, sx = 4.6f, sy = 3.4f, sz = 4.2f), floatArrayOf(0.94f, 0.90f, 0.82f, 1f), specular = 0.14f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(12.8f, 2.2f, 63.6f, sx = 4.2f, sy = 0.16f, sz = 1.4f), floatArrayOf(0.18f, 0.44f, 0.52f, 1f), specular = 0.2f)
        // Dolmabahçe Clock Tower & Arch centerpiece (18f, 68.5f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(18f, 3.8f, 68.8f, sx = 2.6f, sy = 7.6f, sz = 2.6f), whiteMat, specular = 0.24f)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(18f, 8.2f, 68.8f, sx = 2.4f, sy = 1.8f, sz = 2.4f), goldMat, specular = 0.7f)
        // Marmara Prestige Pavilion (23.4, 66.0)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(23.4f, 2.4f, 66.2f, sx = 5.0f, sy = 4.6f, sz = 4.4f), floatArrayOf(0.76f, 0.82f, 0.86f, 1f), specular = 0.18f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(23.4f, 4.9f, 66.2f, sx = 5.4f, sy = 0.5f, sz = 4.8f), pubSignCol, specular = 0.28f)

        // 4. Üsküdar & Salacak Pier (4, 58.5) — Walkable Salacak Promenade, Kız Kulesi Jetty, Dergâh & Bakkal
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.6f, 0.02f, 65.5f, sx = 22.8f, sy = 0.32f, sz = 13f), sidewalkCol, specular = 0.08f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(4f, 0.25f, 58.5f, sx = 6.8f, sy = 0.4f, sz = 5.8f), woodDark, specular = 0.1f)
        // Walkable wooden Kız Kulesi Viewing Jetty extending from Salacak shore toward Kız Kulesi islet!
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(5.6f, 0.20f, 53.5f, sx = 3.2f, sy = 0.32f, sz = 9.2f), woodLight, specular = 0.14f)
        // Salacak Sahil Çay Bahçesi (-1.2, 64.5)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.2f, 1.8f, 65.5f, sx = 4.6f, sy = 3.2f, sz = 4.0f), whiteMat, specular = 0.16f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.2f, 2.2f, 63.0f, sx = 4.4f, sy = 0.18f, sz = 1.6f), cafeAwningCol, specular = 0.2f)
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-1.2f, 0.45f, 62.6f, sx = 0.78f, sy = 0.75f, sz = 0.78f), whiteMat)
        // Dergâh & Şehir Monografileri Pavilion (9.6, 65.5)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(9.6f, 2.0f, 65.5f, sx = 5.2f, sy = 3.8f, sz = 4.2f), whiteMat, specular = 0.18f)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(9.6f, 4.3f, 65.5f, sx = 5.0f, sy = 1.3f, sz = 4.0f), floatArrayOf(0.25f, 0.52f, 0.44f, 1f), specular = 0.2f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(9.6f, 3.2f, 63.3f, sx = 3.8f, sy = 0.38f, sz = 0.2f), goldMat, specular = 0.8f, emission = 0.28f)

        // 5. Iconic 3D Kız Kulesi (Maiden's Tower) out in the Bosphorus waves (x = 6.0, z = 46.5)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(6f, 0.16f, 46.5f, sx = 4.8f, sy = 0.38f, sz = 4.8f), stoneDark, specular = 0.08f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(6f, 0.65f, 46.5f, sx = 3.8f, sy = 0.80f, sz = 3.8f), stoneCol, specular = 0.12f)
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(6f, 1.85f, 46.5f, sx = 1.4f, sy = 1.8f, sz = 1.4f), whiteMat, specular = 0.25f)
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(6f, 2.76f, 46.5f, sx = 1.74f, sy = 0.14f, sz = 1.74f), stoneCol, specular = 0.3f)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(6f, 3.42f, 46.5f, sx = 1.35f, sy = 1.35f, sz = 1.35f), floatArrayOf(0.35f, 0.42f, 0.46f, 1f), specular = 0.35f)
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(6f, 4.18f, 46.5f, sx = 0.10f, sy = 0.45f, sz = 0.10f), goldMat, specular = 0.8f)
        val kizKulesiPulse = 0.55f + abs(sin(timeSec * 2.2f)) * 0.45f
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(6f, 2.98f, 46.5f, sx = 0.44f, sy = 0.44f, sz = 0.44f), warmLamp, specular = 0.8f, emission = kizKulesiPulse)

        // 6. Eminönü & Sirkeci Pier (-32, 59.5) — Walkable Tarihi Yarımada, Babıâli & Çarşı Bakkalı
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-34.8f, 0.02f, 65.5f, sx = 25.6f, sy = 0.32f, sz = 14f), sidewalkCol, specular = 0.08f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-32f, 0.25f, 59.5f, sx = 7.6f, sy = 0.4f, sz = 6.2f), woodDark, specular = 0.1f)
        // Mısır Çarşısı Café & Spice Arcade (-38.2, 64.5)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-38.2f, 1.9f, 65.5f, sx = 5.2f, sy = 3.6f, sz = 4.4f), ottomanBrick, specular = 0.15f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-38.2f, 2.2f, 62.8f, sx = 4.6f, sy = 0.18f, sz = 1.6f), goldMat, specular = 0.3f)
        // Babıâli Çınar Yayınları (-25.8, 64.5)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-25.8f, 2.1f, 65.5f, sx = 5.4f, sy = 4.0f, sz = 4.4f), floatArrayOf(0.93f, 0.89f, 0.82f, 1f), specular = 0.16f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-25.8f, 4.3f, 65.5f, sx = 5.8f, sy = 0.5f, sz = 4.8f), ottomanBrick, specular = 0.2f)
        // Sirkeci Historic Terminal & Monumental Mosque skyline (-32, 68.5)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-32f, 2.1f, 68.5f, sx = 7.2f, sy = 3.4f, sz = 4.4f), ottomanBrick, specular = 0.15f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-32f, 2.4f, 66.2f, sx = 4.2f, sy = 2.4f, sz = 0.2f), whiteMat, specular = 0.2f)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(-32f, 4.05f, 68.5f, sx = 6.4f, sy = 1.2f, sz = 3.8f), floatArrayOf(0.24f, 0.48f, 0.36f, 1f), specular = 0.25f)
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(-32f, 4.8f, 72.5f, sx = 5.2f, sy = 4.2f, sz = 5.2f), mosqueDomeCol, specular = 0.3f)
        for (mx in floatArrayOf(-35.8f, -28.2f)) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(mx, 4.6f, 72.5f, sx = 0.38f, sy = 9.2f, sz = 0.38f), stoneCol, specular = 0.2f)
            shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(mx, 9.4f, 72.5f, sx = 0.44f, sy = 1.4f, sz = 0.44f), mosqueDomeCol, specular = 0.35f)
        }

        // 7. Prens Adaları (Büyükada & Heybeliada) (38, 44.5) — Walkable Island Promenade, Mansion, Ada Esintisi & Bakkal
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(40.2f, 0.08f, 49.0f, sx = 23.4f, sy = 0.40f, sz = 14.0f), sandCol, specular = 0.05f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(40.2f, 0.14f, 48.0f, sx = 18.8f, sy = 0.32f, sz = 9.0f), sidewalkCol, specular = 0.06f)
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(40f, 1.8f, 54.0f, sx = 13.0f, sy = 3.8f, sz = 7.5f), pineGreen, specular = 0.02f)
        // Ada Sahil Kafesi (32.8, 48.2)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(32.8f, 1.6f, 49.0f, sx = 4.2f, sy = 2.8f, sz = 3.8f), whiteMat, specular = 0.2f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(32.8f, 2.0f, 46.8f, sx = 4.0f, sy = 0.16f, sz = 1.4f), floatArrayOf(0.22f, 0.56f, 0.64f, 1f), specular = 0.2f)
        // Victorian white wooden island mansion centerpiece (38.0, 51.2)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(38.0f, 2.0f, 51.2f, sx = 4.6f, sy = 2.8f, sz = 3.4f), whiteMat, specular = 0.3f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(38.0f, 3.65f, 51.2f, sx = 5.0f, sy = 0.75f, sz = 3.8f), roofTerracotta, specular = 0.2f)
        // Ada Esintisi Yayınları kiosk (43.2, 48.6)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(43.2f, 1.8f, 49.0f, sx = 4.4f, sy = 3.2f, sz = 3.8f), floatArrayOf(0.95f, 0.92f, 0.85f, 1f), specular = 0.22f)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(43.2f, 3.8f, 49.0f, sx = 4.2f, sy = 1.1f, sz = 3.6f), floatArrayOf(0.28f, 0.55f, 0.65f, 1f), specular = 0.3f)
        // Büyükada wooden pier jetty & clock pavilion
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(38f, 0.25f, 43.5f, sx = 5.4f, sy = 0.4f, sz = 4.6f), woodLight, specular = 0.12f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(38f, 1.6f, 46.2f, sx = 3.8f, sy = 2.4f, sz = 2.2f), floatArrayOf(0.96f, 0.92f, 0.84f, 1f), specular = 0.2f)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(38f, 3.0f, 46.2f, sx = 3.4f, sy = 1.1f, sz = 2.0f), floatArrayOf(0.28f, 0.55f, 0.65f, 1f), specular = 0.35f)

        // Render every opposite-shore GROCERY (Bakkal) shop from FERRY_DISTRICT_SPOTS
        for (spot in FERRY_DISTRICT_SPOTS) {
            if (spot.route != FerryRoute.KARAKOY && spot.category == FerrySpotCategory.GROCERY) {
                drawKarakoyVenue3D(vpMatrix, spot, stoneCol, stoneDark, pubSignCol, floatArrayOf(0.64f, 0.82f, 0.90f, 0.85f), warmLamp, timeSec)
            }
        }

        // 8. Coastal white breakwater lighthouse (shifted seaward so Karaköy promenade is unobstructed)
        shader.drawMesh(
            meshes.cylinder, vpMatrix,
            shader.buildModelMatrix(-2.2f, 0.35f, 53.5f, sx = 3.2f, sy = 0.7f, sz = 3.2f),
            stoneDark, specular = 0.06f
        )
        shader.drawMesh(
            meshes.cylinder, vpMatrix,
            shader.buildModelMatrix(-2.2f, 3.6f, 53.5f, sx = 1.4f, sy = 6.2f, sz = 1.4f),
            whiteMat, specular = 0.2f
        )
        val beaconPulse = 0.45f + abs(sin(timeSec * 1.8f)) * 0.5f
        shader.drawMesh(
            meshes.sphere, vpMatrix,
            shader.buildModelMatrix(-2.2f, 7.1f, 53.5f, sx = 0.85f, sy = 0.85f, sz = 0.85f),
            roadLineCol, specular = 0.8f, emission = beaconPulse
        )
    }

    private fun drawExpandedKarakoyDistrict(
        vpMatrix: FloatArray,
        timeSec: Float,
        warmLamp: FloatArray,
        stoneCol: FloatArray,
        stoneDark: FloatArray,
        pubSignCol: FloatArray
    ) {
        val cobbleBase = floatArrayOf(0.71f, 0.68f, 0.62f, 1f)
        val cobbleAlt = floatArrayOf(0.62f, 0.59f, 0.54f, 1f)
        val lampPost = floatArrayOf(0.18f, 0.20f, 0.23f, 1f)
        val accentGlass = floatArrayOf(0.64f, 0.82f, 0.90f, 0.85f)

        // Expanded Karaköy walkable cobblestone ground (-28.5..0.5, z = 59.0..84.8)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-14.0f, 0.02f, 71.8f, sx = 29.0f, sy = 0.30f, sz = 25.8f), sidewalkCol, specular = 0.06f)
        // Lower waterfront promenade strip
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-14.0f, 0.05f, 61.5f, sx = 28.0f, sy = 0.30f, sz = 4.6f), cobbleBase, specular = 0.08f)
        // Central north-south avenue from pier up toward Kamondo & Galata
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-14.0f, 0.06f, 71.2f, sx = 6.2f, sy = 0.30f, sz = 18.8f), cobbleAlt, specular = 0.07f)
        // Upper Galata Boulevard spanning Baklavacı -> Gallery -> Galata -> Sahaf -> Plakçı
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-14.0f, 0.05f, 73.2f, sx = 27.6f, sy = 0.30f, sz = 4.4f), cobbleBase, specular = 0.08f)
        // Ferry wooden pier deck
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-14.0f, 0.25f, 59.5f, sx = 7.6f, sy = 0.4f, sz = 6.2f), woodDark, specular = 0.1f)

        // Street lamp posts along waterfront promenade & upper boulevard
        val lamps = listOf(
            -24.0f to 60.4f, -17.2f to 60.4f, -10.8f to 60.4f, -4.0f to 60.4f,
            -22.5f to 73.8f, -16.8f to 73.8f, -11.2f to 73.8f, -5.5f to 73.8f
        )
        for ((lx, lz) in lamps) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(lx, 1.45f, lz, sx = 0.10f, sy = 2.7f, sz = 0.10f), lampPost, specular = 0.4f)
            val glow = 0.45f + abs(sin(timeSec * 1.4f + lx)) * 0.25f
            shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(lx, 2.88f, lz, sx = 0.28f, sy = 0.28f, sz = 0.28f), warmLamp, specular = 0.7f, emission = glow)
        }

        // Plane trees on plaza edges (kept clear of door lanes and corner bakkal!)
        drawTree(vpMatrix, -25.8f, 70.0f, isPalm = false, sway = sin(timeSec * 1.1f) * 1.8f)
        drawTree(vpMatrix, -2.4f, 70.0f, isPalm = true, sway = sin(timeSec * 1.2f + 1.4f) * 2.0f)
        drawTree(vpMatrix, -16.8f, 80.5f, isPalm = false, sway = sin(timeSec * 1.0f + 2.2f) * 1.6f)
        drawTree(vpMatrix, -11.2f, 80.5f, isPalm = false, sway = sin(timeSec * 1.0f + 3.0f) * 1.6f)

        // Render every Karaköy venue from the single source of truth FERRY_DISTRICT_SPOTS
        for (spot in ferrySpotsForRoute(FerryRoute.KARAKOY)) {
            drawKarakoyVenue3D(vpMatrix, spot, stoneCol, stoneDark, pubSignCol, accentGlass, warmLamp, timeSec)
        }
    }

    private fun drawKarakoyVenue3D(
        vpMatrix: FloatArray,
        spot: FerryDistrictSpot,
        stoneCol: FloatArray,
        stoneDark: FloatArray,
        pubSignCol: FloatArray,
        glassCol: FloatArray,
        warmLamp: FloatArray,
        timeSec: Float
    ) {
        val wallCol = parseGlHex(spot.wallHex, whiteMat)
        val roofCol = parseGlHex(spot.roofHex, pubSignCol)
        val awningCol = spot.awningHex?.let { parseGlHex(it, goldMat) }

        when (spot.category) {
            FerrySpotCategory.STEPS -> {
                // Iconic walkable Kamondo Steps (low curved stepped terraces + ornate brass side rails)
                for (i in 0 until 5) {
                    val szPos = spot.z - 1.5f + i * 0.72f
                    val sy = 0.08f + i * 0.03f
                    val curveX = sin(i * 0.8f) * 0.22f
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(spot.x + curveX, sy * 0.5f + 0.06f, szPos, sx = spot.width - i * 0.08f, sy = sy, sz = 0.66f),
                        if (i % 2 == 0) stoneCol else wallCol, specular = 0.14f
                    )
                }
                for (side in floatArrayOf(-1f, 1f)) {
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(spot.x + side * (spot.width * 0.5f + 0.06f), 0.52f, spot.z, sx = 0.16f, sy = 0.62f, sz = spot.depth),
                        stoneDark, specular = 0.18f
                    )
                }
            }

            FerrySpotCategory.LANDMARK -> {
                // Iconic Galata Kulesi Terası (cylindrical stone tower + balcony + conical roof + lantern beacon)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(spot.x, 0.35f, spot.z, sx = 3.9f, sy = 0.65f, sz = 3.9f), stoneDark, specular = 0.12f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(spot.x, 3.6f, spot.z, sx = 2.6f, sy = 6.5f, sz = 2.6f), wallCol, specular = 0.18f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(spot.x, 6.9f, spot.z, sx = 3.1f, sy = 0.24f, sz = 3.1f), stoneDark, specular = 0.28f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(spot.x, 8.3f, spot.z, sx = 2.7f, sy = 2.8f, sz = 2.7f), roofCol, specular = 0.36f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(spot.x, 9.9f, spot.z, sx = 0.14f, sy = 0.8f, sz = 0.14f), goldMat, specular = 0.8f)
                val pulse = 0.5f + abs(sin(timeSec * 1.9f)) * 0.4f
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(spot.x, 7.3f, spot.z, sx = 0.46f, sy = 0.46f, sz = 0.46f), warmLamp, specular = 0.8f, emission = pulse)
            }

            else -> {
                // Grounded stone plinth collar
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, 0.14f, spot.z, sx = spot.width + 0.18f, sy = 0.22f, sz = spot.depth + 0.18f),
                    stoneDark, specular = 0.12f
                )
                // Building main block
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, spot.height * 0.5f + 0.08f, spot.z, sx = spot.width, sy = spot.height, sz = spot.depth),
                    wallCol, specular = 0.15f
                )
                // Roof parapet / cornice
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, spot.height + 0.28f, spot.z, sx = spot.width + 0.32f, sy = 0.44f, sz = spot.depth + 0.32f),
                    roofCol, specular = 0.22f
                )
                // Front facade faces -Z (toward the waterfront / upper boulevard)
                val frontZ = spot.z - spot.depth * 0.5f - 0.04f
                // Door surround frame + glass-panel wooden door
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, 1.08f, frontZ, sx = 1.24f, sy = 2.02f, sz = 0.14f),
                    stoneDark, specular = 0.16f
                )
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, 1.05f, frontZ - 0.03f, sx = 1.02f, sy = 1.88f, sz = 0.12f),
                    woodDark, specular = 0.26f
                )
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, 1.38f, frontZ - 0.05f, sx = 0.62f, sy = 0.85f, sz = 0.10f),
                    warmLamp, specular = 0.72f, emission = 0.26f
                )
                for (side in floatArrayOf(-1f, 1f)) {
                    val wx = spot.x + side * (spot.width * 0.29f)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.55f, frontZ, sx = 1.06f, sy = 1.28f, sz = 0.10f),
                        woodDark, specular = 0.18f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.55f, frontZ - 0.03f, sx = 0.90f, sy = 1.12f, sz = 0.10f),
                        glassCol, specular = 0.75f, emission = 0.24f
                    )
                    // Window sill & flower planter box
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.84f, frontZ - 0.18f, sx = 0.94f, sy = 0.18f, sz = 0.24f),
                        woodLight, specular = 0.12f
                    )
                    shader.drawMesh(
                        meshes.sphere, vpMatrix,
                        shader.buildModelMatrix(wx - 0.22f, 0.98f, frontZ - 0.18f, sx = 0.20f, sy = 0.14f, sz = 0.20f),
                        greenPlant, specular = 0.12f
                    )
                    shader.drawMesh(
                        meshes.sphere, vpMatrix,
                        shader.buildModelMatrix(wx + 0.18f, 0.99f, frontZ - 0.18f, sx = 0.18f, sy = 0.14f, sz = 0.18f),
                        floatArrayOf(0.88f, 0.34f, 0.36f, 1f), specular = 0.18f
                    )
                }
                // Striped awning canopy & glowing brass sign
                if (awningCol != null) {
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(spot.x, 2.38f, frontZ - 0.58f, rotXDeg = -12f, sx = spot.width * 0.9f, sy = 0.14f, sz = 1.2f),
                        awningCol, specular = 0.24f
                    )
                    for (ri in -2..2 step 2) {
                        shader.drawMesh(
                            meshes.cube, vpMatrix,
                            shader.buildModelMatrix(spot.x + ri * (spot.width * 0.16f), 2.41f, frontZ - 0.58f, rotXDeg = -12f, sx = spot.width * 0.11f, sy = 0.16f, sz = 1.22f),
                            whiteMat, specular = 0.18f
                        )
                    }
                }
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x, spot.height - 0.42f, frontZ - 0.08f, sx = spot.width * 0.78f, sy = 0.36f, sz = 0.18f),
                    goldMat, specular = 0.78f, emission = 0.25f
                )
                // Outdoor sidewalk table for cafe/bakery, or produce crates for bakkal/grocery
                if (spot.category == FerrySpotCategory.CAFE || spot.category == FerrySpotCategory.BAKERY) {
                    shader.drawMesh(
                        meshes.cylinder, vpMatrix,
                        shader.buildModelMatrix(spot.x + 1.25f, 0.46f, frontZ - 1.15f, sx = 0.62f, sy = 0.72f, sz = 0.62f),
                        whiteMat, specular = 0.2f
                    )
                    shader.drawMesh(
                        meshes.cylinder, vpMatrix,
                        shader.buildModelMatrix(spot.x - 1.25f, 0.46f, frontZ - 1.15f, sx = 0.62f, sy = 0.72f, sz = 0.62f),
                        whiteMat, specular = 0.2f
                    )
                } else if (spot.category == FerrySpotCategory.GROCERY) {
                    val produceColors = listOf(
                        floatArrayOf(0.88f, 0.42f, 0.14f, 1f),
                        floatArrayOf(0.24f, 0.62f, 0.26f, 1f),
                        floatArrayOf(0.86f, 0.22f, 0.20f, 1f)
                    )
                    for (ci in -1..1) {
                        val cx = spot.x + ci * 1.05f
                        shader.drawMesh(
                            meshes.cube, vpMatrix,
                            shader.buildModelMatrix(cx, 0.28f, frontZ - 0.65f, sx = 0.82f, sy = 0.42f, sz = 0.56f),
                            woodLight, specular = 0.10f
                        )
                        shader.drawMesh(
                            meshes.sphere, vpMatrix,
                            shader.buildModelMatrix(cx - 0.16f, 0.52f, frontZ - 0.65f, sx = 0.24f, sy = 0.18f, sz = 0.24f),
                            produceColors[ci + 1], specular = 0.12f
                        )
                        shader.drawMesh(
                            meshes.sphere, vpMatrix,
                            shader.buildModelMatrix(cx + 0.16f, 0.52f, frontZ - 0.65f, sx = 0.24f, sy = 0.18f, sz = 0.24f),
                            produceColors[(ci + 2) % 3], specular = 0.12f
                        )
                    }
                }
            }
        }
    }

    private fun parseGlHex(hex: String, fallback: FloatArray): FloatArray {
        val clean = hex.removePrefix("#")
        return try {
            val rgb = clean.toLong(16)
            floatArrayOf(
                ((rgb shr 16) and 0xFF) / 255f,
                ((rgb shr 8) and 0xFF) / 255f,
                (rgb and 0xFF) / 255f,
                1f
            )
        } catch (_: Exception) {
            fallback
        }
    }

    private fun drawSeagulls(vpMatrix: FloatArray, cx: Float, cz: Float, timeSec: Float) {
        for (i in 0 until 5) {
            val angle = timeSec * (0.48f + i * 0.05f) + i * 1.25f
            val r = 6.5f + (i % 3) * 2.4f
            val gx = cx + cos(angle) * r
            val gz = cz + sin(angle) * r
            val gy = 5.4f + sin(timeSec * 1.4f + i) * 0.7f
            val flap = sin(timeSec * 7.5f + i * 1.6f) * 22f
            val rotY = (-angle * 180f / PI.toFloat())
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(gx, gy, gz, rotYDeg = rotY, sx = 0.18f, sy = 0.12f, sz = 0.42f), whiteMat)
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(gx - 0.34f, gy + 0.04f, gz, rotYDeg = rotY, rotZDeg = flap, sx = 0.56f, sy = 0.05f, sz = 0.18f), whiteMat)
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(gx + 0.34f, gy + 0.04f, gz, rotYDeg = rotY, rotZDeg = -flap, sx = 0.56f, sy = 0.05f, sz = 0.18f), whiteMat)
        }
    }

    private fun drawGalataTower(vpMatrix: FloatArray, x: Float, z: Float, timeSec: Float) {
        val stoneCol = floatArrayOf(0.76f, 0.72f, 0.64f, 1f)
        val stoneDark = floatArrayOf(0.58f, 0.54f, 0.48f, 1f)
        val slateRoof = floatArrayOf(0.28f, 0.34f, 0.38f, 1f)
        // Base plinth
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 1.2f, z, sx = 6.2f, sy = 2.4f, sz = 6.2f), stoneDark, specular = 0.08f)
        // Main tall cylindrical tower
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 9.8f, z, sx = 5.1f, sy = 15.2f, sz = 5.1f), stoneCol, specular = 0.1f)
        // Observation balcony ring
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 17.6f, z, sx = 6.0f, sy = 0.7f, sz = 6.0f), stoneDark, specular = 0.15f)
        // Upper lantern gallery with warm glow
        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(x, 19.2f, z, sx = 4.6f, sy = 2.6f, sz = 4.6f), floatArrayOf(0.95f, 0.85f, 0.58f, 1f), specular = 0.3f, emission = 0.32f)
        // Conical copper/slate spire
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(x, 24.4f, z, sx = 5.3f, sy = 7.8f, sz = 5.3f), slateRoof, specular = 0.35f)
        // Golden finial tip
        val glow = 0.4f + sin(timeSec * 2.1f) * 0.15f
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(x, 28.6f, z, sx = 0.65f, sy = 0.65f, sz = 0.65f), goldMat, specular = 0.85f, emission = glow)
    }

    private fun drawStreetCat(vpMatrix: FloatArray, cat: StreetCatState, timeSec: Float) {
        val fur = GlMath.parseHexToRgba(cat.coatHex)
        val earCol = GlMath.shadeRgba(fur, 0.85f)
        val rotDeg = (cat.facing * 180f / PI.toFloat())
        val isPurring = System.currentTimeMillis() < cat.purringUntilMs
        val bob = if (isPurring) abs(sin(timeSec * 12f)) * 0.05f else abs(sin(timeSec * 4.5f + cat.homeX)) * 0.02f
        val c = cos(cat.facing)
        val s = sin(cat.facing)

        // Body
        shader.drawMesh(meshes.capsule, vpMatrix, shader.buildModelMatrix(cat.posX, 0.22f + bob, cat.posZ, rotYDeg = rotDeg, rotXDeg = 90f, sx = 0.24f, sy = 0.42f, sz = 0.20f), fur, specular = 0.1f)
        // Head
        val hx = cat.posX + s * 0.26f
        val hz = cat.posZ + c * 0.26f
        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(hx, 0.34f + bob, hz, sx = 0.22f, sy = 0.20f, sz = 0.22f), fur, specular = 0.1f)
        // Ears
        val rx = c * 0.08f
        val rz = -s * 0.08f
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(hx + rx, 0.45f + bob, hz + rz, sx = 0.07f, sy = 0.10f, sz = 0.07f), earCol)
        shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(hx - rx, 0.45f + bob, hz - rz, sx = 0.07f, sy = 0.10f, sz = 0.07f), earCol)
        // Animated upright tail
        val tx = cat.posX - s * 0.24f
        val tz = cat.posZ - c * 0.24f
        val wag = sin(timeSec * if (isPurring) 10f else 3.2f) * 24f
        shader.drawMesh(meshes.capsule, vpMatrix, shader.buildModelMatrix(tx, 0.36f + bob, tz, rotYDeg = rotDeg, rotZDeg = wag, sx = 0.055f, sy = 0.28f, sz = 0.055f), fur)
    }

    private fun drawVenueBuilding(vpMatrix: FloatArray, venue: DistrictVenue, timeSec: Float) {
        val wall = GlMath.parseHexToRgba(venue.wallHex)
        val roof = GlMath.parseHexToRgba(venue.roofHex)
        if (venue == DistrictVenue.PIER) {
            // Wooden pier planks + railing posts over turquoise water
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.25f, venue.z - 2.5f, sx = venue.width, sy = 0.35f, sz = venue.depth),
                woodDark, specular = 0.12f
            )
            for (pz in -6..2 step 2) {
                shader.drawMesh(
                    meshes.cylinder, vpMatrix,
                    shader.buildModelMatrix(venue.x - 2.8f, 0.75f, venue.z - 2.5f + pz, sx = 0.22f, sy = 1.1f, sz = 0.22f),
                    woodLight
                )
                shader.drawMesh(
                    meshes.cylinder, vpMatrix,
                    shader.buildModelMatrix(venue.x + 2.8f, 0.75f, venue.z - 2.5f + pz, sx = 0.22f, sy = 1.1f, sz = 0.22f),
                    woodLight
                )
            }
            // Wedding arch at end of pier
            shader.drawMesh(
                meshes.ring, vpMatrix,
                shader.buildModelMatrix(venue.x, 1.9f, venue.z + 1.4f, rotXDeg = 90f, sx = 2.4f, sy = 0.28f, sz = 2.4f),
                whiteMat, specular = 0.35f
            )
            return
        }

        if (venue == DistrictVenue.TEA_GARDEN) {
            // Raised timber seaside deck
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.08f, venue.z, sx = venue.width, sy = 0.16f, sz = venue.depth),
                woodLight, specular = 0.08f
            )
            // Brass tea samovar kiosk in center
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.85f, venue.z - 1.4f, sx = 1.2f, sy = 1.4f, sz = 1.2f),
                goldMat, specular = 0.75f, emission = 0.15f + sin(timeSec * 2.5f) * 0.06f
            )
            // Classic Istanbul umbrellas & round tea tables
            for (tx in floatArrayOf(-2.4f, 0f, 2.4f)) {
                val tz = if (tx == 0f) 1.1f else 0.7f
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + tx, 0.48f, venue.z + tz, sx = 0.95f, sy = 0.75f, sz = 0.95f), whiteMat)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + tx, 1.35f, venue.z + tz, sx = 0.09f, sy = 1.9f, sz = 0.09f), woodDark)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(venue.x + tx, 2.45f, venue.z + tz, sx = 2.2f, sy = 0.75f, sz = 2.2f), if (tx < 0f) roof else floatArrayOf(0.75f, 0.25f, 0.22f, 1f))
            }
            return
        }

        if (venue == DistrictVenue.PARK) {
            // Gazebo pavilion
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.12f, venue.z, sx = 5.4f, sy = 0.24f, sz = 5.4f),
                sidewalkCol
            )
            for (a in 0 until 6) {
                val ang = a * (2.0 * PI / 6.0).toFloat()
                shader.drawMesh(
                    meshes.cylinder, vpMatrix,
                    shader.buildModelMatrix(venue.x + cos(ang) * 2.2f, 1.3f, venue.z + sin(ang) * 2.2f, sx = 0.18f, sy = 2.2f, sz = 0.18f),
                    whiteMat
                )
            }
            shader.drawMesh(
                meshes.cone, vpMatrix,
                shader.buildModelMatrix(venue.x, 3.0f, venue.z, sx = 5.8f, sy = 1.6f, sz = 5.8f),
                roof
            )
            return
        }

        if (venue == DistrictVenue.HAYDARPASA_STATION) {
            val limestone = floatArrayOf(0.92f, 0.87f, 0.77f, 1f)
            val copperRoof = floatArrayOf(0.24f, 0.45f, 0.42f, 1f)
            val stationClock = floatArrayOf(1.0f, 0.94f, 0.76f, 1f)
            // Stone passenger platform bordering z = -37.8 railway
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 0.22f, -34.8f, sx = 18.0f, sy = 0.44f, sz = 3.2f),
                sidewalkCol, specular = 0.1f
            )
            // Main Neo-Renaissance terminal facade
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 3.2f, venue.z, sx = venue.width, sy = 6.4f, sz = venue.depth),
                limestone, specular = 0.18f
            )
            // Central arched glass entrance portico & slate pediment
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 2.7f, venue.z + venue.depth * 0.46f, sx = 4.2f, sy = 4.6f, sz = 0.4f),
                floatArrayOf(0.76f, 0.88f, 0.95f, 1f), specular = 0.75f, emission = 0.22f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 6.75f, venue.z, sx = venue.width + 0.6f, sy = 0.8f, sz = venue.depth + 0.5f),
                copperRoof, specular = 0.3f
            )
            // Twin corner clock towers with conical spires & illuminated clocks
            for (side in floatArrayOf(-1f, 1f)) {
                val tx = venue.x + side * (venue.width * 0.44f)
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(tx, 4.9f, venue.z, sx = 2.1f, sy = 9.8f, sz = 2.1f),
                    limestone, specular = 0.2f
                )
                shader.drawMesh(
                    meshes.cone, vpMatrix,
                    shader.buildModelMatrix(tx, 10.9f, venue.z, sx = 2.4f, sy = 2.4f, sz = 2.4f),
                    copperRoof, specular = 0.35f
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(tx, 7.6f, venue.z + 1.05f, sx = 0.9f, sy = 0.9f, sz = 0.2f),
                    stationClock, specular = 0.6f, emission = 0.48f
                )
            }
            // Brass terminal header beam
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, 5.5f, venue.z + venue.depth * 0.51f, sx = 6.8f, sy = 0.55f, sz = 0.22f),
                goldMat, specular = 0.8f, emission = 0.22f
            )
            return
        }

        // Main commercial / publishing house building volume
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, venue.height * 0.5f, venue.z, sx = venue.width, sy = venue.height, sz = venue.depth),
            wall, specular = 0.15f
        )
        // Cornice & roof parapet
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, venue.height + 0.28f, venue.z, sx = venue.width + 0.55f, sy = 0.56f, sz = venue.depth + 0.55f),
            roof, specular = 0.24f
        )
        // Publishing house rooftop brass emblem sign bar
        if (venue.isPublisher) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, venue.height + 0.95f, venue.z + venue.depth * 0.42f, sx = venue.width * 0.72f, sy = 0.75f, sz = 0.24f),
                roof, specular = 0.4f, emission = 0.12f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x, venue.height + 0.95f, venue.z + venue.depth * 0.44f, sx = venue.width * 0.62f, sy = 0.22f, sz = 0.26f),
                goldMat, specular = 0.85f, emission = 0.28f
            )
        }
        // Specialized 3D architecture accents for Hospital, Pharmacy, Cinema, Courthouse, and Workplace
        val frontZ = venue.z + venue.depth * 0.5f + 0.05f
        when (venue) {
            DistrictVenue.HOSPITAL -> {
                val redCross = floatArrayOf(0.86f, 0.16f, 0.18f, 1f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height - 1.2f, frontZ + 0.06f, sx = 2.0f, sy = 0.52f, sz = 0.14f), redCross, specular = 0.3f, emission = 0.25f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height - 1.2f, frontZ + 0.06f, sx = 0.52f, sy = 2.0f, sz = 0.14f), redCross, specular = 0.3f, emission = 0.25f)
            }
            DistrictVenue.PHARMACY -> {
                val pharmGreen = floatArrayOf(0.14f, 0.68f, 0.34f, 1f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + venue.width * 0.34f, 2.8f, frontZ + 0.32f, sx = 1.25f, sy = 0.36f, sz = 0.14f), pharmGreen, specular = 0.4f, emission = 0.42f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + venue.width * 0.34f, 2.8f, frontZ + 0.32f, sx = 0.36f, sy = 1.25f, sz = 0.14f), pharmGreen, specular = 0.4f, emission = 0.42f)
            }
            DistrictVenue.COURTHOUSE -> {
                // Classical stone columns & triangular pediment
                for (cx in floatArrayOf(-2.8f, -1.3f, 1.3f, 2.8f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + cx, venue.height * 0.46f, frontZ + 0.38f, sx = 0.46f, sy = venue.height * 0.92f, sz = 0.46f), whiteMat, specular = 0.25f)
                }
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(venue.x, venue.height + 1.15f, venue.z + venue.depth * 0.18f, sx = venue.width * 0.85f, sy = 1.8f, sz = 2.2f), goldMat, specular = 0.6f)
            }
            DistrictVenue.CITY_COUNCIL -> {
                // Civic turquoise dome, marble columns & golden olive-branch emblem spire
                for (cx in floatArrayOf(-2.7f, -1.25f, 1.25f, 2.7f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + cx, venue.height * 0.46f, frontZ + 0.40f, sx = 0.44f, sy = venue.height * 0.92f, sz = 0.44f), whiteMat, specular = 0.26f)
                }
                val civicTeal = floatArrayOf(0.14f, 0.36f, 0.45f, 1f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x, venue.height + 0.65f, venue.z, sx = 3.8f, sy = 0.9f, sz = 3.8f), whiteMat, specular = 0.22f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(venue.x, venue.height + 1.45f, venue.z, sx = 3.5f, sy = 2.1f, sz = 3.5f), civicTeal, specular = 0.48f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x, venue.height + 2.85f, venue.z, sx = 0.24f, sy = 0.95f, sz = 0.24f), goldMat, specular = 0.85f, emission = 0.18f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height - 0.85f, frontZ + 0.08f, sx = 4.6f, sy = 0.56f, sz = 0.16f), civicTeal, specular = 0.38f, emission = 0.15f)
            }
            DistrictVenue.CINEMA -> {
                // Glowing red/gold cinema marquee canopy + movie posters
                val glow = 0.45f + abs(sin(timeSec * 3.0f)) * 0.35f
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, 3.1f, frontZ + 0.72f, sx = 5.2f, sy = 0.68f, sz = 1.2f), goldMat, specular = 0.7f, emission = glow * 0.5f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x - 2.3f, 1.8f, frontZ + 0.05f, sx = 1.1f, sy = 1.55f, sz = 0.08f), floatArrayOf(0.86f, 0.24f, 0.34f, 1f), emission = 0.28f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + 2.3f, 1.8f, frontZ + 0.05f, sx = 1.1f, sy = 1.55f, sz = 0.08f), floatArrayOf(0.24f, 0.56f, 0.84f, 1f), emission = 0.28f)
            }
            DistrictVenue.WORKPLACE -> {
                // Corporate rooftop glass tower spire
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height + 1.1f, venue.z, sx = venue.width * 0.55f, sy = 1.4f, sz = venue.depth * 0.55f), floatArrayOf(0.24f, 0.48f, 0.72f, 1f), specular = 0.75f, emission = 0.16f)
            }
            DistrictVenue.BAKKAL -> {
                // Fresh produce wooden crates & green grocery sign outside Moda Bakkalı
                val produceColors = listOf(
                    floatArrayOf(0.88f, 0.44f, 0.12f, 1f),
                    floatArrayOf(0.22f, 0.62f, 0.28f, 1f),
                    floatArrayOf(0.84f, 0.22f, 0.20f, 1f)
                )
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height - 0.55f, frontZ + 0.08f, sx = venue.width * 0.78f, sy = 0.42f, sz = 0.16f), floatArrayOf(0.18f, 0.55f, 0.34f, 1f), specular = 0.28f, emission = 0.20f)
                for (ci in -1..1) {
                    val cx = venue.x + ci * 1.45f
                    if (ci == 0) continue
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(cx, 0.28f, frontZ + 0.72f, sx = 1.0f, sy = 0.42f, sz = 0.64f), woodLight, specular = 0.10f)
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(cx - 0.20f, 0.54f, frontZ + 0.72f, sx = 0.28f, sy = 0.20f, sz = 0.28f), produceColors[ci + 1], specular = 0.12f)
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(cx + 0.20f, 0.54f, frontZ + 0.72f, sx = 0.28f, sy = 0.20f, sz = 0.28f), produceColors[(ci + 2) % 3], specular = 0.12f)
                }
            }
            DistrictVenue.APARTMENT -> {
                // Multi-story Istanbul apartment with projecting balconies, wrought-iron rails & warm hall lamp
                for (fl in 1..3) {
                    val by = 0.6f + fl * 2.75f
                    if (by < venue.height - 0.6f) {
                        for (bx in floatArrayOf(-2.0f, 2.0f)) {
                            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + bx, by, frontZ + 0.42f, sx = 2.45f, sy = 0.14f, sz = 0.86f), whiteMat, specular = 0.18f)
                            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + bx, by + 0.46f, frontZ + 0.82f, sx = 2.45f, sy = 0.08f, sz = 0.08f), blackMat, specular = 0.5f)
                            for (rx in floatArrayOf(-1.05f, -0.35f, 0.35f, 1.05f)) {
                                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + bx + rx, by + 0.24f, frontZ + 0.82f, sx = 0.06f, sy = 0.44f, sz = 0.06f), blackMat, specular = 0.45f)
                            }
                        }
                    }
                }
                // Warm brass lobby signboard + mailbox plaque beside door
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, 3.05f, frontZ + 0.08f, sx = 3.2f, sy = 0.42f, sz = 0.14f), goldMat, specular = 0.72f, emission = 0.18f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x + 1.55f, 1.35f, frontZ + 0.08f, sx = 0.58f, sy = 0.72f, sz = 0.12f), woodDark, specular = 0.28f)
            }
            DistrictVenue.LIBRARY -> {
                // Classical stone colonnade, triangular pediment crest & warm amber lantern sign
                for (cx in floatArrayOf(-2.85f, -1.35f, 1.35f, 2.85f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(venue.x + cx, venue.height * 0.46f, frontZ + 0.36f, sx = 0.42f, sy = venue.height * 0.90f, sz = 0.42f), whiteMat, specular = 0.24f)
                }
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height - 0.55f, frontZ + 0.14f, sx = 6.6f, sy = 0.52f, sz = 0.24f), floatArrayOf(0.18f, 0.33f, 0.42f, 1f), specular = 0.36f, emission = 0.16f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(venue.x, venue.height + 1.05f, venue.z + venue.depth * 0.22f, sx = venue.width * 0.82f, sy = 1.6f, sz = 2.0f), floatArrayOf(0.18f, 0.33f, 0.42f, 1f), specular = 0.45f)
            }
            DistrictVenue.RESTAURANT -> {
                // Seaside bistro sign + outdoor terrace dining tables with warm lanterns & parasols
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(venue.x, venue.height - 0.65f, frontZ + 0.12f, sx = 4.8f, sy = 0.48f, sz = 0.18f), floatArrayOf(0.55f, 0.16f, 0.16f, 1f), specular = 0.35f, emission = 0.26f)
                for (txOff in floatArrayOf(-2.45f, 2.45f)) {
                    val tx = venue.x + txOff
                    val tz = frontZ + 1.05f
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(tx, 0.42f, tz, sx = 0.88f, sy = 0.72f, sz = 0.88f), whiteMat, specular = 0.25f)
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(tx, 0.88f, tz, sx = 0.16f, sy = 0.18f, sz = 0.16f), floatArrayOf(1.0f, 0.84f, 0.42f, 1f), emission = 0.68f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(tx, 1.38f, tz, sx = 0.08f, sy = 1.9f, sz = 0.08f), woodDark)
                    shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(tx, 2.42f, tz, sx = 1.95f, sy = 0.68f, sz = 1.95f), floatArrayOf(0.58f, 0.18f, 0.18f, 1f), specular = 0.22f)
                }
            }
            else -> Unit
        }
        // Entrance plinth, warm glass-framed door & striped awning canopy on front face (+Z)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 0.09f, venue.z, sx = venue.width + 0.22f, sy = 0.18f, sz = venue.depth + 0.22f),
            sidewalkCol, specular = 0.10f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 1.15f, frontZ, sx = 1.66f, sy = 2.32f, sz = 0.14f),
            woodDark, specular = 0.28f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 1.38f, frontZ + 0.03f, sx = 1.02f, sy = 1.22f, sz = 0.12f),
            floatArrayOf(0.98f, 0.89f, 0.68f, 1f), specular = 0.78f, emission = 0.28f
        )
        val awningWidth = if (venue.isPublisher) 4.2f else 3.4f
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(venue.x, 2.55f, frontZ + 0.55f, rotXDeg = 14f, sx = awningWidth, sy = 0.16f, sz = 1.35f),
            roof, specular = 0.24f
        )
        for (ri in floatArrayOf(-0.28f, 0f, 0.28f)) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(venue.x + ri * awningWidth, 2.57f, frontZ + 0.55f, rotXDeg = 14f, sx = awningWidth * 0.12f, sy = 0.18f, sz = 1.37f),
                whiteMat, specular = 0.18f
            )
        }
        // Sidewalk potted shrubs beside entrance door
        if (!venue.isPublisher && venue != DistrictVenue.HOSPITAL && venue != DistrictVenue.COURTHOUSE) {
            for (side in floatArrayOf(-1f, 1f)) {
                val px = venue.x + side * 1.15f
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(px, 0.24f, frontZ + 0.34f, sx = 0.36f, sy = 0.42f, sz = 0.36f), woodLight, specular = 0.15f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(px, 0.58f, frontZ + 0.34f, sx = 0.44f, sy = 0.42f, sz = 0.44f), greenPlant, specular = 0.12f)
            }
        }
        // Multi-story lit framed windows
        val floors = (venue.height / 2.5f).toInt().coerceIn(1, 4)
        for (fl in 0 until floors) {
            val wy = 1.6f + fl * 2.4f
            if (wy < venue.height - 0.8f) {
                for (wx in floatArrayOf(-2.4f, 0f, 2.4f)) {
                    if (fl == 0 && wx == 0f) continue
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(venue.x + wx, wy, frontZ - 0.01f, sx = 1.50f, sy = 1.30f, sz = 0.08f),
                        woodDark, specular = 0.18f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(venue.x + wx, wy, frontZ + 0.02f, sx = 1.30f, sy = 1.10f, sz = 0.08f),
                        if (venue.isPublisher) floatArrayOf(0.98f, 0.90f, 0.72f, 1f) else floatArrayOf(0.84f, 0.92f, 0.96f, 1f),
                        specular = 0.78f,
                        emission = if (venue.isPublisher) 0.32f else 0.24f
                    )
                }
            }
        }
    }

    private fun drawTree(vpMatrix: FloatArray, x: Float, z: Float, isPalm: Boolean, sway: Float) {
        if (isPalm) {
            shader.drawMesh(
                meshes.limbTapered, vpMatrix,
                shader.buildModelMatrix(x, 1.7f, z, rotZDeg = sway * 0.5f, sx = 0.34f, sy = 3.4f, sz = 0.34f),
                trunkCol
            )
            for (i in 0 until 5) {
                val ang = i * 72f + sway
                shader.drawMesh(
                    meshes.capsule, vpMatrix,
                    shader.buildModelMatrix(x, 3.35f, z, rotYDeg = ang, rotXDeg = 56f, sx = 0.55f, sy = 1.9f, sz = 0.18f),
                    grassDarkCol
                )
            }
        } else {
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(x, 1.1f, z, sx = 0.38f, sy = 2.2f, sz = 0.38f),
                trunkCol
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(x, 2.65f, z, rotZDeg = sway, sx = 2.2f, sy = 2.0f, sz = 2.2f),
                greenPlant
            )
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(x + 0.5f, 2.25f, z + 0.3f, sx = 1.5f, sy = 1.4f, sz = 1.5f),
                grassDarkCol
            )
        }
    }

    private fun drawVehicle3D(
        vpMatrix: FloatArray,
        v: VehicleState,
        timeSec: Float,
        activeFerrySeatArea: FerrySeatArea = FerrySeatArea.OPEN_DECK,
        ferryTeaSimitServed: Boolean = false,
        activeTrainCarArea: TrainCarArea = TrainCarArea.COMPARTMENT,
        trainDiningServed: Boolean = false
    ) {
        val body = GlMath.parseHexToRgba(v.bodyHex)
        val rotY = (v.headingRad * 180f / PI.toFloat())
        val rad = v.headingRad
        val fwdX = sin(rad)
        val fwdZ = cos(rad)
        val rightX = cos(rad)
        val rightZ = -sin(rad)

        val isFerry = v.kind == VehicleKind.FERRY
        val isTrain = v.kind == VehicleKind.EXPRESS_TRAIN
        val isTram = v.kind == VehicleKind.TRAM
        val isTaxi = v.kind == VehicleKind.TAXI
        val isMinibus = v.kind == VehicleKind.MINIBUS
        val length = when {
            isFerry -> 9.4f
            isTrain -> 11.4f
            isTram -> 5.2f
            isMinibus -> 4.65f
            else -> 2.85f
        }
        val width = when {
            isFerry -> 3.2f
            isTrain -> 2.4f
            isMinibus -> 1.72f
            else -> 1.48f
        }
        val yBase = when {
            isFerry -> 0.38f + v.bobOffset
            isTrain -> 0.42f + v.bobOffset
            isMinibus -> 0.56f
            else -> 0.48f
        }

        if (isFerry) {
            drawFerry3D(
                vpMatrix = vpMatrix,
                v = v,
                body = body,
                rotY = rotY,
                fwdX = fwdX,
                fwdZ = fwdZ,
                rightX = rightX,
                rightZ = rightZ,
                width = width,
                length = length,
                yBase = yBase,
                timeSec = timeSec,
                cutawayRoof = v.isPlayerControlled && activeFerrySeatArea == FerrySeatArea.SALOON,
                activeSeatArea = activeFerrySeatArea,
                teaSimitServed = v.isPlayerControlled && ferryTeaSimitServed
            )
            return
        }

        if (isTrain) {
            drawExpressTrain3D(
                vpMatrix = vpMatrix,
                v = v,
                rotY = rotY,
                fwdX = fwdX,
                fwdZ = fwdZ,
                rightX = rightX,
                rightZ = rightZ,
                width = width,
                yBase = yBase,
                timeSec = timeSec,
                cutawayRoof = v.isPlayerControlled,
                activeCarArea = activeTrainCarArea,
                diningServed = v.isPlayerControlled && trainDiningServed
            )
            return
        }

        // Chassis with subtle pitch (dive/squat) and roll (corner lean / wave roll)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(
                v.x, yBase, v.z,
                rotYDeg = rotY, rotXDeg = v.pitchDeg, rotZDeg = v.rollDeg,
                sx = width, sy = if (isMinibus) 0.72f else 0.54f, sz = length
            ),
            body, specular = 0.55f
        )

        // Car / Taxi / Minibüs / Tram cabin glasshouse
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(
                v.x,
                yBase + if (isMinibus) 0.64f else 0.48f,
                v.z,
                rotYDeg = rotY,
                rotXDeg = v.pitchDeg,
                rotZDeg = v.rollDeg,
                sx = if (isMinibus) width * 0.94f else width * 0.84f,
                sy = if (isMinibus) 0.58f else 0.48f,
                sz = if (isMinibus) length * 0.88f else length * 0.58f
            ),
            if (isMinibus) floatArrayOf(0.74f, 0.84f, 0.92f, 1f) else floatArrayOf(0.80f, 0.89f, 0.96f, 1f),
            specular = 0.85f
        )
            if (isMinibus) {
                // Cream roof + Kadıköy-Moda side stripe + glowing destination board
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(v.x, yBase + 0.98f, v.z, rotYDeg = rotY, rotXDeg = v.pitchDeg, rotZDeg = v.rollDeg, sx = width * 0.96f, sy = 0.16f, sz = length * 0.92f),
                    floatArrayOf(0.98f, 0.94f, 0.82f, 1f), specular = 0.4f
                )
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(v.x, yBase + 0.16f, v.z, rotYDeg = rotY, sx = width + 0.04f, sy = 0.14f, sz = length + 0.02f),
                    floatArrayOf(0.16f, 0.42f, 0.50f, 1f), specular = 0.35f
                )
                val signX = v.x + fwdX * (length * 0.36f)
                val signZ = v.z + fwdZ * (length * 0.36f)
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(signX, yBase + 1.14f, signZ, rotYDeg = rotY, sx = 0.96f, sy = 0.22f, sz = 0.16f),
                    floatArrayOf(1.0f, 0.82f, 0.26f, 1f),
                    specular = 0.4f,
                    emission = if (v.headlightsOn) 0.9f else 0.45f
                )
            } else if (isTaxi) {
                // Classic yellow roof TAKSİ beacon sign
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(v.x, yBase + 0.82f, v.z, rotYDeg = rotY, sx = 0.52f, sy = 0.18f, sz = 0.24f),
                    floatArrayOf(1.0f, 0.92f, 0.42f, 1f),
                    specular = 0.5f,
                    emission = if (v.headlightsOn) 0.85f else 0.25f
                )
            } else if (isTram) {
                // Nostalgic red Kadıköy–Moda tram pantograph & cream stripe
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(v.x, yBase + 0.22f, v.z, rotYDeg = rotY, sx = width + 0.04f, sy = 0.14f, sz = length + 0.04f),
                    whiteMat, specular = 0.3f
                )
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(v.x, yBase + 1.05f, v.z, rotYDeg = rotY, sx = 0.14f, sy = 0.55f, sz = 0.65f),
                    metalCol, specular = 0.8f
                )
            }
            // Front headlights + soft ground glow beams when switched on / at dusk & night
            val frontDist = length * 0.5f + 0.02f
            for (side in floatArrayOf(-0.46f, 0.46f)) {
                val hx = v.x + fwdX * frontDist + rightX * side
                val hz = v.z + fwdZ * frontDist + rightZ * side
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(hx, yBase + 0.04f, hz, rotYDeg = rotY, sx = 0.26f, sy = 0.14f, sz = 0.08f),
                    if (v.headlightsOn) floatArrayOf(1.0f, 0.96f, 0.72f, 1f) else whiteMat,
                    emission = if (v.headlightsOn) 0.95f else 0.08f
                )
                if (v.headlightsOn) {
                    val bx = v.x + fwdX * (frontDist + 2.1f) + rightX * side
                    val bz = v.z + fwdZ * (frontDist + 2.1f) + rightZ * side
                    GLES20.glEnable(GLES20.GL_BLEND)
                    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(bx, 0.05f, bz, rotYDeg = rotY, sx = 0.95f, sy = 0.02f, sz = 3.8f),
                        floatArrayOf(1.0f, 0.94f, 0.68f, 0.22f),
                        emission = 0.65f
                    )
                    GLES20.glDisable(GLES20.GL_BLEND)
                }
                // Rear brake / tail lights (bright crimson when braking)
                val rx = v.x - fwdX * frontDist + rightX * side
                val rz = v.z - fwdZ * frontDist + rightZ * side
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(rx, yBase + 0.06f, rz, rotYDeg = rotY, sx = 0.28f, sy = 0.14f, sz = 0.08f),
                    if (v.braking) floatArrayOf(1.0f, 0.18f, 0.14f, 1f) else floatArrayOf(0.55f, 0.12f, 0.12f, 1f),
                    emission = if (v.braking) 0.95f else if (v.headlightsOn) 0.35f else 0.05f
                )
            }
            // Four wheels aligned with car heading; front wheels steer dynamically!
            for (side in floatArrayOf(-0.70f, 0.70f)) {
                for (axle in floatArrayOf(-0.90f, 0.90f)) {
                    val isFront = axle > 0f
                    val wheelYaw = rotY + if (isFront) v.steerAngleDeg else 0f
                    val wx = v.x + fwdX * axle + rightX * side
                    val wz = v.z + fwdZ * axle + rightZ * side
                    shader.drawMesh(
                        meshes.cylinder, vpMatrix,
                        shader.buildModelMatrix(wx, 0.24f, wz, rotYDeg = wheelYaw, rotZDeg = 90f, sx = 0.44f, sy = 0.19f, sz = 0.44f),
                        blackMat, specular = 0.25f
                    )
                }
            }
    }

    private fun drawFerry3D(
        vpMatrix: FloatArray,
        v: VehicleState,
        body: FloatArray,
        rotY: Float,
        fwdX: Float,
        fwdZ: Float,
        rightX: Float,
        rightZ: Float,
        width: Float,
        length: Float,
        yBase: Float,
        timeSec: Float,
        cutawayRoof: Boolean,
        activeSeatArea: FerrySeatArea,
        teaSimitServed: Boolean
    ) {
        val navyCol = floatArrayOf(0.09f, 0.17f, 0.28f, 1f)
        val cushionNavy = floatArrayOf(0.13f, 0.26f, 0.42f, 1f)
        val teakCol = floatArrayOf(0.56f, 0.37f, 0.21f, 1f)
        val teakDark = floatArrayOf(0.39f, 0.25f, 0.14f, 1f)
        val deckCream = floatArrayOf(0.95f, 0.94f, 0.90f, 1f)
        val warmLamp = floatArrayOf(1.0f, 0.88f, 0.58f, 1f)
        val teaRed = floatArrayOf(0.76f, 0.16f, 0.14f, 1f)
        val simitGold = floatArrayOf(0.84f, 0.58f, 0.24f, 1f)
        val lifebuoyOrange = floatArrayOf(0.92f, 0.34f, 0.16f, 1f)

        fun fBox(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.28f, emit: Float = 0f) {
            val wx = v.x + fwdX * lz + rightX * lx
            val wz = v.z + fwdZ * lz + rightZ * lx
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(wx, yBase + ly, wz, rotYDeg = rotY, rotXDeg = v.pitchDeg, rotZDeg = v.rollDeg, sx = sx, sy = sy, sz = sz),
                col, specular = spec, emission = emit
            )
        }

        fun fCyl(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.3f, emit: Float = 0f) {
            val wx = v.x + fwdX * lz + rightX * lx
            val wz = v.z + fwdZ * lz + rightZ * lx
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(wx, yBase + ly, wz, rotYDeg = rotY, sx = sx, sy = sy, sz = sz),
                col, specular = spec, emission = emit
            )
        }

        // 1. Waterline & main hull (deck top surface sits at yBase + 0.34f)
        fBox(0f, -0.24f, 0f, width + 0.16f, 0.26f, length + 0.24f, navyCol, spec = 0.42f)
        fBox(0f, 0.0f, 0f, width, 0.68f, length, body, spec = 0.45f)
        // Teakwood plank main deck (slightly raised above hull slab)
        fBox(0f, 0.345f, 0f, width - 0.18f, 0.04f, length - 0.22f, teakCol, spec = 0.14f)
        // Subtle navy accent band around hull
        fBox(0f, 0.21f, 0f, width + 0.03f, 0.11f, length + 0.02f, navyCol, spec = 0.35f)

        // 2. Open bow & stern railings with brass top rail & lifebuoys
        for (side in floatArrayOf(-1f, 1f)) {
            val rx = side * (width * 0.5f - 0.08f)
            // Side lower gunwale & brass rail along fore & aft open decks
            fBox(rx, 0.60f, 3.12f, 0.08f, 0.46f, 2.86f, deckCream, spec = 0.35f)
            fBox(rx, 0.85f, 3.12f, 0.10f, 0.05f, 2.88f, goldMat, spec = 0.7f)
            fBox(rx, 0.60f, -3.22f, 0.08f, 0.46f, 2.66f, deckCream, spec = 0.35f)
            fBox(rx, 0.85f, -3.22f, 0.10f, 0.05f, 2.68f, goldMat, spec = 0.7f)
            // Iconic orange lifebuoys mounted outside the bow railings
            fCyl(side * (width * 0.5f + 0.02f), 0.68f, 3.55f, 0.36f, 0.12f, 0.36f, lifebuoyOrange, spec = 0.2f)
        }
        // Bow front railing & stern back railing
        fBox(0f, 0.60f, length * 0.5f - 0.10f, width - 0.10f, 0.46f, 0.09f, deckCream, spec = 0.35f)
        fBox(0f, 0.85f, length * 0.5f - 0.10f, width - 0.06f, 0.05f, 0.11f, goldMat, spec = 0.7f)
        fBox(0f, 0.60f, -length * 0.5f + 0.10f, width - 0.10f, 0.46f, 0.09f, deckCream, spec = 0.35f)
        fBox(0f, 0.85f, -length * 0.5f + 0.10f, width - 0.06f, 0.05f, 0.11f, goldMat, spec = 0.7f)

        // 3. Open Bow Deck wooden viewing benches (completely clear of roof & funnel!)
        for (side in floatArrayOf(-1f, 1f)) {
            val bx = side * 0.88f
            // Bench seat cushion & teak slats (top sits at yBase + 0.72f -> exact seated hip match!)
            fBox(bx, 0.66f, 2.85f, 0.50f, 0.11f, 1.48f, teakDark, spec = 0.18f)
            fBox(bx, 0.715f, 2.85f, 0.44f, 0.045f, 1.40f, cushionNavy, spec = 0.12f)
            // Legs
            for (end in floatArrayOf(-0.56f, 0.56f)) {
                fBox(bx, 0.49f, 2.85f + end, 0.44f, 0.28f, 0.08f, whiteMat, spec = 0.3f)
            }
            // Outer backrest
            fBox(bx + side * 0.23f, 0.94f, 2.85f, 0.08f, 0.44f, 1.46f, teakCol, spec = 0.18f)
        }
        // Small brass/teak tea table beside the player's starboard open-deck bench
        fBox(0.84f, 0.64f, 1.98f, 0.44f, 0.06f, 0.44f, teakCol, spec = 0.22f)
        fCyl(0.84f, 0.49f, 1.98f, 0.08f, 0.28f, 0.08f, metalCol, spec = 0.7f)

        // 4. Center Glass-Walled Passenger Saloon (z = -1.90 .. +1.70)
        // Low lower cabin walls (so passengers inside are clearly visible!)
        for (side in floatArrayOf(-1f, 1f)) {
            val wx = side * 1.38f
            fBox(wx, 0.62f, -0.10f, 0.10f, 0.54f, 3.60f, deckCream, spec = 0.35f)
            // Thin window mullions / pillars supporting the roof
            for (pz in floatArrayOf(-1.85f, -0.60f, 0.60f, 1.65f)) {
                fBox(wx, 1.38f, pz, 0.11f, 1.08f, 0.10f, deckCream, spec = 0.35f)
            }
            // Window sill brass trim
            fBox(wx, 0.90f, -0.10f, 0.13f, 0.04f, 3.62f, goldMat, spec = 0.7f)
        }
        // Front & rear saloon lower bulkheads with doorway gaps
        for (side in floatArrayOf(-1f, 1f)) {
            fBox(side * 0.92f, 1.12f, 1.68f, 0.92f, 1.54f, 0.10f, deckCream, spec = 0.3f)
            fBox(side * 0.92f, 1.12f, -1.88f, 0.92f, 1.54f, 0.10f, deckCream, spec = 0.3f)
        }
        // Subtle warm translucent glass panes on saloon sides
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        for (side in floatArrayOf(-1f, 1f)) {
            val gx = side * 1.38f
            fBox(gx, 1.38f, -0.10f, 0.04f, 0.92f, 3.42f, floatArrayOf(0.84f, 0.93f, 0.98f, 0.24f), spec = 0.8f, emit = 0.16f)
        }
        GLES20.glDisable(GLES20.GL_BLEND)

        // 5. Real Interior Saloon Seating (Port & Starboard Navy-Cushioned Wooden Benches)
        for (side in floatArrayOf(-1f, 1f)) {
            val sx = side * 0.92f
            fBox(sx, 0.66f, 0.05f, 0.56f, 0.11f, 2.55f, teakDark, spec = 0.18f)
            fBox(sx, 0.72f, 0.05f, 0.48f, 0.05f, 2.48f, cushionNavy, spec = 0.12f)
            fBox(sx + side * 0.26f, 0.96f, 0.05f, 0.08f, 0.46f, 2.52f, teakCol, spec = 0.18f)
            for (end in floatArrayOf(-1.05f, 0f, 1.05f)) {
                fBox(sx, 0.49f, 0.05f + end, 0.46f, 0.28f, 0.08f, whiteMat, spec = 0.3f)
            }
        }
        // Small interior window-side tea table beside the player's saloon seat
        fBox(0.40f, 0.64f, 0.45f, 0.38f, 0.05f, 0.50f, teakCol, spec = 0.22f)
        fCyl(0.40f, 0.49f, 0.45f, 0.07f, 0.28f, 0.07f, metalCol, spec = 0.7f)

        // Cozy interior Çay Ocağı (Tea Counter) with brass samovar at rear port corner
        fBox(-0.78f, 0.74f, -1.42f, 0.88f, 0.76f, 0.58f, teakDark, spec = 0.2f)
        fBox(-0.78f, 1.13f, -1.42f, 0.94f, 0.06f, 0.64f, whiteMat, spec = 0.4f)
        fCyl(-0.72f, 1.32f, -1.42f, 0.26f, 0.36f, 0.26f, goldMat, spec = 0.8f, emit = 0.12f)
        fCyl(-0.72f, 1.54f, -1.42f, 0.14f, 0.12f, 0.14f, metalCol, spec = 0.85f)
        fBox(-0.98f, 1.24f, -1.36f, 0.14f, 0.18f, 0.14f, warmLamp, spec = 0.3f, emit = 0.65f)

        // Stern open observation bench facing the wake
        fBox(0f, 0.66f, -3.55f, 1.90f, 0.11f, 0.48f, teakDark, spec = 0.18f)
        fBox(0f, 0.72f, -3.55f, 1.82f, 0.045f, 0.42f, cushionNavy, spec = 0.12f)

        // 6. Saloon Roof (cut away when player sits inside SALOON so benches & tea counter stay crystal clear!)
        if (!cutawayRoof) {
            fBox(0f, 1.96f, -0.10f, width * 0.94f, 0.14f, 3.82f, deckCream, spec = 0.42f)
            // Warm cabin ceiling strip light glow visible from outside
            fBox(0f, 1.88f, 0.0f, 0.30f, 0.04f, 2.80f, warmLamp, spec = 0.2f, emit = 0.52f)
            // Upper observation deck brass rails
            for (side in floatArrayOf(-1f, 1f)) {
                fBox(side * (width * 0.44f), 2.16f, -0.10f, 0.05f, 0.26f, 3.66f, goldMat, spec = 0.65f)
            }
        } else {
            // Keep only the slim aft roof band directly under the funnel
            fBox(0f, 1.96f, -1.35f, width * 0.92f, 0.12f, 1.32f, deckCream, spec = 0.42f)
            // Warm rim lighting inside saloon walls
            fBox(0f, 1.82f, -1.35f, 1.8f, 0.04f, 0.14f, warmLamp, spec = 0.2f, emit = 0.6f)
        }

        // 7. Iconic Şehir Hatları Yellow & Black Funnel — mounted far AFT on the cabin roof (never over the player!)
        val funnelZ = -1.32f
        fCyl(0f, 2.48f, funnelZ, 0.62f, 0.92f, 0.62f, roadLineCol, spec = 0.32f)
        fCyl(0f, 2.92f, funnelZ, 0.64f, 0.20f, 0.64f, blackMat, spec = 0.22f)
        for (s in 0..2) {
            val p = (timeSec * 0.9f + s * 0.33f) % 1f
            val sx = v.x + fwdX * (funnelZ - p * 1.6f)
            val sz = v.z + fwdZ * (funnelZ - p * 1.6f)
            val sy = yBase + 3.16f + p * 1.45f
            val r = 0.24f + p * 0.42f
            shader.drawMesh(
                meshes.sphere, vpMatrix,
                shader.buildModelMatrix(sx, sy, sz, sx = r, sy = r * 0.78f, sz = r),
                floatArrayOf(0.95f, 0.96f, 0.98f, 1f), specular = 0.05f, emission = 0.12f
            )
        }

        // 8. Turkish Tea Glass (İnce Belli) & Golden Simit served beside the active seat!
        if (teaSimitServed) {
            val tx = if (activeSeatArea == FerrySeatArea.OPEN_DECK) 0.84f else 0.40f
            val tz = if (activeSeatArea == FerrySeatArea.OPEN_DECK) 1.98f else 0.45f
            // Small white saucer + glowing red-amber tulip tea glass
            fCyl(tx - 0.08f, 0.685f, tz, 0.16f, 0.02f, 0.16f, whiteMat, spec = 0.5f)
            fCyl(tx - 0.08f, 0.75f, tz, 0.08f, 0.11f, 0.08f, teaRed, spec = 0.7f, emit = 0.2f)
            // Golden sesame simit ring beside the tea
            fCyl(tx + 0.09f, 0.695f, tz + 0.02f, 0.19f, 0.045f, 0.19f, simitGold, spec = 0.12f)
            fCyl(tx + 0.09f, 0.702f, tz + 0.02f, 0.08f, 0.05f, 0.08f, teakCol, spec = 0.1f)
        }

        // 9. Foamy wake trail behind moving ferry
        if (v.currentSpeed > 0.4f) {
            for (w in 1..3) {
                val distBack = 5.1f + w * 2.2f + (timeSec * 1.5f % 1.2f)
                val wx = v.x - fwdX * distBack
                val wz = v.z - fwdZ * distBack
                val ww = width * (0.72f + w * 0.25f)
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(wx, -0.06f, wz, rotYDeg = rotY, sx = ww, sy = 0.05f, sz = 1.1f),
                    floatArrayOf(0.84f, 0.94f, 0.98f, 1f), specular = 0.25f, emission = 0.12f
                )
            }
        }

        // 10. Lowering wooden boarding ramp when docked/boarding
        if (v.rampOpen > 0.05f) {
            val rampLen = 2.4f * v.rampOpen
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(v.x, yBase + 0.14f, v.z - 2.6f - rampLen * 0.5f, sx = 1.32f, sy = 0.12f, sz = rampLen),
                woodLight, specular = 0.15f
            )
        }
    }

    private fun drawExpressTrain3D(
        vpMatrix: FloatArray,
        v: VehicleState,
        rotY: Float,
        fwdX: Float,
        fwdZ: Float,
        rightX: Float,
        rightZ: Float,
        width: Float,
        yBase: Float,
        timeSec: Float,
        cutawayRoof: Boolean,
        activeCarArea: TrainCarArea,
        diningServed: Boolean
    ) {
        val orientNavy = floatArrayOf(0.08f, 0.16f, 0.28f, 1f)
        val mahogany = floatArrayOf(0.42f, 0.20f, 0.14f, 1f)
        val creamBand = floatArrayOf(0.95f, 0.91f, 0.80f, 1f)
        val velvetRed = floatArrayOf(0.68f, 0.16f, 0.20f, 1f)
        val warmLamp = floatArrayOf(1.0f, 0.88f, 0.58f, 1f)
        val crimsonWheel = floatArrayOf(0.76f, 0.16f, 0.15f, 1f)

        fun tBox(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.3f, emit: Float = 0f) {
            val wx = v.x + fwdX * lz + rightX * lx
            val wz = v.z + fwdZ * lz + rightZ * lx
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(wx, yBase + ly, wz, rotYDeg = rotY, sx = sx, sy = sy, sz = sz),
                col, specular = spec, emission = emit
            )
        }

        fun tCyl(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, rotX: Float = 0f, rotZ: Float = 0f, spec: Float = 0.35f, emit: Float = 0f) {
            val wx = v.x + fwdX * lz + rightX * lx
            val wz = v.z + fwdZ * lz + rightZ * lx
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(wx, yBase + ly, wz, rotYDeg = rotY, rotXDeg = rotX, rotZDeg = rotZ, sx = sx, sy = sy, sz = sz),
                col, specular = spec, emission = emit
            )
        }

        // 1. Heritage Express Locomotive ahead (lz = +3.3 .. +6.1)
        tBox(0f, 0.08f, 4.7f, width * 0.96f, 0.32f, 3.0f, blackMat, spec = 0.4f)
        tCyl(0f, 0.85f, 4.8f, 1.48f, 2.35f, 1.48f, orientNavy, rotX = 90f, spec = 0.55f)
        // Brass boiler bands & locomotive cab
        tCyl(0f, 0.85f, 5.45f, 1.54f, 0.14f, 1.54f, goldMat, rotX = 90f, spec = 0.8f)
        tCyl(0f, 0.85f, 4.35f, 1.54f, 0.14f, 1.54f, goldMat, rotX = 90f, spec = 0.8f)
        tBox(0f, 1.05f, 3.55f, width * 0.92f, 1.45f, 0.95f, orientNavy, spec = 0.45f)
        tBox(0f, 1.82f, 3.55f, width * 0.98f, 0.14f, 1.05f, blackMat, spec = 0.35f)
        // Smokestack funnel & glowing brass headlamp
        tCyl(0f, 1.78f, 5.55f, 0.38f, 0.72f, 0.38f, blackMat, spec = 0.3f)
        tCyl(0f, 2.12f, 5.55f, 0.44f, 0.12f, 0.44f, goldMat, spec = 0.8f)
        tCyl(0f, 0.92f, 6.08f, 0.36f, 0.18f, 0.36f, warmLamp, rotX = 90f, spec = 0.9f, emit = 0.92f)
        // Steam puffs when accelerating or cruising
        if (v.currentSpeed > 0.2f || v.isPlayerControlled) {
            for (s in 0..2) {
                val p = (timeSec * 1.15f + s * 0.33f) % 1f
                val puffDist = 5.55f - p * 2.2f
                val sx = v.x + fwdX * puffDist
                val sz = v.z + fwdZ * puffDist
                val sy = yBase + 2.35f + p * 1.55f
                val r = 0.22f + p * 0.46f
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(sx, sy, sz, sx = r, sy = r * 0.8f, sz = r),
                    floatArrayOf(0.95f, 0.96f, 0.98f, 1f), specular = 0.04f, emission = 0.1f
                )
            }
        }

        // 2. Luxury Orient Express Passenger Coach (lz = -5.6 .. +2.8)
        tBox(0f, 0.08f, -1.4f, width, 0.34f, 8.6f, blackMat, spec = 0.35f)
        tBox(0f, 0.29f, -1.4f, width - 0.14f, 0.06f, 8.4f, woodDark, spec = 0.16f)
        // Lower mahogany coach panels + gold waist stripe
        for (side in floatArrayOf(-1f, 1f)) {
            val wx = side * (width * 0.5f - 0.06f)
            tBox(wx, 0.62f, -1.4f, 0.10f, 0.68f, 8.4f, orientNavy, spec = 0.38f)
            tBox(wx, 0.98f, -1.4f, 0.12f, 0.06f, 8.44f, goldMat, spec = 0.78f)
            // Upper cream window mullions
            for (pz in floatArrayOf(-5.4f, -3.5f, -1.5f, 0.5f, 2.5f)) {
                tBox(wx, 1.44f, pz, 0.11f, 0.94f, 0.14f, creamBand, spec = 0.3f)
            }
        }
        // Front & rear coach bulkheads
        tBox(0f, 1.12f, 2.75f, width - 0.12f, 1.56f, 0.12f, mahogany, spec = 0.28f)
        tBox(0f, 1.12f, -5.55f, width - 0.12f, 1.56f, 0.12f, mahogany, spec = 0.28f)

        // Subtle glass window panes along both sides
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        for (side in floatArrayOf(-1f, 1f)) {
            tBox(side * (width * 0.5f - 0.05f), 1.44f, -1.4f, 0.04f, 0.84f, 8.1f, floatArrayOf(0.86f, 0.94f, 0.98f, 0.22f), spec = 0.85f, emit = 0.14f)
        }
        GLES20.glDisable(GLES20.GL_BLEND)

        // 3. Coach Interior Zones:
        //    (a) Sleeping & Writing Compartment (lz = +0.5..+2.3)
        tBox(-0.68f, 0.70f, 1.55f, 0.62f, 0.16f, 1.40f, velvetRed, spec = 0.14f)
        tBox(0.68f, 0.70f, 1.55f, 0.62f, 0.16f, 1.40f, velvetRed, spec = 0.14f)
        tBox(0.68f, 0.72f, 0.68f, 0.52f, 0.06f, 0.44f, mahogany, spec = 0.28f)
        tCyl(0.76f, 0.86f, 0.68f, 0.10f, 0.18f, 0.10f, warmLamp, spec = 0.4f, emit = 0.72f)

        //    (b) Dining Car (lz = -2.6..-0.3)
        for (side in floatArrayOf(-1f, 1f)) {
            tBox(side * 0.66f, 0.68f, -1.45f, 0.58f, 0.14f, 1.65f, velvetRed, spec = 0.14f)
        }
        tBox(0.55f, 0.76f, -1.45f, 0.48f, 0.06f, 1.15f, creamBand, spec = 0.35f)
        tCyl(0.55f, 0.88f, -1.20f, 0.09f, 0.16f, 0.09f, warmLamp, spec = 0.5f, emit = 0.7f)
        if (diningServed) {
            tCyl(0.52f, 0.81f, -1.62f, 0.22f, 0.03f, 0.22f, whiteMat, spec = 0.5f)
            tCyl(0.52f, 0.88f, -1.42f, 0.07f, 0.12f, 0.07f, velvetRed, spec = 0.6f, emit = 0.15f)
        }

        //    (c) Panorama Observation Lounge (lz = -5.3..-3.2)
        tBox(0f, 0.70f, -4.45f, 1.65f, 0.16f, 0.62f, velvetRed, spec = 0.14f)
        tBox(-0.62f, 0.72f, -3.55f, 0.52f, 0.14f, 0.62f, velvetRed, spec = 0.14f)
        tBox(0.62f, 0.72f, -3.55f, 0.52f, 0.14f, 0.62f, velvetRed, spec = 0.14f)

        // Highlight active seat area gently with interior floor glow strip
        val glowLz = when (activeCarArea) {
            TrainCarArea.COMPARTMENT -> 1.45f
            TrainCarArea.DINING_CAR -> -1.45f
            TrainCarArea.PANORAMA_LOUNGE -> -4.25f
        }
        tBox(0f, 0.33f, glowLz, 0.72f, 0.02f, 1.45f, goldMat, spec = 0.5f, emit = 0.24f)

        // 4. Cutaway roof (removed when player is inside so compartment/dining seating is crystal clear)
        if (!cutawayRoof) {
            tBox(0f, 1.94f, -1.4f, width + 0.08f, 0.18f, 8.6f, creamBand, spec = 0.32f)
        } else {
            tBox(0f, 1.94f, 2.55f, width + 0.06f, 0.12f, 0.65f, creamBand, spec = 0.32f)
            tBox(0f, 1.94f, -5.35f, width + 0.06f, 0.12f, 0.65f, creamBand, spec = 0.32f)
        }

        // 5. Iron Railway Wheels along both sides
        for (side in floatArrayOf(-1.14f, 1.14f)) {
            for (az in floatArrayOf(-4.8f, -3.2f, -0.4f, 1.8f, 3.6f, 4.9f)) {
                tCyl(side, -0.10f, az, 0.46f, 0.14f, 0.46f, crimsonWheel, rotZ = 90f, spec = 0.4f)
            }
        }
    }

    private fun drawForeignArrivalZone(
        vpMatrix: FloatArray,
        route: InternationalTrainRoute,
        timeSec: Float
    ) {
        val cz = -72.0f
        val accent = GlMath.parseHexToRgba(route.accentHex)
        val cobblestone = when (route) {
            InternationalTrainRoute.SOFIA_BUCHAREST -> floatArrayOf(0.76f, 0.67f, 0.44f, 1f) // Sofia Jalti Paveta yellow brick tone
            InternationalTrainRoute.PARIS_MILAN -> floatArrayOf(0.48f, 0.49f, 0.52f, 1f)     // Parisian slate cobblestone
            InternationalTrainRoute.TBILISI_BAKU -> floatArrayOf(0.66f, 0.59f, 0.50f, 1f)    // Warm Caucasian tuff stone
            InternationalTrainRoute.VIENNA_BUDAPEST -> floatArrayOf(0.74f, 0.72f, 0.67f, 1f) // Imperial cream stone
        }
        val avenueStone = floatArrayOf(
            (cobblestone[0] * 0.84f).coerceIn(0f, 1f),
            (cobblestone[1] * 0.84f).coerceIn(0f, 1f),
            (cobblestone[2] * 0.84f).coerceIn(0f, 1f),
            1f
        )
        val creamStone = floatArrayOf(0.93f, 0.90f, 0.83f, 1f)
        val slateDark = floatArrayOf(0.24f, 0.27f, 0.33f, 1f)
        val warmGlow = floatArrayOf(1.0f, 0.86f, 0.56f, 1f)
        val brickWarm = floatArrayOf(0.72f, 0.34f, 0.24f, 1f)
        val parisGreen = floatArrayOf(0.14f, 0.38f, 0.28f, 1f)
        val copperGreen = floatArrayOf(0.24f, 0.50f, 0.44f, 1f)

        // Expanded European / Caucasian city district ground (-29..29, -93..-55)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.22f, -74.0f, sx = 58f, sy = 0.44f, sz = 38f),
            cobblestone, specular = 0.12f
        )
        // Walkable cobblestone promenade, grand central passage avenue, and upper cultural boulevard
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.01f, -70.9f, sx = 47f, sy = 0.04f, sz = 3.0f),
            avenueStone, specular = 0.14f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.01f, -74.9f, sx = 5.6f, sy = 0.04f, sz = 10.6f),
            avenueStone, specular = 0.14f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.01f, -78.4f, sx = 45f, sy = 0.04f, sz = 3.4f),
            avenueStone, specular = 0.14f
        )
        // Subtle curb borders along outer walkways
        for (edgeX in floatArrayOf(-24.2f, 24.2f)) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(edgeX, 0.14f, -77.0f, sx = 0.5f, sy = 0.28f, sz = 19.6f),
                sidewalkCol, specular = 0.08f
            )
        }

        // Waterfront river / sea edge behind monuments (Seine, Danube, Kura/Caspian)
        if (route != InternationalTrainRoute.SOFIA_BUCHAREST) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(0f, -0.25f, -90.8f, sx = 64f, sy = 0.32f, sz = 6.5f),
                seaCol, specular = 0.55f
            )
        }

        // Foreign railway track bed & station platform at z = -66.2
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.02f, -66.2f, sx = 58f, sy = 0.08f, sz = 3.0f),
            floatArrayOf(0.32f, 0.29f, 0.26f, 1f), specular = 0.06f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.05f, -65.55f, sx = 58f, sy = 0.06f, sz = 0.12f),
            metalCol, specular = 0.7f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.05f, -66.85f, sx = 58f, sy = 0.06f, sz = 0.12f),
            metalCol, specular = 0.7f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, 0.20f, -69.2f, sx = 34f, sy = 0.38f, sz = 2.6f),
            sidewalkCol, specular = 0.1f
        )

        // Literary Café Pavilion on the left (-9.5, -74.5) matching collision box (5.4 x 4.2)
        val cafeWall = when (route) {
            InternationalTrainRoute.SOFIA_BUCHAREST -> floatArrayOf(0.86f, 0.76f, 0.62f, 1f)
            InternationalTrainRoute.TBILISI_BAKU -> floatArrayOf(0.95f, 0.90f, 0.80f, 1f)
            else -> creamStone
        }
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(-9.5f, 2.2f, -74.5f, sx = 5.4f, sy = 4.4f, sz = 4.2f),
            cafeWall, specular = 0.16f
        )
        when (route) {
            InternationalTrainRoute.SOFIA_BUCHAREST -> {
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(-9.5f, 5.2f, -74.5f, sx = 6.0f, sy = 1.9f, sz = 4.8f), brickWarm, specular = 0.25f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-9.5f, 2.3f, -72.35f, sx = 2.4f, sy = 1.7f, sz = 0.12f), warmGlow, specular = 0.6f, emission = 0.45f)
            }
            InternationalTrainRoute.TBILISI_BAKU -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-9.5f, 4.6f, -74.5f, sx = 5.8f, sy = 0.55f, sz = 4.6f), brickWarm, specular = 0.25f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-9.5f, 3.3f, -72.05f, sx = 4.9f, sy = 0.95f, sz = 0.9f), floatArrayOf(0.18f, 0.58f, 0.64f, 1f), specular = 0.25f)
            }
            InternationalTrainRoute.VIENNA_BUDAPEST -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-9.5f, 4.65f, -74.5f, sx = 5.8f, sy = 0.6f, sz = 4.6f), copperGreen, specular = 0.35f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(-9.5f, 2.8f, -72.25f, sx = 1.0f, sy = 0.85f, sz = 0.35f), warmGlow, specular = 0.9f, emission = 0.6f)
                for (colX in floatArrayOf(-11.4f, -7.6f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(colX, 2.2f, -72.2f, sx = 0.32f, sy = 4.4f, sz = 0.32f), whiteMat, specular = 0.3f)
                }
            }
            InternationalTrainRoute.PARIS_MILAN -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-9.5f, 4.65f, -74.5f, sx = 5.8f, sy = 0.65f, sz = 4.6f), slateDark, specular = 0.3f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-9.5f, 3.65f, -72.3f, sx = 4.2f, sy = 0.42f, sz = 0.16f), floatArrayOf(0.14f, 0.16f, 0.18f, 1f), specular = 0.4f)
            }
        }
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(-9.5f, 2.4f, -71.95f, sx = 4.8f, sy = 0.16f, sz = 1.2f),
            accent, specular = 0.25f
        )
        // Café front door glow + terrace tables
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(-9.5f, 1.0f, -72.36f, sx = 1.05f, sy = 2.0f, sz = 0.08f),
            floatArrayOf(0.32f, 0.20f, 0.14f, 1f), specular = 0.2f
        )
        for (cx in floatArrayOf(-10.8f, -8.2f)) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(cx, 0.42f, -71.6f, sx = 0.60f, sy = 0.65f, sz = 0.60f), whiteMat)
        }

        // Foreign Publishing House Pavilion on the right (9.5, -74.5) matching collision box (5.6 x 4.4)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(9.5f, 2.8f, -74.5f, sx = 5.6f, sy = 5.6f, sz = 4.4f),
            creamStone, specular = 0.2f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(9.5f, 5.85f, -74.5f, sx = 6.0f, sy = 0.7f, sz = 4.8f),
            if (route == InternationalTrainRoute.VIENNA_BUDAPEST) copperGreen else slateDark, specular = 0.35f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(9.5f, 4.9f, -72.25f, sx = 4.2f, sy = 0.45f, sz = 0.22f),
            goldMat, specular = 0.85f, emission = 0.32f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(9.5f, 1.05f, -72.26f, sx = 1.15f, sy = 2.1f, sz = 0.08f),
            floatArrayOf(0.28f, 0.22f, 0.16f, 1f), specular = 0.25f
        )

        // Data-driven walkable passage arch + bakery, gift shop, bookstore, and gallery
        for (spot in foreignSpotsForRoute(route)) {
            when (spot.category) {
                FerrySpotCategory.STEPS -> {
                    // Open-floor walkable arch connecting station promenade straight to back cultural boulevard
                    val archWall = parseGlHex(spot.wallHex, creamStone)
                    val archRoof = parseGlHex(spot.roofHex, accent)
                    for (px in floatArrayOf(spot.x - 2.35f, spot.x + 2.35f)) {
                        shader.drawMesh(
                            meshes.cube, vpMatrix,
                            shader.buildModelMatrix(px, 2.0f, spot.z, sx = 0.65f, sy = 4.0f, sz = 2.8f),
                            archWall, specular = 0.18f
                        )
                        shader.drawMesh(
                            meshes.cube, vpMatrix,
                            shader.buildModelMatrix(px, 4.1f, spot.z, sx = 0.85f, sy = 0.32f, sz = 3.0f),
                            archRoof, specular = 0.28f
                        )
                    }
                    // Overhead arch beam (y = 3.9..4.6 so players walk completely underneath)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(spot.x, 4.15f, spot.z, sx = 5.5f, sy = 0.62f, sz = 2.6f),
                        archRoof, specular = 0.3f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(spot.x, 4.55f, spot.z, sx = 3.8f, sy = 0.22f, sz = 2.0f),
                        goldMat, specular = 0.78f, emission = 0.28f
                    )
                    // Hanging warm arch lantern
                    shader.drawMesh(
                        meshes.sphere, vpMatrix,
                        shader.buildModelMatrix(spot.x, 3.65f, spot.z, sx = 0.42f, sy = 0.48f, sz = 0.42f),
                        warmGlow, specular = 0.85f, emission = 0.7f
                    )
                }
                FerrySpotCategory.BAKERY,
                FerrySpotCategory.MUSIC_SHOP,
                FerrySpotCategory.BOOKSTORE,
                FerrySpotCategory.GALLERY -> {
                    drawForeignVenueBuilding3D(vpMatrix, spot, warmGlow)
                }
                else -> Unit // Cafe, publisher & center monument drawn with custom iconic geometry
            }
        }

        // Vintage European / Caucasian Street Lamps along lower promenade and upper cultural boulevard
        for (lx in floatArrayOf(-14.2f, -4.6f, 4.6f, 14.2f)) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(lx, 1.9f, -71.3f, sx = 0.14f, sy = 3.8f, sz = 0.14f), blackMat, specular = 0.5f)
            shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(lx, 3.9f, -71.3f, sx = 0.34f, sy = 0.40f, sz = 0.34f), warmGlow, specular = 0.8f, emission = 0.65f)
        }
        for (lx in floatArrayOf(-19.5f, -7.8f, 7.8f, 19.5f)) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(lx, 1.9f, -78.1f, sx = 0.14f, sy = 3.8f, sz = 0.14f), blackMat, specular = 0.5f)
            shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(lx, 3.9f, -78.1f, sx = 0.32f, sy = 0.38f, sz = 0.32f), warmGlow, specular = 0.8f, emission = 0.60f)
        }

        // Iconic Country Landmarks (center at z = -82.2) & Flanking Cultural Monuments (x = ±21.2, clear of boulevard)
        when (route) {
            InternationalTrainRoute.PARIS_MILAN -> {
                val iron = floatArrayOf(0.32f, 0.29f, 0.27f, 1f)
                for (lx in floatArrayOf(-2.0f, 2.0f)) {
                    for (lz in floatArrayOf(-1.8f, 1.8f)) {
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(lx, 2.4f, -82.2f + lz, sx = 0.78f, sy = 4.8f, sz = 0.78f), iron, specular = 0.4f)
                    }
                }
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 4.9f, -82.2f, sx = 4.4f, sy = 0.55f, sz = 4.2f), iron, specular = 0.45f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 8.2f, -82.2f, sx = 2.9f, sy = 0.45f, sz = 2.9f), iron, specular = 0.45f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(0f, 11.6f, -82.2f, sx = 3.2f, sy = 13.0f, sz = 3.2f), iron, specular = 0.5f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(0f, 18.2f, -82.2f, sx = 0.68f, sy = 0.68f, sz = 0.68f), warmGlow, specular = 0.9f, emission = 0.75f + sin(timeSec * 2.5f) * 0.2f)

                // Left flank: Green Seine Bouquinistes Bookstall (-21.2, -82.4)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-21.2f, 0.72f, -82.4f, sx = 3.0f, sy = 1.4f, sz = 1.4f), parisGreen, specular = 0.22f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-21.2f, 1.55f, -82.4f, sx = 3.1f, sy = 0.14f, sz = 1.6f), parisGreen, specular = 0.3f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-21.2f, 1.15f, -81.6f, sx = 2.2f, sy = 0.28f, sz = 0.2f), goldMat, specular = 0.4f)
                // Right flank: Art Nouveau Paris Metro Archway (+21.2, -82.4)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(19.9f, 1.6f, -82.4f, sx = 0.24f, sy = 3.2f, sz = 0.24f), parisGreen, specular = 0.35f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(22.5f, 1.6f, -82.4f, sx = 0.24f, sy = 3.2f, sz = 0.24f), parisGreen, specular = 0.35f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(21.2f, 3.3f, -82.4f, sx = 3.2f, sy = 0.55f, sz = 0.35f), goldMat, specular = 0.65f, emission = 0.28f)
            }
            InternationalTrainRoute.VIENNA_BUDAPEST -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 3.0f, -82.2f, sx = 8.4f, sy = 6.0f, sz = 4.6f), creamStone, specular = 0.22f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 6.4f, -82.2f, sx = 9.0f, sy = 0.9f, sz = 5.0f), copperGreen, specular = 0.3f)
                for (px in floatArrayOf(-3.2f, -1.6f, 0f, 1.6f, 3.2f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(px, 2.4f, -79.7f, sx = 0.36f, sy = 4.8f, sz = 0.36f), whiteMat, specular = 0.35f)
                }
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 7.2f, -79.9f, sx = 4.2f, sy = 0.8f, sz = 0.4f), goldMat, specular = 0.8f, emission = 0.25f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(-3.2f, 11.4f, -84.2f, sx = 2.0f, sy = 9.5f, sz = 2.0f), slateDark, specular = 0.35f)

                // Left flank: Historic Ringstrasse Tramcar (-21.2, -82.4)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-21.2f, 1.35f, -82.4f, sx = 3.8f, sy = 2.2f, sz = 1.9f), floatArrayOf(0.88f, 0.22f, 0.18f, 1f), specular = 0.3f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-21.2f, 2.55f, -82.4f, sx = 3.9f, sy = 0.4f, sz = 2.0f), whiteMat, specular = 0.2f)
                // Right flank: Fisherman's Bastion turret (+21.2, -82.4)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(21.2f, 1.4f, -82.4f, sx = 3.8f, sy = 2.8f, sz = 3.0f), creamStone, specular = 0.22f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(21.2f, 3.9f, -82.4f, sx = 1.8f, sy = 4.8f, sz = 1.8f), whiteMat, specular = 0.25f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(21.2f, 7.2f, -82.4f, sx = 2.1f, sy = 2.2f, sz = 2.1f), brickWarm, specular = 0.3f)
            }
            InternationalTrainRoute.SOFIA_BUCHAREST -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 2.8f, -82.2f, sx = 7.0f, sy = 5.6f, sz = 4.8f), creamStone, specular = 0.18f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(0f, 6.8f, -82.2f, sx = 3.8f, sy = 3.6f, sz = 3.8f), goldMat, specular = 0.85f, emission = 0.24f)
                for (sx in floatArrayOf(-2.8f, 2.8f)) {
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(sx, 5.4f, -81.0f, sx = 1.8f, sy = 1.8f, sz = 1.8f), copperGreen, specular = 0.4f)
                }
                // Left flank: Ivan Vazov National Theatre facade (-21.2, -82.4)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-21.2f, 2.2f, -82.4f, sx = 4.0f, sy = 4.4f, sz = 3.2f), brickWarm, specular = 0.18f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(-21.2f, 5.1f, -82.4f, sx = 3.8f, sy = 1.6f, sz = 3.0f), creamStone, specular = 0.25f)
                // Right flank: Bucharest Arcul de Triumf (+21.2, -82.4)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(20.0f, 2.6f, -82.4f, sx = 1.2f, sy = 5.2f, sz = 2.0f), creamStone, specular = 0.2f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(22.4f, 2.6f, -82.4f, sx = 1.2f, sy = 5.2f, sz = 2.0f), creamStone, specular = 0.2f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(21.2f, 5.4f, -82.4f, sx = 4.0f, sy = 1.4f, sz = 2.2f), creamStone, specular = 0.24f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(21.2f, 6.2f, -82.4f, sx = 4.2f, sy = 0.35f, sz = 2.3f), goldMat, specular = 0.6f)
            }
            InternationalTrainRoute.TBILISI_BAKU -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 2.6f, -82.2f, sx = 7.2f, sy = 5.2f, sz = 4.6f), floatArrayOf(0.68f, 0.58f, 0.46f, 1f), specular = 0.12f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-3.2f, 4.2f, -80.8f, sx = 1.6f, sy = 8.4f, sz = 1.6f), floatArrayOf(0.64f, 0.52f, 0.40f, 1f), specular = 0.15f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(-3.2f, 8.9f, -80.8f, sx = 1.9f, sy = 1.6f, sz = 1.9f), brickWarm, specular = 0.25f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.1f, 3.4f, -79.8f, sx = 3.2f, sy = 0.35f, sz = 1.1f), floatArrayOf(0.24f, 0.58f, 0.64f, 1f), specular = 0.3f)

                // Left flank: Abanotubani Brick Sulfur Bath Domes (-21.2, -82.4)
                for ((dx, dy) in listOf(-22.0f to 1.6f, -20.0f to 1.3f)) {
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(dx, dy, -82.4f, sx = 2.1f, sy = 1.9f, sz = 2.1f), brickWarm, specular = 0.15f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(dx, dy + 1.1f, -82.4f, sx = 0.45f, sy = 0.5f, sz = 0.45f), creamStone)
                }
                val steamRise = (timeSec * 0.7f) % 1.4f
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(-22.0f, 3.2f + steamRise, -82.4f, sx = 0.48f, sy = 0.48f, sz = 0.48f), floatArrayOf(0.95f, 0.96f, 0.98f, 0.55f))
                // Right flank: Baku Maiden Tower (+21.2, -82.4)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(21.2f, 3.4f, -82.4f, sx = 2.6f, sy = 6.8f, sz = 2.6f), floatArrayOf(0.84f, 0.74f, 0.56f, 1f), specular = 0.18f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(21.2f, 6.9f, -82.4f, sx = 2.85f, sy = 0.45f, sz = 2.85f), floatArrayOf(0.72f, 0.62f, 0.46f, 1f), specular = 0.2f)
            }
        }
        // Corner ornamental boulevard trees outside walking lanes
        for ((tx, tz) in listOf(-24.0f to -74.5f, 24.0f to -74.5f, -7.2f to -84.2f, 7.2f to -84.2f)) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(tx, 1.2f, tz, sx = 0.28f, sy = 2.4f, sz = 0.28f), trunkCol)
            shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(tx, 3.0f, tz, sx = 1.9f, sy = 1.8f, sz = 1.9f), greenPlant)
        }
    }

    private fun drawForeignVenueBuilding3D(
        vpMatrix: FloatArray,
        spot: ForeignDistrictSpot,
        warmGlow: FloatArray
    ) {
        val wallCol = parseGlHex(spot.wallHex, whiteMat)
        val roofCol = parseGlHex(spot.roofHex, brickWarmFallback())
        val awningCol = spot.awningHex?.let { parseGlHex(it, goldMat) }
        val h = spot.height
        val frontZ = spot.z + spot.depth * 0.5f // Faces +Z toward station/boulevard

        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(spot.x, h * 0.5f, spot.z, sx = spot.width, sy = h, sz = spot.depth),
            wallCol, specular = 0.14f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(spot.x, h + 0.28f, spot.z, sx = spot.width + 0.35f, sy = 0.56f, sz = spot.depth + 0.35f),
            roofCol, specular = 0.26f
        )
        // Front illuminated door facing +Z
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(spot.x, 1.0f, frontZ + 0.04f, sx = 1.05f, sy = 2.0f, sz = 0.08f),
            floatArrayOf(0.28f, 0.19f, 0.13f, 1f), specular = 0.2f
        )
        // Signboard above entrance
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(spot.x, h - 0.55f, frontZ + 0.10f, sx = (spot.width * 0.72f).coerceAtMost(3.4f), sy = 0.36f, sz = 0.12f),
            roofCol, specular = 0.35f
        )
        if (awningCol != null) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(spot.x, 2.25f, frontZ + 0.42f, sx = spot.width * 0.86f, sy = 0.15f, sz = 0.85f),
                awningCol, specular = 0.16f
            )
        }
        // Glowing storefront windows flanking the door
        for (wxOff in floatArrayOf(-1.25f, 1.25f)) {
            if (spot.width >= 3.8f) {
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(spot.x + wxOff, 1.35f, frontZ + 0.04f, sx = 0.82f, sy = 1.1f, sz = 0.08f),
                    warmGlow, specular = 0.7f, emission = 0.42f
                )
            }
        }
        // Subtle sidewalk planter beside door
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(spot.x - spot.width * 0.4f, 0.25f, frontZ + 0.34f, sx = 0.46f, sy = 0.5f, sz = 0.46f),
            brickWarmFallback(), specular = 0.1f
        )
        shader.drawMesh(
            meshes.sphere, vpMatrix,
            shader.buildModelMatrix(spot.x - spot.width * 0.4f, 0.65f, frontZ + 0.34f, sx = 0.42f, sy = 0.42f, sz = 0.42f),
            greenPlant, specular = 0.08f
        )
    }

    private fun brickWarmFallback(): FloatArray = floatArrayOf(0.68f, 0.34f, 0.24f, 1f)

    fun drawHomeLotAndArchitecture(
        vpMatrix: FloatArray,
        floorStyle: HomeFloorStyle,
        wallStyle: HomeWallStyle,
        walls: List<HomeWallSegment>,
        wallVisibility: WallVisibilityMode,
        isBuildMode: Boolean,
        camX: Float,
        camZ: Float,
        homeTier: Int = 1,
        timeSec: Float = 0f,
        timeMood: TimeMood = TimeMood.MORNING,
        doorOpenAngles: Map<String, Float> = emptyMap(),
        showExteriorRoof: Boolean = false
    ) {
        val isEveningOrNight = timeMood == TimeMood.NIGHT || timeMood == TimeMood.GOLDEN
        val windowGlow = if (timeMood == TimeMood.NIGHT) 0.56f else if (timeMood == TimeMood.GOLDEN) 0.28f else 0.08f
        val glassActive = if (timeMood == TimeMood.NIGHT) floatArrayOf(0.98f, 0.85f, 0.52f, 0.56f) else glassTint
        val frameBronze = floatArrayOf(0.24f, 0.20f, 0.17f, 1f)
        val warmLampGlow = floatArrayOf(1.0f, 0.89f, 0.62f, 1f)
        val roofTerracotta = floatArrayOf(0.68f, 0.30f, 0.20f, 1f)
        val roofTrimCol = floatArrayOf(0.92f, 0.89f, 0.82f, 1f)
        val hedgeGreen = floatArrayOf(0.21f, 0.43f, 0.24f, 1f)
        val stoneCol = floatArrayOf(0.78f, 0.75f, 0.69f, 1f)

        // Raised concrete/stone architectural plinth & foundation slab
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(HOME_LOT_CENTER_X, -0.09f, HOME_LOT_CENTER_Z, sx = HOME_LOT_WIDTH + 0.8f, sy = 0.22f, sz = HOME_LOT_DEPTH + 0.8f),
            stoneCol, specular = 0.10f
        )
        // Subtle perimeter stone curb under the house footprint (gx 1..8, gz 1..6)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.01f, 0f, sx = HOME_TILE_SIZE * 8.14f, sy = 0.10f, sz = HOME_TILE_SIZE * 6.14f),
            floatArrayOf(0.60f, 0.57f, 0.52f, 1f), specular = 0.12f
        )

        val floorStyleOverride = floorStyle != HomeFloorStyle.OAK_PARQUET
        val overrideA = GlMath.parseHexToRgba(floorStyle.primaryHex)
        val overrideB = GlMath.parseHexToRgba(floorStyle.altHex)

        // 10x8 Room-aware Floor Tiles (Parquet in Salon/Bedroom, Marble in Bath, Ceramic in Kitchen, Terracotta on Balcony)
        for (gx in 0 until HOME_GRID_COLS) {
            for (gz in 0 until HOME_GRID_ROWS) {
                val (tx, tz) = homeGridToWorld(gx, gz)
                val zone = homeRoomZoneAt(gx, gz)
                val isYard = zone == HomeRoomZone.YARD
                val useOverride = floorStyleOverride && (zone == HomeRoomZone.LIVING || zone == HomeRoomZone.BEDROOM)
                val colA = if (useOverride) overrideA else GlMath.parseHexToRgba(zone.floorPrimaryHex)
                val colB = if (useOverride) overrideB else GlMath.parseHexToRgba(zone.floorAltHex)
                val tileCol = when {
                    isYard -> if ((gx + gz) % 2 == 0) grassDarkCol else grassCol
                    (gx + gz) % 2 == 0 -> colA
                    else -> colB
                }
                val tileSize = if (isBuildMode) HOME_TILE_SIZE * 0.94f else HOME_TILE_SIZE * 0.996f
                val tileY = if (zone == HomeRoomZone.BALCONY || zone == HomeRoomZone.PORCH) 0.045f else 0.03f
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(tx, tileY, tz, sx = tileSize, sy = 0.05f, sz = tileSize),
                    tileCol, specular = zone.floorSpec
                )
                // Subtle plank/grout relief stripes on interior hardwood & marble rooms
                if (!isBuildMode && (zone == HomeRoomZone.LIVING || zone == HomeRoomZone.BEDROOM)) {
                    val plankCol = GlMath.shadeRgba(tileCol, 0.90f)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(tx, tileY + 0.027f, tz - 0.42f, sx = tileSize * 0.98f, sy = 0.008f, sz = 0.025f),
                        plankCol, specular = 0.16f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(tx, tileY + 0.027f, tz + 0.16f, sx = tileSize * 0.98f, sy = 0.008f, sz = 0.025f),
                        plankCol, specular = 0.16f
                    )
                }
            }
        }

        // Exterior Garden Entry Path, Porch Steps, Low Hedges & Brass Mailbox
        val frontDoorWorldX = -0.825f
        for (stepIdx in 0..2) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(frontDoorWorldX, 0.02f - stepIdx * 0.015f, 6.72f + stepIdx * 0.46f, sx = 1.68f, sy = 0.06f, sz = 0.34f),
                stoneCol, specular = 0.12f
            )
        }
        // Low manicured garden hedges framing north & side yards
        for (hx in floatArrayOf(-7.45f, -5.8f, 3.6f, 5.2f)) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(hx, 0.34f, 6.85f, sx = 1.25f, sy = 0.56f, sz = 0.52f),
                hedgeGreen, specular = 0.04f
            )
        }
        // Classic Moda Mailbox by front path
        shader.drawMesh(
            meshes.cylinder, vpMatrix,
            shader.buildModelMatrix(frontDoorWorldX + 1.48f, 0.52f, 6.95f, sx = 0.08f, sy = 1.0f, sz = 0.08f),
            frameBronze, specular = 0.55f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(frontDoorWorldX + 1.48f, 1.04f, 6.95f, sx = 0.28f, sy = 0.22f, sz = 0.40f),
            floatArrayOf(0.18f, 0.30f, 0.42f, 1f), specular = 0.45f
        )

        // Balcony (gx 1..3, gz 7) Glass & Wrought-Iron Railing with Brass Handrail
        val balMinX = -6.60f
        val balMaxX = -1.65f
        val balFrontZ = 6.56f
        val balCenterX = (balMinX + balMaxX) * 0.5f
        val balWidth = balMaxX - balMinX
        // Corner & mid iron posts
        for (px in floatArrayOf(balMinX + 0.06f, -4.95f, -3.30f, balMaxX - 0.06f)) {
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(px, 0.54f, balFrontZ, sx = 0.08f, sy = 0.98f, sz = 0.08f),
                frameBronze, specular = 0.55f
            )
        }
        // West side railing connecting back to house wall
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(balMinX + 0.06f, 0.54f, 5.75f, sx = 0.08f, sy = 0.98f, sz = 0.08f),
            frameBronze, specular = 0.55f
        )
        // Top brass handrail
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(balCenterX, 1.04f, balFrontZ, sx = balWidth, sy = 0.07f, sz = 0.11f),
            goldMat, specular = 0.78f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(balMinX + 0.06f, 1.04f, 5.75f, sx = 0.11f, sy = 0.07f, sz = 1.68f),
            goldMat, specular = 0.78f
        )
        // Frosted balcony glass panels
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(balCenterX, 0.54f, balFrontZ, sx = balWidth - 0.16f, sy = 0.86f, sz = 0.04f),
            floatArrayOf(0.72f, 0.89f, 0.95f, 0.36f), specular = 0.88f
        )
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(balMinX + 0.06f, 0.54f, 5.75f, sx = 0.04f, sy = 0.86f, sz = 1.54f),
            floatArrayOf(0.72f, 0.89f, 0.95f, 0.36f), specular = 0.88f
        )
        GLES20.glDisable(GLES20.GL_BLEND)

        // 3D Walls, Hinged Doors, and Framed Windows with Sims 4 Cutaway
        val wallCol = GlMath.parseHexToRgba(wallStyle.wallHex)
        val trimCol = GlMath.parseHexToRgba(wallStyle.trimHex)
        val camVecX = camX - HOME_LOT_CENTER_X
        val camVecZ = camZ - HOME_LOT_CENTER_Z

        for (w in walls) {
            val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
            val rotY = if (w.orientation == WallOrientation.NORTH) 0f else 90f

            val dot = (wx - HOME_LOT_CENTER_X) * camVecX + (wz - HOME_LOT_CENTER_Z) * camVecZ
            val isOuterWall = w.gridZ == 1 || w.gridZ == 7 || w.gridX == 1 || w.gridX == 9
            val isFrontFacingCam = dot > 10.5f

            val wallH = when (wallVisibility) {
                WallVisibilityMode.FULL -> 2.85f
                WallVisibilityMode.DOWN -> 0.42f
                WallVisibilityMode.CUTAWAY -> if (isFrontFacingCam && isOuterWall) 0.52f else if (isFrontFacingCam && dot > 18.0f) 0.52f else 2.85f
            }

            if (wallH < 0.7f) {
                // Cutaway low wall rim (doors show wood threshold clearly so rooms stay unmistakable)
                val rimCol = if (w.kind == WallKind.DOOR) woodDark else wallCol
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(wx, wallH * 0.5f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.10f, sy = wallH, sz = 0.16f),
                    rimCol, specular = 0.12f
                )
                continue
            }

            val dxSign = if (w.orientation == WallOrientation.NORTH) 1f else 0f
            val dzSign = if (w.orientation == WallOrientation.WEST) 1f else 0f

            when (w.kind) {
                WallKind.SOLID -> {
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH * 0.5f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.10f, sy = wallH, sz = 0.16f),
                        wallCol, specular = 0.08f
                    )
                    // Baseboard trim
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.12f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.12f, sy = 0.18f, sz = 0.20f),
                        trimCol, specular = 0.16f
                    )
                    // Crown molding near ceiling line
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.08f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.12f, sy = 0.14f, sz = 0.20f),
                        roofTrimCol, specular = 0.18f
                    )
                }

                WallKind.DOOR -> {
                    val sideW = 0.34f
                    val pillarX = HOME_TILE_SIZE * 0.5f - sideW * 0.5f
                    val openFrac = (doorOpenAngles[w.id] ?: 0f).coerceIn(0f, 1f)
                    val isExteriorDoor = w.gridZ == 7 || w.gridZ == 1 || w.gridX == 1 || w.gridX == 9

                    // Left & right wall pillars
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx - pillarX * dxSign, wallH * 0.5f, wz - pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx + pillarX * dxSign, wallH * 0.5f, wz + pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    // Top header + crown trim
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.34f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.06f, sy = 0.68f, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.08f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.10f, sy = 0.14f, sz = 0.20f),
                        roofTrimCol, specular = 0.18f
                    )
                    // Door wooden casing jambs + threshold + lintel
                    val frameW = 0.06f
                    val jambOffset = 0.49f
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx - jambOffset * dxSign, 1.09f, wz - jambOffset * dzSign, rotYDeg = rotY, sx = frameW, sy = 2.18f, sz = 0.21f),
                        frameBronze, specular = 0.28f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx + jambOffset * dxSign, 1.09f, wz + jambOffset * dzSign, rotYDeg = rotY, sx = frameW, sy = 2.18f, sz = 0.21f),
                        frameBronze, specular = 0.28f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 2.16f, wz, rotYDeg = rotY, sx = 1.08f, sy = 0.09f, sz = 0.22f),
                        frameBronze, specular = 0.28f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.045f, wz, rotYDeg = rotY, sx = 1.02f, sy = 0.05f, sz = 0.20f),
                        stoneCol, specular = 0.24f
                    )

                    // Hinged Door Leaf pivoting around its left jamb (smooth 0° -> 88° open swing!)
                    val doorW = 0.92f
                    val doorSwingRad = openFrac * (88f * PI.toFloat() / 180f)
                    val baseRad = rotY * PI.toFloat() / 180f
                    val leafRotDeg = rotY - openFrac * 88f
                    // Compute hinge world position at (-0.46, 0) in wall-local coords
                    val bc = cos(baseRad); val bs = sin(baseRad)
                    val hingeX = wx + (-0.46f) * bc
                    val hingeZ = wz - (-0.46f) * bs
                    // Leaf center sits +0.46m along rotated leaf axis from hinge
                    val lc = cos(baseRad - doorSwingRad); val ls = sin(baseRad - doorSwingRad)
                    val leafX = hingeX + (doorW * 0.5f) * lc
                    val leafZ = hingeZ - (doorW * 0.5f) * ls
                    val doorCol = if (isExteriorDoor) floatArrayOf(0.32f, 0.20f, 0.13f, 1f) else floatArrayOf(0.52f, 0.36f, 0.24f, 1f)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(leafX, 1.09f, leafZ, rotYDeg = leafRotDeg, sx = doorW, sy = 2.08f, sz = 0.07f),
                        doorCol, specular = 0.26f
                    )
                    // Recessed decorative panel or glass inset on exterior/balcony doors
                    if (isExteriorDoor) {
                        GLES20.glEnable(GLES20.GL_BLEND)
                        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                        shader.drawMesh(
                            meshes.cube, vpMatrix,
                            shader.buildModelMatrix(leafX, 1.48f, leafZ, rotYDeg = leafRotDeg, sx = 0.56f, sy = 0.80f, sz = 0.085f),
                            glassActive, specular = 0.9f, emission = windowGlow
                        )
                        GLES20.glDisable(GLES20.GL_BLEND)
                    } else {
                        shader.drawMesh(
                            meshes.cube, vpMatrix,
                            shader.buildModelMatrix(leafX, 1.44f, leafZ, rotYDeg = leafRotDeg, sx = 0.58f, sy = 0.72f, sz = 0.082f),
                            GlMath.shadeRgba(doorCol, 0.86f), specular = 0.22f
                        )
                    }
                    // Brass lever handles on both sides of door leaf
                    val handleOffAlong = 0.32f
                    val handleX = leafX + handleOffAlong * lc
                    val handleZ = leafZ - handleOffAlong * ls
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(handleX, 1.00f, handleZ, rotYDeg = leafRotDeg, sx = 0.14f, sy = 0.045f, sz = 0.18f),
                        goldMat, specular = 0.88f
                    )

                    // Exterior warm porch sconces beside the main front door (gx=4, gz=7, NORTH)
                    if (w.gridX == 4 && w.gridZ == 7 && w.orientation == WallOrientation.NORTH) {
                        for (side in floatArrayOf(-0.68f, 0.68f)) {
                            shader.drawMesh(
                                meshes.cube, vpMatrix,
                                shader.buildModelMatrix(wx + side, 1.92f, wz + 0.14f, sx = 0.12f, sy = 0.24f, sz = 0.12f),
                                frameBronze, specular = 0.55f
                            )
                            shader.drawMesh(
                                meshes.sphere, vpMatrix,
                                shader.buildModelMatrix(wx + side, 1.92f, wz + 0.18f, sx = 0.14f, sy = 0.18f, sz = 0.14f),
                                warmLampGlow, specular = 0.4f, emission = if (isEveningOrNight) 0.90f else 0.15f
                            )
                        }
                    }
                }

                WallKind.WINDOW -> {
                    // Bottom sill wall + top header + side pillars + molding
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.44f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.08f, sy = 0.88f, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.12f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.12f, sy = 0.18f, sz = 0.20f),
                        trimCol, specular = 0.16f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.34f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.08f, sy = 0.68f, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, wallH - 0.08f, wz, rotYDeg = rotY, sx = HOME_TILE_SIZE + 0.12f, sy = 0.14f, sz = 0.20f),
                        roofTrimCol, specular = 0.18f
                    )
                    val sideW = 0.28f
                    val pillarX = HOME_TILE_SIZE * 0.5f - sideW * 0.5f
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx - pillarX * dxSign, wallH * 0.5f, wz - pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx + pillarX * dxSign, wallH * 0.5f, wz + pillarX * dzSign, rotYDeg = rotY, sx = sideW, sy = wallH, sz = 0.16f),
                        wallCol
                    )
                    // Protruding exterior windowsill + window outer frame + cross mullions
                    val winW = HOME_TILE_SIZE - 0.56f
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 0.89f, wz, rotYDeg = rotY, sx = winW + 0.14f, sy = 0.07f, sz = 0.26f),
                        stoneCol, specular = 0.22f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 2.15f, wz, rotYDeg = rotY, sx = winW + 0.08f, sy = 0.07f, sz = 0.20f),
                        frameBronze, specular = 0.35f
                    )
                    // Mullion crossbars (vertical + horizontal)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.52f, wz, rotYDeg = rotY, sx = 0.05f, sy = 1.26f, sz = 0.10f),
                        frameBronze, specular = 0.35f
                    )
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.52f, wz, rotYDeg = rotY, sx = winW, sy = 0.05f, sz = 0.10f),
                        frameBronze, specular = 0.35f
                    )
                    // Sky-reflective translucent glass pane (glows warmly at Golden/Night)
                    GLES20.glEnable(GLES20.GL_BLEND)
                    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                    shader.drawMesh(
                        meshes.cube, vpMatrix,
                        shader.buildModelMatrix(wx, 1.52f, wz, rotYDeg = rotY, sx = winW, sy = 1.26f, sz = 0.045f),
                        glassActive, specular = 0.92f, emission = windowGlow
                    )
                    GLES20.glDisable(GLES20.GL_BLEND)
                }
            }
        }

        // Exterior corner trim pilasters wrapping outer house corners
        for (cx in floatArrayOf(-6.60f, 6.60f)) {
            for (cz in floatArrayOf(-4.95f, 4.95f)) {
                val hPilaster = if (wallVisibility == WallVisibilityMode.DOWN) 0.44f else 2.86f
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(cx, hPilaster * 0.5f, cz, sx = 0.24f, sy = hPilaster, sz = 0.24f),
                    roofTrimCol, specular = 0.22f
                )
            }
        }

        // Warm Ceiling Pendant Lights in every interior room (hidden when exterior roof covers the house)
        if (!showExteriorRoof && wallVisibility != WallVisibilityMode.DOWN) {
            val roomLamps = arrayOf(
                -4.1f to 2.5f,   // Salon
                -0.8f to 2.5f,   // Koridor
                3.3f to 2.5f,    // Mutfak
                -3.3f to -2.5f,  // Yatak Odası
                3.3f to -2.5f    // Banyo
            )
            val bulbEm = if (timeMood == TimeMood.NIGHT) 0.95f else if (timeMood == TimeMood.GOLDEN) 0.58f else 0.22f
            for ((lx, lz) in roomLamps) {
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(lx, 2.52f, lz, sx = 0.26f, sy = 0.16f, sz = 0.26f),
                    warmLampGlow, specular = 0.35f, emission = bulbEm
                )
            }
        }

        // Complete Overhanging Architectural Terracotta Roof + Chimney in FULL mode when viewed from outside
        if (showExteriorRoof) {
            // White cornice eaves
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(0f, 2.94f, 0f, sx = HOME_TILE_SIZE * 8.45f, sy = 0.22f, sz = HOME_TILE_SIZE * 6.45f),
                roofTrimCol, specular = 0.24f
            )
            // Tiered pitched terracotta hip roof slabs
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(0f, 3.30f, 0f, sx = HOME_TILE_SIZE * 7.80f, sy = 0.56f, sz = HOME_TILE_SIZE * 5.80f),
                roofTerracotta, specular = 0.14f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(0f, 3.84f, 0f, sx = HOME_TILE_SIZE * 6.10f, sy = 0.58f, sz = HOME_TILE_SIZE * 4.20f),
                GlMath.shadeRgba(roofTerracotta, 0.93f), specular = 0.14f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(0f, 4.30f, 0f, sx = HOME_TILE_SIZE * 3.80f, sy = 0.42f, sz = HOME_TILE_SIZE * 2.20f),
                GlMath.shadeRgba(roofTerracotta, 0.87f), specular = 0.16f
            )
            // Roof ridge beam + stone chimney
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(0f, 4.56f, 0f, sx = HOME_TILE_SIZE * 3.88f, sy = 0.12f, sz = 0.28f),
                roofTrimCol, specular = 0.22f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(3.6f, 4.45f, -1.8f, sx = 0.72f, sy = 1.48f, sz = 0.72f),
                stoneCol, specular = 0.10f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(3.6f, 5.22f, -1.8f, sx = 0.86f, sy = 0.12f, sz = 0.86f),
                frameBronze, specular = 0.25f
            )
        }

        // Villa (tier 4) & Havuzlu Yalı (tier 5): architectural upper cornice + terrace swimming pool
        if (homeTier >= 4) {
            val isYali = homeTier >= 5
            val villaAccent = if (isYali) goldMat else whiteMat
            // Upper terrace cornice & corner marble/stone columns on the outer house perimeter
            val minHouseX = -HOME_TILE_SIZE * 4f
            val maxHouseX = HOME_TILE_SIZE * 4f
            val minHouseZ = -HOME_TILE_SIZE * 3f
            val maxHouseZ = HOME_TILE_SIZE * 3f
            for (cx in floatArrayOf(minHouseX, maxHouseX)) {
                for (cz in floatArrayOf(minHouseZ, maxHouseZ)) {
                    shader.drawMesh(
                        meshes.cylinder, vpMatrix,
                        shader.buildModelMatrix(cx, 1.48f, cz, sx = 0.28f, sy = 2.95f, sz = 0.28f),
                        villaAccent, specular = 0.45f
                    )
                }
            }
            if (isYali) {
                // Iconic Bosphorus Yalı upper penthouse roof overhang on north wing
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(0f, 3.05f, minHouseZ - 0.1f, sx = HOME_TILE_SIZE * 8.2f, sy = 0.24f, sz = 0.65f),
                    floatArrayOf(0.88f, 0.84f, 0.76f, 1f), specular = 0.35f
                )
            }

            // East Yard Swimming Pool (clear of avenues, between house x=6.6 and avenue curb x=9.5)
            val deckCol = if (isYali) floatArrayOf(0.92f, 0.89f, 0.84f, 1f) else sidewalkCol
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X, 0.02f, POOL_CENTER_Z, sx = POOL_HALF_W * 2f + 0.56f, sy = 0.12f, sz = POOL_HALF_D * 2f + 0.64f),
                deckCol, specular = 0.18f
            )
            // Pool basin inner turquoise water with gentle wave shimmer
            val wavePulse = 0.18f + sin(timeSec * 2.4f) * 0.07f
            val waterCol = if (isYali) floatArrayOf(0.14f, 0.78f, 0.88f, 1f) else floatArrayOf(0.18f, 0.72f, 0.86f, 1f)
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X, 0.08f, POOL_CENTER_Z, sx = POOL_HALF_W * 2f, sy = 0.09f, sz = POOL_HALF_D * 2f),
                waterCol, specular = 0.9f, emission = wavePulse
            )
            // Chrome poolside ladder + wooden sun lounger + parasol
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X - POOL_HALF_W + 0.14f, 0.36f, POOL_CENTER_Z - 1.2f, sx = 0.06f, sy = 0.62f, sz = 0.06f),
                metalCol, specular = 0.85f
            )
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X - POOL_HALF_W + 0.14f, 0.36f, POOL_CENTER_Z - 0.8f, sx = 0.06f, sy = 0.62f, sz = 0.06f),
                metalCol, specular = 0.85f
            )
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X, 0.20f, POOL_CENTER_Z + POOL_HALF_D + 0.75f, sx = 1.35f, sy = 0.22f, sz = 0.72f),
                whiteMat, specular = 0.25f
            )
            shader.drawMesh(
                meshes.cylinder, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X + 0.95f, 1.05f, POOL_CENTER_Z + POOL_HALF_D + 0.75f, sx = 0.07f, sy = 2.0f, sz = 0.07f),
                woodDark
            )
            shader.drawMesh(
                meshes.cone, vpMatrix,
                shader.buildModelMatrix(POOL_CENTER_X + 0.95f, 2.08f, POOL_CENTER_Z + POOL_HALF_D + 0.75f, sx = 1.65f, sy = 0.55f, sz = 1.65f),
                if (isYali) floatArrayOf(0.84f, 0.64f, 0.24f, 1f) else floatArrayOf(0.18f, 0.54f, 0.68f, 1f)
            )
        }
    }

    fun drawFurnitureItem(
        vpMatrix: FloatArray,
        item: PlacedFurniture,
        isSelected: Boolean,
        isHoveredMove: Boolean,
        timeSec: Float
    ) {
        val (wx, wz) = homeGridToWorld(item.gridX, item.gridZ)
        val rotY = (item.rotationQuarter % 4) * 90f
        val primary = GlMath.parseHexToRgba(item.kind.primaryHex)
        val accent = GlMath.parseHexToRgba(item.kind.accentHex)

        if (isSelected || isHoveredMove) {
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
            shader.drawMesh(
                meshes.cube, vpMatrix,
                shader.buildModelMatrix(wx, 0.06f, wz, sx = HOME_TILE_SIZE * 0.92f, sy = 0.04f, sz = HOME_TILE_SIZE * 0.92f),
                selGreen, emission = 0.25f
            )
            GLES20.glDisable(GLES20.GL_BLEND)
        }

        // Helper for rotated local offsets
        val rad = rotY * PI.toFloat() / 180f
        val c = cos(rad)
        val s = sin(rad)
        fun box(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.18f, em: Float = 0f) {
            val ox = wx + lx * c + lz * s
            val oz = wz - lx * s + lz * c
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(ox, ly, oz, rotYDeg = rotY, sx = sx, sy = sy, sz = sz), col, spec, em)
        }
        fun cyl(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, col: FloatArray, spec: Float = 0.22f, em: Float = 0f) {
            val ox = wx + lx * c + lz * s
            val oz = wz - lx * s + lz * c
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(ox, ly, oz, rotYDeg = rotY, sx = sx, sy = sy, sz = sz), col, spec, em)
        }

        when (item.kind) {
            FurnitureKind.BED -> {
                // Solid oak frame + 4 legs + tufted headboard + mattress + folded duvet + 2 plush pillows
                for (lx in floatArrayOf(-0.62f, 0.62f)) {
                    for (lz in floatArrayOf(-0.66f, 0.66f)) {
                        box(lx, 0.07f, lz, 0.10f, 0.14f, 0.10f, woodDark)
                    }
                }
                box(0f, 0.24f, 0f, 1.40f, 0.22f, 1.50f, woodDark, spec = 0.20f)
                box(0f, 0.70f, -0.68f, 1.44f, 0.86f, 0.12f, woodDark, spec = 0.22f)
                box(0f, 0.70f, -0.60f, 1.26f, 0.62f, 0.08f, GlMath.shadeRgba(primary, 0.85f), spec = 0.08f)
                box(0f, 0.43f, 0.06f, 1.26f, 0.24f, 1.26f, accent, spec = 0.08f)
                box(0f, 0.47f, 0.26f, 1.28f, 0.20f, 0.84f, primary, spec = 0.10f)
                box(0f, 0.56f, -0.14f, 1.28f, 0.07f, 0.16f, whiteMat, spec = 0.08f)
                box(-0.33f, 0.58f, -0.44f, 0.48f, 0.14f, 0.30f, whiteMat, spec = 0.06f)
                box(0.33f, 0.58f, -0.44f, 0.48f, 0.14f, 0.30f, whiteMat, spec = 0.06f)
            }
            FurnitureKind.CRIB -> {
                box(0f, 0.24f, 0f, 1.05f, 0.18f, 0.85f, woodLight)
                box(0f, 0.36f, 0f, 0.94f, 0.14f, 0.74f, accent)
                box(0f, 0.62f, -0.38f, 1.02f, 0.58f, 0.07f, primary)
                box(0f, 0.62f, 0.38f, 1.02f, 0.58f, 0.07f, primary)
                box(-0.48f, 0.62f, 0f, 0.07f, 0.58f, 0.82f, primary)
                box(0.48f, 0.62f, 0f, 0.07f, 0.58f, 0.82f, primary)
            }
            FurnitureKind.SOFA -> {
                // Wooden tapered legs + upholstered base + 3 seat cushions + 3 back cushions + armrests + throw pillows
                for (lx in floatArrayOf(-0.62f, 0.62f)) {
                    for (lz in floatArrayOf(-0.30f, 0.30f)) {
                        box(lx, 0.07f, lz, 0.08f, 0.14f, 0.08f, woodDark)
                    }
                }
                box(0f, 0.22f, 0f, 1.44f, 0.22f, 0.80f, GlMath.shadeRgba(primary, 0.88f), spec = 0.09f)
                // Seat cushions
                for (cx in floatArrayOf(-0.40f, 0f, 0.40f)) {
                    box(cx, 0.36f, 0.06f, 0.38f, 0.14f, 0.58f, primary, spec = 0.10f)
                    box(cx, 0.64f, -0.22f, 0.38f, 0.44f, 0.18f, primary, spec = 0.10f)
                }
                box(0f, 0.64f, -0.32f, 1.44f, 0.54f, 0.14f, GlMath.shadeRgba(primary, 0.84f), spec = 0.09f)
                box(-0.64f, 0.46f, 0f, 0.18f, 0.42f, 0.80f, primary, spec = 0.10f)
                box(0.64f, 0.46f, 0f, 0.18f, 0.42f, 0.80f, primary, spec = 0.10f)
                // Accent throw pillows
                box(-0.44f, 0.50f, 0.02f, 0.24f, 0.22f, 0.16f, accent, spec = 0.06f)
                box(0.44f, 0.50f, 0.02f, 0.24f, 0.22f, 0.16f, accent, spec = 0.06f)
            }
            FurnitureKind.TV_UNIT -> {
                // Modern walnut console + cabinet seams + brass handles + sleek bezel TV on stand
                for (lx in floatArrayOf(-0.60f, 0.60f)) {
                    for (lz in floatArrayOf(-0.18f, 0.18f)) {
                        box(lx, 0.06f, lz, 0.06f, 0.12f, 0.06f, woodDark)
                    }
                }
                box(0f, 0.28f, 0f, 1.42f, 0.38f, 0.46f, woodDark, spec = 0.24f)
                box(-0.34f, 0.28f, 0.235f, 0.62f, 0.30f, 0.02f, GlMath.shadeRgba(woodLight, 0.85f), spec = 0.20f)
                box(0.34f, 0.28f, 0.235f, 0.62f, 0.30f, 0.02f, GlMath.shadeRgba(woodLight, 0.85f), spec = 0.20f)
                box(-0.12f, 0.28f, 0.25f, 0.08f, 0.025f, 0.03f, goldMat, spec = 0.85f)
                box(0.12f, 0.28f, 0.25f, 0.08f, 0.025f, 0.03f, goldMat, spec = 0.85f)
                // TV neck & bezel
                box(0f, 0.51f, -0.04f, 0.24f, 0.10f, 0.16f, blackMat, spec = 0.60f)
                box(0f, 0.88f, -0.05f, 1.28f, 0.70f, 0.07f, blackMat, spec = 0.70f)
                box(0f, 0.88f, -0.01f, 1.18f, 0.60f, 0.03f, accent, spec = 0.88f, em = 0.38f)
            }
            FurnitureKind.FRIDGE -> {
                box(0f, 0.89f, 0f, 0.88f, 1.74f, 0.78f, primary, spec = 0.52f)
                // Freezer / cooler door seam + stainless handles + ice dispenser recess
                box(0f, 1.18f, 0.395f, 0.86f, 0.02f, 0.02f, blackMat, spec = 0.4f)
                box(0.34f, 1.44f, 0.42f, 0.045f, 0.34f, 0.05f, metalCol, spec = 0.82f)
                box(0.34f, 0.74f, 0.42f, 0.045f, 0.56f, 0.05f, metalCol, spec = 0.82f)
                box(-0.20f, 1.02f, 0.40f, 0.20f, 0.24f, 0.02f, blackMat, spec = 0.6f)
            }
            FurnitureKind.STOVE -> {
                box(0f, 0.45f, 0f, 0.94f, 0.88f, 0.78f, whiteMat, spec = 0.36f)
                box(0f, 0.91f, 0f, 0.96f, 0.06f, 0.80f, blackMat, spec = 0.55f)
                for (bx in floatArrayOf(-0.23f, 0.23f)) {
                    for (bz in floatArrayOf(-0.18f, 0.16f)) {
                        cyl(bx, 0.955f, bz, 0.23f, 0.028f, 0.23f, accent, em = 0.22f)
                        cyl(bx, 0.968f, bz, 0.10f, 0.02f, 0.10f, blackMat, spec = 0.5f)
                    }
                }
                // Front control knobs + oven glass door + handle
                for (kx in floatArrayOf(-0.32f, -0.11f, 0.11f, 0.32f)) {
                    cyl(kx, 0.79f, 0.40f, 0.05f, 0.04f, 0.05f, metalCol, spec = 0.85f)
                }
                box(0f, 0.43f, 0.40f, 0.74f, 0.46f, 0.04f, blackMat, spec = 0.72f)
                box(0f, 0.62f, 0.43f, 0.64f, 0.04f, 0.04f, metalCol, spec = 0.85f)
            }
            FurnitureKind.DINING_TABLE -> {
                box(0f, 0.76f, 0f, 1.26f, 0.08f, 0.96f, primary, spec = 0.28f)
                box(0f, 0.805f, 0f, 0.34f, 0.015f, 0.92f, accent, spec = 0.08f)
                for (lx in floatArrayOf(-0.52f, 0.52f)) {
                    for (lz in floatArrayOf(-0.38f, 0.38f)) {
                        box(lx, 0.38f, lz, 0.08f, 0.74f, 0.08f, woodDark)
                    }
                }
                // Two opposite chairs with legs + seat + slatted backrest
                for (cz in floatArrayOf(-0.62f, 0.62f)) {
                    val backZ = if (cz < 0f) -0.80f else 0.80f
                    box(0f, 0.45f, cz, 0.44f, 0.07f, 0.40f, accent, spec = 0.12f)
                    box(0f, 0.74f, backZ, 0.44f, 0.54f, 0.06f, woodDark)
                    for (lx in floatArrayOf(-0.18f, 0.18f)) {
                        box(lx, 0.22f, cz - 0.16f, 0.05f, 0.44f, 0.05f, woodDark)
                        box(lx, 0.22f, cz + 0.16f, 0.05f, 0.44f, 0.05f, woodDark)
                    }
                }
            }
            FurnitureKind.ESPRESSO -> {
                box(0f, 0.45f, 0f, 0.94f, 0.86f, 0.62f, woodDark, spec = 0.22f)
                box(0f, 0.89f, 0f, 0.98f, 0.06f, 0.66f, whiteMat, spec = 0.42f)
                box(-0.08f, 1.15f, -0.05f, 0.52f, 0.48f, 0.38f, primary, spec = 0.62f)
                cyl(0.28f, 0.98f, 0.14f, 0.13f, 0.13f, 0.13f, whiteMat)
                box(-0.08f, 1.07f, 0.16f, 0.36f, 0.08f, 0.08f, accent, spec = 0.82f)
            }
            FurnitureKind.SHOWER -> {
                box(0f, 0.09f, 0f, 1.14f, 0.14f, 1.14f, whiteMat, spec = 0.45f)
                cyl(0f, 0.165f, 0f, 0.12f, 0.02f, 0.12f, metalCol, spec = 0.85f)
                cyl(0f, 1.94f, -0.35f, 0.30f, 0.05f, 0.30f, metalCol, spec = 0.85f)
                box(0f, 1.06f, -0.50f, 0.07f, 1.90f, 0.07f, metalCol, spec = 0.85f)
                // Framed glass enclosure
                box(-0.55f, 1.99f, 0f, 0.05f, 0.05f, 1.12f, metalCol, spec = 0.85f)
                box(0f, 1.99f, 0.55f, 1.12f, 0.05f, 0.05f, metalCol, spec = 0.85f)
                GLES20.glEnable(GLES20.GL_BLEND)
                GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
                box(-0.54f, 1.07f, 0f, 0.04f, 1.84f, 1.08f, glassTint, spec = 0.92f)
                box(0f, 1.07f, 0.54f, 1.08f, 1.84f, 0.04f, glassTint, spec = 0.92f)
                GLES20.glDisable(GLES20.GL_BLEND)
            }
            FurnitureKind.BATHTUB -> {
                box(0f, 0.30f, 0f, 1.40f, 0.52f, 0.80f, whiteMat, spec = 0.62f)
                box(0f, 0.48f, 0f, 1.22f, 0.20f, 0.62f, accent, spec = 0.86f, em = 0.14f)
                cyl(0.56f, 0.68f, 0f, 0.07f, 0.26f, 0.07f, goldMat, spec = 0.88f)
                box(0.48f, 0.80f, 0f, 0.20f, 0.05f, 0.05f, goldMat, spec = 0.88f)
            }
            FurnitureKind.TOILET -> {
                // Bathroom vanity cabinet + marble counter + porcelain sink basin + chrome faucet + wall mirror
                box(0f, 0.43f, 0f, 0.78f, 0.80f, 0.56f, woodLight, spec = 0.20f)
                box(0f, 0.86f, 0f, 0.82f, 0.08f, 0.60f, whiteMat, spec = 0.58f)
                cyl(0f, 0.93f, 0.02f, 0.44f, 0.09f, 0.34f, whiteMat, spec = 0.68f)
                cyl(0f, 1.02f, -0.20f, 0.05f, 0.20f, 0.05f, metalCol, spec = 0.88f)
                box(0f, 1.56f, -0.24f, 0.68f, 0.82f, 0.05f, goldMat, spec = 0.82f)
                box(0f, 1.56f, -0.21f, 0.60f, 0.74f, 0.03f, floatArrayOf(0.76f, 0.88f, 0.94f, 1f), spec = 0.95f)
            }
            FurnitureKind.DESK -> {
                box(0f, 0.74f, 0f, 1.34f, 0.08f, 0.74f, primary, spec = 0.26f)
                for (lx in floatArrayOf(-0.58f, 0.58f)) {
                    for (lz in floatArrayOf(-0.28f, 0.28f)) {
                        box(lx, 0.36f, lz, 0.08f, 0.72f, 0.08f, woodDark)
                    }
                }
                // Monitor stand + widescreen monitor + keyboard + mouse + desk lamp
                box(0f, 0.80f, -0.14f, 0.20f, 0.06f, 0.14f, blackMat, spec = 0.5f)
                box(0f, 1.04f, -0.14f, 0.62f, 0.38f, 0.05f, blackMat, spec = 0.65f)
                box(0f, 1.04f, -0.11f, 0.56f, 0.32f, 0.03f, accent, em = 0.38f)
                box(-0.04f, 0.79f, 0.12f, 0.36f, 0.025f, 0.13f, whiteMat)
                box(0.24f, 0.79f, 0.12f, 0.07f, 0.025f, 0.10f, blackMat)
                cyl(-0.48f, 0.94f, -0.14f, 0.05f, 0.32f, 0.05f, goldMat, spec = 0.8f)
                // Upholstered desk chair
                cyl(0f, 0.22f, 0.54f, 0.06f, 0.42f, 0.06f, metalCol, spec = 0.8f)
                box(0f, 0.45f, 0.54f, 0.46f, 0.08f, 0.42f, woodDark)
                box(0f, 0.73f, 0.72f, 0.46f, 0.52f, 0.07f, woodDark)
            }
            FurnitureKind.BOOKCASE -> {
                box(0f, 0.96f, 0f, 1.24f, 1.88f, 0.42f, primary, spec = 0.18f)
                for (shelf in 0..2) {
                    val sy = 0.44f + shelf * 0.48f
                    box(0f, sy - 0.14f, 0.02f, 1.16f, 0.04f, 0.38f, woodDark)
                    box(-0.34f, sy, 0.06f, 0.26f, 0.26f, 0.24f, accent)
                    box(-0.04f, sy + 0.02f, 0.06f, 0.24f, 0.30f, 0.24f, floatArrayOf(0.22f, 0.44f, 0.50f, 1f))
                    box(0.28f, sy, 0.06f, 0.34f, 0.26f, 0.24f, floatArrayOf(0.68f, 0.28f, 0.24f, 1f))
                }
            }
            FurnitureKind.EASEL -> {
                box(-0.22f, 0.78f, 0f, 0.07f, 1.56f, 0.07f, primary)
                box(0.22f, 0.78f, 0f, 0.07f, 1.56f, 0.07f, primary)
                box(0f, 1.12f, 0.10f, 0.76f, 0.64f, 0.06f, whiteMat)
                box(0f, 1.12f, 0.14f, 0.64f, 0.52f, 0.03f, accent, em = 0.1f)
            }
            FurnitureKind.PIANO -> {
                box(0f, 0.66f, 0f, 1.38f, 0.54f, 0.96f, primary, spec = 0.65f)
                box(0f, 0.64f, 0.48f, 1.24f, 0.08f, 0.26f, accent)
                for (lx in floatArrayOf(-0.56f, 0.56f)) {
                    for (lz in floatArrayOf(-0.36f, 0.36f)) {
                        box(lx, 0.24f, lz, 0.10f, 0.48f, 0.10f, blackMat)
                    }
                }
            }
            FurnitureKind.PLANT -> {
                cyl(0f, 0.26f, 0f, 0.42f, 0.48f, 0.42f, accent, spec = 0.14f)
                cyl(0f, 0.50f, 0f, 0.48f, 0.06f, 0.48f, GlMath.shadeRgba(accent, 0.88f), spec = 0.16f)
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(wx, 0.80f, wz, sx = 0.64f, sy = 0.56f, sz = 0.64f),
                    primary, specular = 0.10f
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(wx + 0.18f, 0.98f, wz - 0.12f, sx = 0.44f, sy = 0.40f, sz = 0.44f),
                    greenPlant, specular = 0.12f
                )
                shader.drawMesh(
                    meshes.sphere, vpMatrix,
                    shader.buildModelMatrix(wx - 0.16f, 0.94f, wz + 0.14f, sx = 0.38f, sy = 0.36f, sz = 0.38f),
                    greenPlant, specular = 0.12f
                )
            }
            FurnitureKind.LAMP -> {
                cyl(0f, 0.06f, 0f, 0.38f, 0.08f, 0.38f, primary, spec = 0.78f)
                cyl(0f, 0.85f, 0f, 0.055f, 1.56f, 0.055f, primary, spec = 0.78f)
                val pulse = 0.60f + sin(timeSec * 2f) * 0.08f
                shader.drawMesh(
                    meshes.cone, vpMatrix,
                    shader.buildModelMatrix(wx, 1.66f, wz, sx = 0.54f, sy = 0.44f, sz = 0.54f),
                    accent, specular = 0.22f, emission = pulse
                )
            }
            FurnitureKind.RUG -> {
                box(0f, 0.055f, 0f, 1.52f, 0.024f, 1.52f, primary, spec = 0.02f)
                box(0f, 0.064f, 0f, 1.24f, 0.024f, 1.24f, accent, spec = 0.02f)
                box(0f, 0.072f, 0f, 0.86f, 0.024f, 0.86f, GlMath.shadeRgba(primary, 0.86f), spec = 0.02f)
            }
        }
    }

    /**
     * Renders a rich walkable 3D cutaway interior room (10.0m x 8.6m) for Bakkals, Cafés, Bookstores,
     * Galleries, and Civic Venues with shelves, produce displays, cash registers, lamps, and exit doorway.
     */
    fun drawBuildingInterior(
        vpMatrix: FloatArray,
        interior: ActiveBuildingInterior,
        playerX: Float,
        playerZ: Float,
        timeSec: Float
    ) {
        val floorBase = parseGlHex(interior.floorHex, floatArrayOf(0.89f, 0.82f, 0.70f, 1f))
        val floorAlt = floatArrayOf(
            (floorBase[0] * 0.86f).coerceIn(0f, 1f),
            (floorBase[1] * 0.86f).coerceIn(0f, 1f),
            (floorBase[2] * 0.86f).coerceIn(0f, 1f),
            1f
        )
        val wallCol = parseGlHex(interior.wallHex, whiteMat)
        val accentCol = parseGlHex(interior.accentHex, goldMat)
        val warmBulb = floatArrayOf(1.0f, 0.90f, 0.62f, 1f)
        val emeraldExit = floatArrayOf(0.18f, 0.64f, 0.38f, 1f)
        val glassCool = floatArrayOf(0.68f, 0.88f, 0.96f, 1f)

        // 1. Checkered warm tile / wood plank floor (X in -5..+5, Z in -4.3..+4.3)
        shader.drawMesh(
            meshes.cube, vpMatrix,
            shader.buildModelMatrix(0f, -0.08f, 0f, sx = 10.6f, sy = 0.16f, sz = 9.0f),
            woodDark, specular = 0.12f
        )
        for (gx in -4..4) {
            for (gz in -4..3) {
                val tx = gx * 1.0f
                val tz = gz * 1.0f + 0.35f
                val col = if ((gx + gz) % 2 == 0) floorBase else floorAlt
                shader.drawMesh(
                    meshes.cube, vpMatrix,
                    shader.buildModelMatrix(tx, 0.01f, tz, sx = 0.98f, sy = 0.04f, sz = 0.98f),
                    col, specular = 0.24f
                )
            }
        }

        // 2. Cutaway walls: full back wall (-Z), full side walls (±X), low glazed front threshold (+Z)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 1.65f, -4.35f, sx = 10.2f, sy = 3.3f, sz = 0.22f), wallCol, specular = 0.12f)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 0.18f, -4.22f, sx = 10.0f, sy = 0.32f, sz = 0.08f), woodDark, specular = 0.18f)
        for (sxSide in floatArrayOf(-1f, 1f)) {
            val wx = sxSide * 4.95f
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(wx, 1.65f, 0f, sx = 0.22f, sy = 3.3f, sz = 8.9f), wallCol, specular = 0.12f)
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(wx - sxSide * 0.12f, 0.18f, 0f, sx = 0.08f, sy = 0.32f, sz = 8.6f), woodDark, specular = 0.18f)
            // Framed wall posters / artwork on side walls
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(wx - sxSide * 0.14f, 1.85f, -1.6f, sx = 0.06f, sy = 0.95f, sz = 1.25f), accentCol, specular = 0.26f)
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(wx - sxSide * 0.15f, 1.85f, -1.6f, sx = 0.05f, sy = 0.78f, sz = 1.05f), whiteMat, specular = 0.14f)
        }
        // Front cutaway storefront wall segments beside doorway
        for (sxSide in floatArrayOf(-1f, 1f)) {
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(sxSide * 3.15f, 0.32f, 4.35f, sx = 3.5f, sy = 0.64f, sz = 0.20f), wallCol, specular = 0.15f)
            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(sxSide * 1.15f, 1.15f, 4.35f, sx = 0.22f, sy = 2.3f, sz = 0.24f), accentCol, specular = 0.32f)
        }

        // Glowing green welcome/exit mat at front doorway (0f, 3.85f)
        val exitNear = hypot(playerX, playerZ - 3.72f) < 1.35f
        val exitEmit = if (exitNear) 0.45f + abs(sin(timeSec * 4.5f)) * 0.30f else 0.18f
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 0.03f, 3.88f, sx = 1.75f, sy = 0.05f, sz = 0.85f), emeraldExit, specular = 0.15f, emission = exitEmit)
        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0f, 0.04f, 3.88f, sx = 1.35f, sy = 0.055f, sz = 0.55f), goldMat, specular = 0.4f, emission = exitEmit * 0.8f)

        // 3. Warm hanging brass pendant lamps overhead
        for (lx in floatArrayOf(-2.4f, 0.0f, 2.4f)) {
            shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(lx, 3.45f, -0.5f, sx = 0.04f, sy = 1.15f, sz = 0.04f), metalCol, specular = 0.7f)
            shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(lx, 2.86f, -0.5f, sx = 0.56f, sy = 0.26f, sz = 0.56f), accentCol, specular = 0.45f)
            shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(lx, 2.74f, -0.5f, sx = 0.22f, sy = 0.22f, sz = 0.22f), warmBulb, specular = 0.6f, emission = 0.78f)
        }

        // 4. Kind-specific interior furnishings & stocked props
        when (interior.kind) {
            InteriorKind.BAKKAL -> {
                // Checkout L-counter (-2.2, -1.9) with brass balance scale & cash register
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.2f, 0.52f, -1.95f, sx = 2.65f, sy = 1.04f, sz = 0.82f), woodLight, specular = 0.18f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.2f, 1.06f, -1.95f, sx = 2.75f, sy = 0.08f, sz = 0.90f), woodDark, specular = 0.26f)
                // Cash register & brass grocery scale + bread basket on counter
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.85f, 1.24f, -1.92f, sx = 0.46f, sy = 0.30f, sz = 0.38f), blackMat, specular = 0.55f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-1.75f, 1.18f, -1.85f, sx = 0.22f, sy = 0.20f, sz = 0.22f), goldMat, specular = 0.82f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-1.75f, 1.32f, -1.85f, sx = 0.44f, sy = 0.05f, sz = 0.18f), goldMat, specular = 0.82f)
                // Jar of colorful Turkish candies on counter
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-1.15f, 1.22f, -1.78f, sx = 0.26f, sy = 0.28f, sz = 0.26f), floatArrayOf(0.92f, 0.34f, 0.32f, 1f), specular = 0.65f, emission = 0.08f)

                // Back-wall stocked grocery wooden shelving unit (0.35, -3.65)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.35f, 1.28f, -3.72f, sx = 4.2f, sy = 2.52f, sz = 0.62f), woodDark, specular = 0.14f)
                val shelfColors = listOf(
                    floatArrayOf(0.84f, 0.22f, 0.20f, 1f), // Tea tins
                    floatArrayOf(0.92f, 0.72f, 0.34f, 1f), // Bread & biscuits
                    floatArrayOf(0.18f, 0.56f, 0.34f, 1f), // Olive oil jars
                    floatArrayOf(0.24f, 0.48f, 0.76f, 1f)  // Sugar & rice packs
                )
                for (row in 0..2) {
                    val sy = 0.65f + row * 0.68f
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.35f, sy - 0.12f, -3.62f, sx = 3.98f, sy = 0.06f, sz = 0.52f), woodLight, specular = 0.16f)
                    for (slot in -3..3) {
                        val ix = 0.35f + slot * 0.52f
                        val c = shelfColors[(slot + row + 6) % shelfColors.size]
                        if (row == 1 && slot % 2 == 0) {
                            shader.drawMesh(meshes.capsule, vpMatrix, shader.buildModelMatrix(ix, sy + 0.06f, -3.52f, rotXDeg = 90f, sx = 0.24f, sy = 0.34f, sz = 0.18f), floatArrayOf(0.88f, 0.68f, 0.36f, 1f), specular = 0.12f)
                        } else {
                            shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(ix, sy + 0.10f, -3.52f, sx = 0.32f, sy = 0.32f, sz = 0.24f), c, specular = 0.28f)
                        }
                    }
                }

                // Right-wall illuminated beverage & dairy cooler fridge (4.25, -1.2)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(4.28f, 1.24f, -1.2f, sx = 0.78f, sy = 2.42f, sz = 2.15f), whiteMat, specular = 0.52f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(3.86f, 1.28f, -1.2f, sx = 0.08f, sy = 2.02f, sz = 1.88f), glassCool, specular = 0.85f, emission = 0.26f)
                for (bi in -2..2) {
                    val bz = -1.2f + bi * 0.34f
                    val bottleCol = if (bi % 2 == 0) floatArrayOf(0.18f, 0.68f, 0.42f, 1f) else floatArrayOf(0.96f, 0.96f, 0.98f, 1f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(3.96f, 0.92f, bz, sx = 0.14f, sy = 0.34f, sz = 0.14f), bottleCol, specular = 0.6f, emission = 0.12f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(3.96f, 1.56f, bz, sx = 0.14f, sy = 0.34f, sz = 0.14f), floatArrayOf(0.92f, 0.52f, 0.18f, 1f), specular = 0.6f, emission = 0.12f)
                }

                // Central wooden fruit & bread island display (1.1, 0.22)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.1f, 0.42f, 0.22f, sx = 1.38f, sy = 0.76f, sz = 1.08f), woodLight, specular = 0.14f)
                val produceColors = listOf(
                    floatArrayOf(0.90f, 0.46f, 0.14f, 1f),
                    floatArrayOf(0.84f, 0.20f, 0.18f, 1f),
                    floatArrayOf(0.24f, 0.62f, 0.26f, 1f)
                )
                for (px in -1..1) {
                    for (pz in floatArrayOf(-0.22f, 0.22f)) {
                        val col = produceColors[(px + 2 + (if (pz > 0f) 1 else 0)) % produceColors.size]
                        shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(1.1f + px * 0.34f, 0.88f, 0.22f + pz, sx = 0.24f, sy = 0.20f, sz = 0.24f), col, specular = 0.18f)
                    }
                }
            }

            InteriorKind.CAFE_BAKERY -> {
                // Warm woven lounge rug under bistro seating area
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.45f, 0.036f, -0.3f, sx = 2.85f, sy = 0.024f, sz = 4.2f), floatArrayOf(0.62f, 0.34f, 0.24f, 1f), specular = 0.08f)
                // Espresso bar counter + gleaming espresso machine + warm pastry glass vitrine
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.15f, 0.54f, -1.95f, sx = 2.85f, sy = 1.06f, sz = 0.84f), woodDark, specular = 0.22f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.15f, 1.10f, -1.95f, sx = 2.95f, sy = 0.08f, sz = 0.92f), whiteMat, specular = 0.48f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.85f, 1.38f, -2.02f, sx = 0.78f, sy = 0.52f, sz = 0.46f), metalCol, specular = 0.88f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-2.72f, 1.24f, -1.72f, sx = 0.14f, sy = 0.10f, sz = 0.14f), whiteMat, specular = 0.65f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.45f, 1.36f, -1.92f, sx = 1.02f, sy = 0.48f, sz = 0.58f), glassCool, specular = 0.85f, emission = 0.24f)
                for (px in floatArrayOf(-1.72f, -1.42f, -1.16f)) {
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(px, 1.24f, -1.92f, sx = 0.20f, sy = 0.14f, sz = 0.20f), goldMat, specular = 0.18f)
                }
                // Chalkboard menu board with warm chalk stripes & coffee bean shelves
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.15f, 2.05f, -4.18f, sx = 2.75f, sy = 1.22f, sz = 0.08f), blackMat, specular = 0.12f)
                for (lineY in floatArrayOf(2.38f, 2.12f, 1.88f, 1.66f)) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.15f, lineY, -4.12f, sx = 1.85f, sy = 0.05f, sz = 0.04f), warmBulb, specular = 0.1f, emission = 0.22f)
                }
                // Corner potted ficus plant
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-4.15f, 0.34f, -3.55f, sx = 0.48f, sy = 0.64f, sz = 0.48f), woodLight, specular = 0.14f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(-4.15f, 1.15f, -3.55f, sx = 0.68f, sy = 0.85f, sz = 0.68f), greenPlant, specular = 0.12f)
                // Cozy bistro tables with ceramic cups, saucers & chairs
                for (tz in floatArrayOf(-1.45f, 0.85f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.45f, 0.38f, tz, sx = 0.14f, sy = 0.74f, sz = 0.14f), blackMat, specular = 0.5f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.45f, 0.78f, tz, sx = 0.96f, sy = 0.07f, sz = 0.96f), woodLight, specular = 0.25f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.36f, 0.88f, tz + 0.08f, sx = 0.14f, sy = 0.12f, sz = 0.14f), whiteMat, specular = 0.55f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.58f, 0.86f, tz - 0.10f, sx = 0.14f, sy = 0.12f, sz = 0.14f), floatArrayOf(0.82f, 0.32f, 0.24f, 1f), specular = 0.55f)
                    for (side in floatArrayOf(-0.68f, 0.68f)) {
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.45f + side, 0.44f, tz, sx = 0.40f, sy = 0.07f, sz = 0.40f), accentCol, specular = 0.18f)
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.45f + side + (if (side > 0f) 0.16f else -0.16f), 0.72f, tz, sx = 0.06f, sy = 0.50f, sz = 0.38f), woodDark, specular = 0.18f)
                    }
                }
            }

            InteriorKind.BOOKSTORE_PUBLISHER -> {
                // Reception desk (-2.05, -1.95) with warm banker lamp & vintage register
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.05f, 0.48f, -1.95f, sx = 2.55f, sy = 0.96f, sz = 0.80f), woodDark, specular = 0.22f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.55f, 1.12f, -1.95f, sx = 0.44f, sy = 0.28f, sz = 0.36f), blackMat, specular = 0.52f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-1.42f, 1.14f, -1.95f, sx = 0.28f, sy = 0.24f, sz = 0.28f), warmBulb, specular = 0.5f, emission = 0.68f)
                // Back wall tall bookcases + rolling wooden library ladder
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.3f, 1.44f, -3.72f, sx = 5.2f, sy = 2.82f, sz = 0.64f), woodDark, specular = 0.16f)
                val bookCols = listOf(
                    floatArrayOf(0.68f, 0.20f, 0.22f, 1f),
                    floatArrayOf(0.16f, 0.34f, 0.52f, 1f),
                    floatArrayOf(0.20f, 0.48f, 0.34f, 1f),
                    floatArrayOf(0.84f, 0.64f, 0.24f, 1f)
                )
                for (row in 0..2) {
                    val sy = 0.68f + row * 0.76f
                    for (slot in -5..5) {
                        val bx = 0.3f + slot * 0.42f
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(bx, sy, -3.50f, sx = 0.30f, sy = 0.44f, sz = 0.24f), bookCols[(slot + row + 10) % bookCols.size], specular = 0.2f)
                    }
                }
                // Rolling ladder angled gently against shelf
                for (side in floatArrayOf(-0.22f, 0.22f)) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.65f + side, 1.32f, -3.26f, rotXDeg = -14f, sx = 0.06f, sy = 2.6f, sz = 0.06f), woodLight, specular = 0.24f)
                }
                for (rung in 0..5) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.65f, 0.38f + rung * 0.38f, -3.26f + (0.28f - rung * 0.08f), sx = 0.44f, sy = 0.05f, sz = 0.05f), woodLight, specular = 0.24f)
                }
                // Side reading chair & rug
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(3.65f, 0.036f, 0.65f, sx = 1.9f, sy = 0.024f, sz = 1.9f), floatArrayOf(0.56f, 0.22f, 0.20f, 1f), specular = 0.08f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(3.85f, 0.38f, 0.65f, sx = 0.92f, sy = 0.56f, sz = 0.92f), floatArrayOf(0.46f, 0.26f, 0.16f, 1f), specular = 0.22f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(4.18f, 0.78f, 0.65f, sx = 0.22f, sy = 0.68f, sz = 0.92f), floatArrayOf(0.46f, 0.26f, 0.16f, 1f), specular = 0.22f)
                // Central hardcover exhibition display table (1.25, -0.1)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.25f, 0.42f, -0.10f, sx = 1.45f, sy = 0.80f, sz = 1.05f), woodLight, specular = 0.2f)
                for (i in -1..1) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.25f + i * 0.42f, 0.88f, -0.10f, sx = 0.26f, sy = 0.08f, sz = 0.34f), bookCols[(i + 2) % bookCols.size], specular = 0.3f)
                }
            }

            InteriorKind.GALLERY_MUSIC, InteriorKind.CIVIC_SERVICE -> {
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.95f, 0.50f, -1.95f, sx = 2.55f, sy = 1.0f, sz = 0.82f), woodLight, specular = 0.24f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.95f, 1.04f, -1.95f, sx = 2.65f, sy = 0.08f, sz = 0.90f), accentCol, specular = 0.42f)
                // Central pedestal / bench
                if (interior.kind == InteriorKind.GALLERY_MUSIC) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.45f, 0.54f, -0.20f, sx = 1.05f, sy = 1.08f, sz = 1.05f), whiteMat, specular = 0.38f)
                    shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(1.45f, 1.32f, -0.20f, sx = 0.52f, sy = 0.52f, sz = 0.52f), goldMat, specular = 0.82f)
                } else {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.35f, 0.42f, 0.25f, sx = 0.95f, sy = 0.48f, sz = 1.25f), accentCol, specular = 0.20f)
                }
            }

            InteriorKind.CITY_COUNCIL -> {
                val civicTeal = floatArrayOf(0.14f, 0.36f, 0.45f, 1f)
                // Ceremonial turquoise council runner rug
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.0f, 0.036f, 0.0f, sx = 3.2f, sy = 0.028f, sz = 5.6f), civicTeal, specular = 0.12f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.0f, 0.042f, 0.0f, sx = 2.6f, sy = 0.022f, sz = 4.9f), goldMat, specular = 0.20f)

                // Speaker's council rostrum & gavel desk (-1.95, -1.95)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.95f, 0.54f, -1.95f, sx = 2.65f, sy = 1.08f, sz = 0.88f), woodDark, specular = 0.26f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.95f, 1.12f, -1.95f, sx = 2.75f, sy = 0.08f, sz = 0.96f), civicTeal, specular = 0.42f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-1.35f, 1.24f, -1.90f, sx = 0.24f, sy = 0.18f, sz = 0.24f), goldMat, specular = 0.85f)

                // Back-wall council chamber crest & olive emblem plaque
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.0f, 1.85f, -4.16f, sx = 3.2f, sy = 1.45f, sz = 0.12f), woodDark, specular = 0.20f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(0.0f, 1.85f, -4.08f, rotXDeg = 90f, sx = 0.95f, sy = 0.10f, sz = 0.95f), goldMat, specular = 0.85f, emission = 0.18f)

                // Campaign & petition table (2.20, -0.80)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.20f, 0.44f, -0.80f, sx = 1.30f, sy = 0.84f, sz = 1.05f), woodLight, specular = 0.22f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.20f, 0.92f, -0.80f, sx = 0.52f, sy = 0.08f, sz = 0.64f), whiteMat, specular = 0.20f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.55f, 0.98f, -0.60f, sx = 0.12f, sy = 0.22f, sz = 0.12f), civicTeal, specular = 0.40f)

                // Press & referendum lectern (2.15, 1.45)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.15f, 0.55f, 1.45f, sx = 1.10f, sy = 1.06f, sz = 0.78f), woodDark, specular = 0.24f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.15f, 1.12f, 1.45f, sx = 0.62f, sy = 0.08f, sz = 0.46f), goldMat, specular = 0.70f)
            }

            InteriorKind.PLAYER_HOME -> {
                // Woven living room area rug
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.0f, 0.035f, -0.35f, sx = 4.6f, sy = 0.03f, sz = 3.6f), accentCol, specular = 0.10f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.0f, 0.042f, -0.35f, sx = 3.8f, sy = 0.025f, sz = 2.8f), floorAlt, specular = 0.12f)

                // Plush Sofa at (-2.2, -1.9)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.25f, 0.36f, -1.95f, sx = 2.35f, sy = 0.52f, sz = 0.96f), accentCol, specular = 0.18f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.25f, 0.78f, -2.35f, sx = 2.35f, sy = 0.62f, sz = 0.24f), accentCol, specular = 0.18f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-3.32f, 0.56f, -1.95f, sx = 0.24f, sy = 0.58f, sz = 0.96f), woodDark, specular = 0.20f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.18f, 0.56f, -1.95f, sx = 0.24f, sy = 0.58f, sz = 0.96f), woodDark, specular = 0.20f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.75f, 0.68f, -2.05f, sx = 0.42f, sy = 0.32f, sz = 0.18f), goldMat, specular = 0.15f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-1.75f, 0.68f, -2.05f, sx = 0.42f, sy = 0.32f, sz = 0.18f), warmBulb, specular = 0.15f)

                // Host Coffee & Tea Corner Table at (2.3, 0.35)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.3f, 0.34f, 0.35f, sx = 0.16f, sy = 0.66f, sz = 0.16f), woodDark, specular = 0.35f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.3f, 0.70f, 0.35f, sx = 1.15f, sy = 0.08f, sz = 1.15f), woodLight, specular = 0.28f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.12f, 0.80f, 0.26f, sx = 0.16f, sy = 0.12f, sz = 0.16f), whiteMat, specular = 0.60f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.48f, 0.80f, 0.44f, sx = 0.16f, sy = 0.12f, sz = 0.16f), whiteMat, specular = 0.60f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.30f, 0.77f, 0.35f, sx = 0.36f, sy = 0.04f, sz = 0.36f), goldMat, specular = 0.78f)

                // Back-wall Bookshelf & Writing Desk / Upright Piano at (0.4, -3.65)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.4f, 1.38f, -3.68f, sx = 4.2f, sy = 2.66f, sz = 0.62f), woodDark, specular = 0.18f)
                val homeBookCols = listOf(
                    floatArrayOf(0.68f, 0.22f, 0.24f, 1f),
                    floatArrayOf(0.18f, 0.42f, 0.56f, 1f),
                    floatArrayOf(0.24f, 0.54f, 0.38f, 1f),
                    floatArrayOf(0.86f, 0.68f, 0.28f, 1f)
                )
                for (row in 0..2) {
                    val sy = 0.70f + row * 0.70f
                    for (slot in -3..3) {
                        val bx = 0.4f + slot * 0.48f
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(bx, sy, -3.45f, sx = 0.30f, sy = 0.40f, sz = 0.24f), homeBookCols[(slot + row + 8) % homeBookCols.size], specular = 0.22f)
                    }
                }
            }

            InteriorKind.APARTMENT_LOBBY -> {
                // Ceremonial crimson runner leading straight to brass elevator
                val crimson = floatArrayOf(0.56f, 0.16f, 0.18f, 1f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-0.35f, 0.036f, 0.15f, sx = 2.0f, sy = 0.025f, sz = 6.4f), crimson, specular = 0.08f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-0.35f, 0.042f, 0.15f, sx = 1.55f, sy = 0.022f, sz = 6.0f), goldMat, specular = 0.18f)

                // Brass apartment mailbox bank on left wall (-4.05, -2.2)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-4.15f, 1.38f, -2.20f, sx = 0.46f, sy = 1.72f, sz = 2.85f), woodDark, specular = 0.25f)
                for (row in 0..2) {
                    for (col in -2..2) {
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-3.88f, 0.92f + row * 0.42f, -2.20f + col * 0.50f, sx = 0.08f, sy = 0.32f, sz = 0.42f), goldMat, specular = 0.78f)
                    }
                }

                // Gleaming marble-framed elevator doors (-0.35, -3.72) + glowing floor indicator
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-0.35f, 1.38f, -3.98f, sx = 2.35f, sy = 2.75f, sz = 0.38f), whiteMat, specular = 0.45f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-0.82f, 1.24f, -3.76f, sx = 0.84f, sy = 2.35f, sz = 0.08f), metalCol, specular = 0.85f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.12f, 1.24f, -3.76f, sx = 0.84f, sy = 2.35f, sz = 0.08f), metalCol, specular = 0.85f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-0.35f, 2.66f, -3.74f, sx = 0.62f, sy = 0.24f, sz = 0.10f), floatArrayOf(1.0f, 0.74f, 0.26f, 1f), emission = 0.75f)

                // Rising marble & walnut apartment staircase (3.45, -3.15)
                for (step in 0..6) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(3.55f, 0.18f + step * 0.26f, -2.25f - step * 0.28f, sx = 1.65f, sy = 0.24f, sz = 0.34f), whiteMat, specular = 0.28f)
                }
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.74f, 1.25f, -3.05f, rotXDeg = -34f, sx = 0.10f, sy = 0.10f, sz = 2.35f), goldMat, specular = 0.80f)

                // Cozy lobby waiting sofa & potted palm
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.65f, 0.36f, 0.15f, sx = 1.65f, sy = 0.52f, sz = 0.92f), accentCol, specular = 0.18f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.65f, 0.76f, -0.22f, sx = 1.65f, sy = 0.62f, sz = 0.22f), accentCol, specular = 0.18f)
                shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(-3.85f, 0.34f, 2.25f, sx = 0.46f, sy = 0.62f, sz = 0.46f), whiteMat, specular = 0.25f)
                shader.drawMesh(meshes.sphere, vpMatrix, shader.buildModelMatrix(-3.85f, 1.05f, 2.25f, sx = 0.68f, sy = 0.78f, sz = 0.68f), greenPlant, specular = 0.12f)
            }

            InteriorKind.LIBRARY -> {
                val librarianGreen = floatArrayOf(0.14f, 0.44f, 0.30f, 1f)
                val crimson = floatArrayOf(0.50f, 0.16f, 0.18f, 1f)
                // Grand Persian runner rug
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.2f, 0.036f, -0.25f, sx = 2.4f, sy = 0.024f, sz = 5.6f), crimson, specular = 0.08f)

                // Loan / Librarian reference desk (-2.2, -1.95) with green banker lamp
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.2f, 0.52f, -1.95f, sx = 2.65f, sy = 1.02f, sz = 0.84f), woodDark, specular = 0.26f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.2f, 1.06f, -1.95f, sx = 2.75f, sy = 0.08f, sz = 0.92f), woodLight, specular = 0.32f)
                shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(-1.55f, 1.32f, -1.95f, sx = 0.36f, sy = 0.22f, sz = 0.36f), librarianGreen, emission = 0.55f)

                // Floor-to-ceiling oak book walls packed with colorful volumes
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(0.45f, 1.48f, -3.72f, sx = 5.4f, sy = 2.92f, sz = 0.62f), woodDark, specular = 0.16f)
                val libCols = listOf(
                    floatArrayOf(0.58f, 0.18f, 0.20f, 1f),
                    floatArrayOf(0.16f, 0.30f, 0.46f, 1f),
                    floatArrayOf(0.18f, 0.42f, 0.30f, 1f),
                    floatArrayOf(0.76f, 0.58f, 0.22f, 1f)
                )
                for (row in 0..3) {
                    val sy = 0.54f + row * 0.66f
                    for (slot in -5..5) {
                        val bx = 0.45f + slot * 0.44f
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(bx, sy, -3.48f, sx = 0.32f, sy = 0.42f, sz = 0.24f), libCols[(slot + row + 12) % libCols.size], specular = 0.18f)
                    }
                }

                // Twin silent reading desks with glowing green-shaded banker lamps & open books
                for (dz in floatArrayOf(-1.45f, 0.65f)) {
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.35f, 0.40f, dz, sx = 1.38f, sy = 0.78f, sz = 0.96f), woodLight, specular = 0.24f)
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.25f, 0.84f, dz + 0.08f, sx = 0.42f, sy = 0.06f, sz = 0.28f), whiteMat, specular = 0.15f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(2.75f, 0.98f, dz - 0.18f, sx = 0.08f, sy = 0.36f, sz = 0.08f), goldMat, specular = 0.82f)
                    shader.drawMesh(meshes.cone, vpMatrix, shader.buildModelMatrix(2.75f, 1.18f, dz - 0.18f, sx = 0.34f, sy = 0.18f, sz = 0.34f), librarianGreen, emission = 0.65f)
                    shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(2.35f, 0.42f, dz + 0.78f, sx = 0.48f, sy = 0.08f, sz = 0.44f), accentCol, specular = 0.18f)
                }
            }

            InteriorKind.RESTAURANT -> {
                val wineRed = floatArrayOf(0.55f, 0.14f, 0.18f, 1f)
                val copper = floatArrayOf(0.78f, 0.42f, 0.24f, 1f)
                // Chef kitchen pass-through window + copper pans + warm glowing hood
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.05f, 0.54f, -1.95f, sx = 3.15f, sy = 1.06f, sz = 0.88f), woodDark, specular = 0.24f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.05f, 1.10f, -1.95f, sx = 3.25f, sy = 0.08f, sz = 0.96f), whiteMat, specular = 0.58f)
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(-2.05f, 2.25f, -2.55f, sx = 3.2f, sy = 0.34f, sz = 0.92f), metalCol, specular = 0.82f)
                // Glowing warm pass-through plates
                for (px in floatArrayOf(-2.85f, -2.05f, -1.25f)) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(px, 1.18f, -1.85f, sx = 0.34f, sy = 0.06f, sz = 0.34f), whiteMat, specular = 0.65f, emission = 0.22f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(px, 2.02f, -2.25f, sx = 0.22f, sy = 0.18f, sz = 0.22f), copper, specular = 0.88f)
                }
                // Back-wall wine rack display
                shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(1.65f, 1.45f, -3.95f, sx = 2.65f, sy = 2.45f, sz = 0.42f), woodDark, specular = 0.2f)
                for (row in 0..2) {
                    for (bi in -2..2) {
                        shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(1.65f + bi * 0.44f, 0.82f + row * 0.66f, -3.76f, sx = 0.12f, sy = 0.38f, sz = 0.12f), wineRed, specular = 0.72f, emission = 0.08f)
                    }
                }
                // 3 candlelit white-cloth dining tables with chairs
                val tables = listOf(2.35f to 0.95f, 2.35f to -1.25f, -0.85f to 1.15f)
                for ((tx, tz) in tables) {
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(tx, 0.38f, tz, sx = 0.16f, sy = 0.74f, sz = 0.16f), blackMat, specular = 0.45f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(tx, 0.78f, tz, sx = 1.08f, sy = 0.08f, sz = 1.08f), whiteMat, specular = 0.32f)
                    shader.drawMesh(meshes.cylinder, vpMatrix, shader.buildModelMatrix(tx, 0.88f, tz, sx = 0.10f, sy = 0.20f, sz = 0.10f), warmBulb, specular = 0.6f, emission = 0.85f)
                    for (side in floatArrayOf(-0.74f, 0.74f)) {
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(tx + side, 0.44f, tz, sx = 0.42f, sy = 0.07f, sz = 0.42f), wineRed, specular = 0.18f)
                        shader.drawMesh(meshes.cube, vpMatrix, shader.buildModelMatrix(tx + side + (if (side > 0f) 0.16f else -0.16f), 0.74f, tz, sx = 0.06f, sy = 0.54f, sz = 0.40f), woodDark, specular = 0.18f)
                    }
                }
            }
        }

        // 5. Soft pulsing floor highlight ring at nearest station or interactive station spots
        for (st in interior.stations) {
            if (st.kind == InteriorStationKind.EXIT_DOOR) continue
            val d = hypot(playerX - st.x, playerZ - st.z)
            val isNear = d <= st.interactRadius
            val ringEm = if (isNear) 0.45f + abs(sin(timeSec * 4.2f)) * 0.30f else 0.08f
            val ringCol = if (isNear) goldMat else accentCol
            shader.drawMesh(
                meshes.ring, vpMatrix,
                shader.buildModelMatrix(st.x, 0.045f, st.z, rotXDeg = 90f, sx = 0.72f, sy = 0.72f, sz = 0.10f),
                ringCol, specular = 0.4f, emission = ringEm
            )
        }
    }
}
