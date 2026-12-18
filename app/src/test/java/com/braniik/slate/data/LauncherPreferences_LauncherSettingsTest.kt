package com.braniik.slate.data

import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherSettingsTest : LauncherPreferencesTestBase() {
    @Test
    fun launcherSettingsFlow_empty() = runWithDataStore { context, _ ->
        assertEquals(LauncherSettings(), context.launcherSettingsFlow().first())
    }

    @Test
    fun launcherSettingsFlow_legacyGridLayoutMode() = runWithDataStore { context, store ->
        store.edit { it[PreferenceKeys.LAYOUT_MODE] = "grid" }

        assertEquals("freescreen", context.launcherSettingsFlow().first().layoutMode)
    }

    @Test
    fun saveSettings() = runWithDataStore { context, _ ->
        context.saveSettings(
            LauncherSettings(
                setupDone = false,
                layoutMode = "list",
                listOrientation = "horizontal",
                toolbarPosition = "bottom",
                toolbarTitle = "custom",
                swipeSearch = true
            )
        )

        val actual = context.launcherSettingsFlow().first()
        assertTrue(actual.setupDone)
        assertEquals("list", actual.layoutMode)
        assertEquals("horizontal", actual.listOrientation)
        // saveSettings does not save the following (test against defaults)
        assertEquals("top", actual.toolbarPosition)
        assertEquals("slate", actual.toolbarTitle)
        assertEquals(false, actual.swipeSearch)
    }

    @Test
    fun save_individualSetters() = runWithDataStore { context, _ ->
        context.saveLayoutMode("freescreen")
        context.saveListOrientation("horizontal")
        context.saveToolbarPosition("left")
        context.saveToolbarTitle("This is a mock title")
        context.saveSwipeSearch(true)

        assertEquals(
            LauncherSettings(
                setupDone = false,
                layoutMode = "freescreen",
                listOrientation = "horizontal",
                toolbarPosition = "left",
                toolbarTitle = "This is a mock title",
                swipeSearch = true
            ),
            context.launcherSettingsFlow().first()
        )
    }
}