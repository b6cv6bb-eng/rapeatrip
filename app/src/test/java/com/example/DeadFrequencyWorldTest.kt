package com.example

import com.example.data.RegionId
import com.example.data.VehicleState
import com.example.engine3d.WorldBuilder
import com.example.engine3d.WorldTerrain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeadFrequencyWorldTest {

    @Test
    fun roadAndTerrainAreContinuousAcrossAllFiveRegions() {
        var z = WorldTerrain.WORLD_MIN_Z
        var maxElevation = Float.NEGATIVE_INFINITY
        while (z <= WorldTerrain.WORLD_MAX_Z) {
            val rx = WorldTerrain.roadCenterX(z)
            val ry = WorldTerrain.terrainHeight(rx, z)
            assertFalse("NaN at z=$z", rx.isNaN() || ry.isNaN())
            assertTrue("Road must be marked on-road at z=$z", WorldTerrain.isOnRoad(rx, z))
            if (ry > maxElevation) maxElevation = ry
            z += 15f
        }
        assertTrue("Black Mountain should have substantial elevation > 30m", maxElevation > 30f)
    }

    @Test
    fun stationWagonRequiresReconstructionBeforeDriving() {
        val initial = VehicleState()
        assertFalse(initial.isDrivable)
        assertTrue(initial.missingPartsSummary.isNotEmpty())

        val rebuilt = initial.copy(
            engineInstalled = true,
            engineHealth = 80f,
            batteryInstalled = true,
            batteryCharge = 85f,
            radiatorInstalled = true,
            radiatorHealth = 85f,
            tireFlHealth = 85f,
            tireRrHealth = 85f,
            fuelLevel = 50f
        )
        assertTrue(rebuilt.isDrivable)
    }

    @Test
    fun worldInteractablesSpanAllFiveRegions() {
        val items = WorldBuilder.createInitialInteractables()
        val regionsCovered = items.map { it.region }.toSet()
        assertEquals(RegionId.entries.toSet(), regionsCovered)
    }
}
