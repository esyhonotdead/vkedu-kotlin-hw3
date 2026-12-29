package com.vasko.vastur.presentation.ui.components.routes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoutePhotoTest {
    @Test
    fun usablePhotoUrl_keepsServerAddressAndQuery() {
        val url = "http://10.0.2.2:8080/api/v1/assets/route_1.jpg"
        assertEquals(url, usablePhotoUrl(" $url "))
        val remote = "https://images.test/stop.jpg?v=2"
        assertEquals(remote, usablePhotoUrl(remote))
    }

    @Test
    fun usablePhotoUrl_skipsMissingInvalidAndPlaceholderImages() {
        for (url in listOf(
            null,
            " ",
            "broken url",
            "file:///image.jpg",
            "https://example.com/stop1.jpg"
        )) {
            assertNull(usablePhotoUrl(url))
        }
    }
}
