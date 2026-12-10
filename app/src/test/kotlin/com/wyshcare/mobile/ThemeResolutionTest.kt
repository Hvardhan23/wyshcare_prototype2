package com.wyshcare.mobile

import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.navigation.TopLevelDestination
import com.wyshcare.mobile.ui.shouldUseDarkTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeResolutionTest {

    @Test
    fun `dark and light ignore the system setting`() {
        assertTrue(shouldUseDarkTheme(ThemeMode.DARK, systemInDarkTheme = false))
        assertFalse(shouldUseDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = true))
    }

    @Test
    fun `system follows the device`() {
        assertTrue(shouldUseDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = true))
        assertFalse(shouldUseDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = false))
    }

    @Test
    fun `four top-level destinations with unique routes, home first`() {
        val routes = TopLevelDestination.entries.map { it.route }
        assertEquals(4, routes.toSet().size)
        assertEquals("dashboard", routes.first())
    }
}
