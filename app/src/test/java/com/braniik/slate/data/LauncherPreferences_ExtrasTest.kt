package com.braniik.slate.data

import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherPreferencesExtrasTest : LauncherPreferencesTestBase() {
    @Test
    fun saveWallpaperConfig_default() = runWithDataStore { context, store ->
        assertFalse(store.data.first().contains(PreferenceKeys.WALLPAPER))

        val config = WallpaperConfig()

        context.saveWallpaperConfig(config)

        val prefs = store.data.first()
        assertTrue(prefs.contains(PreferenceKeys.WALLPAPER))
        // toJson validated in WallpaperConfigTest.kt
        assertEquals(config.toJson(), prefs[PreferenceKeys.WALLPAPER])
    }

    @Test
    fun wallpaperConfigFlow_missing() = runWithDataStore { context, store ->
        assertFalse(store.data.first().contains(PreferenceKeys.WALLPAPER))
        assertEquals(WallpaperConfig.fromJson(""), context.wallpaperConfigFlow().first())
    }

    @Test
    fun saveAndReadWallpaperConfig_roundTripsThroughPreferenceKey() = runWithDataStore { context, store ->
        val expected = WallpaperConfig.fromJson("""{"mode":"solid","color":-16777216}""")

        context.saveWallpaperConfig(expected)

        assertEquals(expected.toJson(), store.data.first()[PreferenceKeys.WALLPAPER])
        assertEquals(expected, context.wallpaperConfigFlow().first())
    }

    @Test
    fun wallpaperConfigFlow_passesCorruptStoredStringToFromJson() = runWithDataStore { context, store ->
        store.edit { it[PreferenceKeys.WALLPAPER] = "{bad json" }

        assertEquals(
            WallpaperConfig.fromJson("{bad json"),
            context.wallpaperConfigFlow().first()
        )
    }

    @Test
    fun iconPackFlow_missing() = runWithDataStore { context, store ->
        assertFalse(store.data.first().contains(PreferenceKeys.ICON_PACK))
        assertEquals("", context.iconPackFlow().first())
    }

    @Test
    fun saveAndReadIconPack_persistsAndClearsPackageName() = runWithDataStore { context, _ ->
        context.saveIconPack("com.example.iconpack")
        assertEquals("com.example.iconpack", context.iconPackFlow().first())

        context.saveIconPack("")
        assertEquals("", context.iconPackFlow().first())
    }
}