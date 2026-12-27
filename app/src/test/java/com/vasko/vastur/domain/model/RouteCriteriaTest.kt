package com.vasko.vastur.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteCriteriaTest {
    @Test
    fun tags_containThemesAndTransport() {
        val criteria = RouteCriteria(themes = setOf("История", "Природа"), transport = "Пешком")
        assertEquals(listOf("История", "Природа", "Пешком"), criteria.tags)
    }

    @Test
    fun isEmpty_whenNothingIsSelected() {
        assertTrue(RouteCriteria().isEmpty())
        assertTrue(RouteCriteria(city = "  ").isEmpty())
    }

    @Test
    fun isNotEmpty_whenAnyFilterIsSelected() {
        assertFalse(RouteCriteria(city = "Москва").isEmpty())
        assertFalse(RouteCriteria(themes = setOf("История")).isEmpty())
        assertFalse(RouteCriteria(transport = "Пешком").isEmpty())
    }
}
