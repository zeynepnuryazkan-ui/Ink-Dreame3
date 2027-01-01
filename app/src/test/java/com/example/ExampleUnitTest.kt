package com.example

import com.example.data.model.HomeWallSegment
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.doesLineCrossBox
import com.example.data.model.isInsideHouse
import com.example.data.model.resolveWallCollision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testHouseAvoidanceLineCrossing() {
    // A path from south pier (-1.2, 16.5) to north cafe (-15.0, -12.0) crosses the house box [-7.6, 7.6] x [-5.8, 6.2]
    val crosses = doesLineCrossBox(
      -1.2f, 16.5f,
      -15.0f, -12.0f,
      -7.6f, 7.6f, -5.8f, 6.2f
    )
    assertTrue("Trajectory crossing the house center must be detected", crosses)

    // A path staying along west street x = -10.5 does not cross the house
    val clearPath = doesLineCrossBox(
      -10.5f, 9.5f,
      -10.5f, -12.0f,
      -7.6f, 7.6f, -5.8f, 6.2f
    )
    assertFalse("Street path outside the house box must not cross", clearPath)
  }

  @Test
  fun testInsideHouseCheck() {
    // Center of house (0, 0) is inside
    assertTrue(isInsideHouse(0f, 0f))
    // Outside venue is not inside house
    assertFalse(isInsideHouse(-15.5f, -11.5f))
    assertFalse(isInsideHouse(0f, 12f))
  }

  @Test
  fun testSolidWallBlocksMovement() {
    // Place a solid horizontal wall at gridX=2, gridZ=1 (North exterior wall, z = -4.95)
    val solidWall = HomeWallSegment(
      id = "w_solid",
      userId = "u1",
      gridX = 2,
      gridZ = 1,
      orientation = WallOrientation.NORTH,
      kind = WallKind.SOLID
    )
    val walls = listOf(solidWall)

    // Moving from outside (z = -5.8) towards inside (z = -4.5) through the solid wall
    val (resX, resZ) = resolveWallCollision(
      oldX = -4.125f,
      oldZ = -5.8f,
      targetX = -4.125f,
      targetZ = -4.5f,
      walls = walls,
      radius = 0.30f
    )
    assertTrue("Movement across solid wall must be stopped: resZ was $resZ", resZ <= -5.3f)
  }

  @Test
  fun testDoorWallAllowsMovement() {
    // Place a door wall at gridX=4, gridZ=7 (South door, z = 4.95, x = -0.825)
    val doorWall = HomeWallSegment(
      id = "w_door",
      userId = "u1",
      gridX = 4,
      gridZ = 7,
      orientation = WallOrientation.NORTH,
      kind = WallKind.DOOR
    )
    val walls = listOf(doorWall)

    // Moving from outside (z = 5.5) through the door to inside (z = 4.2)
    val (resX, resZ) = resolveWallCollision(
      oldX = -0.825f,
      oldZ = 5.5f,
      targetX = -0.825f,
      targetZ = 4.2f,
      walls = walls,
      radius = 0.30f
    )
    assertEquals(-0.825f, resX, 0.01f)
    assertEquals(4.2f, resZ, 0.01f)
  }
}
