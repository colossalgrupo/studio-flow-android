package com.colossalgrupo.studioflow.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class NearbyTest {

    private val distances = mapOf("salvador" to 1_450_000f, "pinheiros" to 800f, "santos" to 55_000f, "moema" to 6_000f)
    private val places = distances.keys.toList() + "sem posição"

    @Test
    fun `keeps only places within the radius as nearby, closest first`() {
        val (near, far) = splitByDistance(places, origin = true) { distances[it] }

        assertEquals(listOf("pinheiros", "moema"), near)
        assertEquals(listOf("santos", "salvador", "sem posição"), far)
    }

    @Test
    fun `without an origin nothing is hidden`() {
        val (near, far) = splitByDistance(places, origin = false) { null }

        assertEquals(places, near)
        assertEquals(emptyList<String>(), far)
    }
}
