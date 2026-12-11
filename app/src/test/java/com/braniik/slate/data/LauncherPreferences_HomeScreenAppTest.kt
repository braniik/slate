package com.braniik.slate.data

import kotlinx.coroutines.flow.first
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeScreenAppTest : LauncherPreferencesTestBase() {
    @Test
    fun test_key() {
        val withDefaultUserSerial = HomeScreenApp(packageName = "com.example.app")
        assertEquals(0L, withDefaultUserSerial.userSerial)
        assertEquals("com.example.app:0", withDefaultUserSerial.key)

        assertEquals("com.example.app:10", HomeScreenApp(packageName = "com.example.app", userSerial = 10L).key)
    }

    @Test
    fun toJson_allFields() {
        val json = HomeScreenApp(
            packageName = "com.example.app",
            userSerial = 10L,
            iconSizeDp = 64,
            showLabel = false,
            listTextSizeSp = 18,
            listIconSizeDp = 40,
            iconShape = "squircle",
            rotationDeg = -15.5f,
            xPos = 12.25f,
            yPos = 99.75f,
            order = 3
        ).toJson()

        assertEquals("com.example.app", json.getString("packageName"))
        assertEquals(10L, json.getLong("userSerial"))
        assertEquals(64, json.getInt("iconSizeDp"))
        assertFalse(json.getBoolean("showLabel"))
        assertEquals(18, json.getInt("listTextSizeSp"))
        assertEquals(40, json.getInt("listIconSizeDp"))
        assertEquals("squircle", json.getString("iconShape"))
        assertEquals(-15.5, json.getDouble("rotationDeg"), 0.0001)
        assertEquals(12.25, json.getDouble("xPos"), 0.0001)
        assertEquals(99.75, json.getDouble("yPos"), 0.0001)
        assertEquals(3, json.getInt("order"))
    }

    @Test
    fun toHomeScreenApp_single() {
        val app = JSONObject(
            """
                {
                    "packageName": "com.example.min",
                    "iconShape": "square",
                    "order": 5
                }
            """.trimIndent()
        ).toHomeScreenApp()

        assertEquals("com.example.min", app.packageName)
        assertEquals("square", app.iconShape)
        assertEquals(5, app.order)
    }

    @Test
    fun toHomeScreenApp_verifyDefaults() {
        val app = JSONObject("""{"packageName":"com.example.min"}""").toHomeScreenApp()

        assertEquals(HomeScreenApp(packageName = "com.example.min"), app)
    }

    @Test
    fun toHomeScreenApps_toHomeScreen_list() {
        val input = """
            [
                {"packageName":"com.gmail","iconSizeDp":28,"showLabel":false},
                {"packageName":"com.google.maps","iconShape":"hexagon","rotationDeg":90.0}
            ]
        """.trimIndent()
        val actual = input.toHomeScreenApps()

        assertEquals(2, actual.size)

        assertEquals("com.gmail", actual[0].packageName)
        assertEquals(28, actual[0].iconSizeDp)
        assertEquals(false, actual[0].showLabel)

        assertEquals("com.google.maps", actual[1].packageName)
        assertEquals("hexagon", actual[1].iconShape)
        assertEquals(90f, actual[1].rotationDeg)
    }

    @Test
    fun toHomeScreenApps_blank() {
        assertEquals(emptyList<HomeScreenApp>(), "".toHomeScreenApps())
        assertEquals(emptyList<HomeScreenApp>(), "   \n\t ".toHomeScreenApps())
    }

    @Test
    fun toHomeScreenApps_malformed() {
        assertEquals(emptyList<HomeScreenApp>(), "{not json".toHomeScreenApps())
        assertEquals(emptyList<HomeScreenApp>(), """{"packageName":"not-an-array"}""".toHomeScreenApps())
    }

    @Test
    fun toHomeScreenApps_partialCorruption() {
        val mixed = """
            [
              {"packageName":"com.example.ok"},
              {"iconSizeDp":64}
            ]
        """.trimIndent()

        assertEquals(emptyList<HomeScreenApp>(), mixed.toHomeScreenApps())
    }

    @Test
    fun jsonRoundTrip_single() {
        val original = HomeScreenApp(
            packageName = "com.example.app",
            userSerial = 7L,
            iconSizeDp = 48,
            showLabel = false,
            listTextSizeSp = 14,
            listIconSizeDp = 28,
            iconShape = "hexagon",
            rotationDeg = 45.5f,
            xPos = 0.25f,
            yPos = 0.75f,
            order = 2
        )

        assertEquals(original, original.toJson().toHomeScreenApp())
    }

    @Test
    fun jsonRoundTrip_list() {
        val apps = listOf(
            HomeScreenApp(packageName = "com.example.one", order = 0),
            HomeScreenApp(packageName = "com.example.two", userSerial = 10L, order = 1)
        )

        assertEquals(apps, apps.toJsonString().toHomeScreenApps())
    }

    @Test
    fun jsonRoundTrip_emptyList() {
        assertEquals(emptyList<HomeScreenApp>(), emptyList<HomeScreenApp>().toJsonString().toHomeScreenApps())
    }

    @Test
    fun homeScreenAppsFlow_empty() = runWithDataStore { context, store ->
        assertFalse(store.data.first().contains(PreferenceKeys.HOME_SCREEN_APPS))

        assertEquals(emptyList<HomeScreenApp>(), context.homeScreenAppsFlow().first())
    }

    @Test
    fun saveHomeScreenApps() = runWithDataStore { context, store ->
        assertFalse(store.data.first().contains(PreferenceKeys.HOME_SCREEN_APPS))

        val apps = listOf(
            HomeScreenApp(packageName = "com.example.one", xPos = 10f, yPos = 20f, order = 0),
            HomeScreenApp(packageName = "com.example.two", userSerial = 10L, order = 1)
        )

        context.saveHomeScreenApps(apps)

        val prefs = store.data.first()
        assertTrue(prefs.contains(PreferenceKeys.HOME_SCREEN_APPS))
        assertEquals(apps.toJsonString(), prefs[PreferenceKeys.HOME_SCREEN_APPS])
    }

    @Test
    fun saveAndReadHomeScreenApps() = runWithDataStore { context, _ ->
        val apps = listOf(
            HomeScreenApp(packageName = "com.example.one", xPos = 10f, yPos = 20f, order = 0),
            HomeScreenApp(packageName = "com.example.two", userSerial = 10L, order = 1)
        )

        context.saveHomeScreenApps(apps)

        assertEquals(apps, context.homeScreenAppsFlow().first())
    }
}