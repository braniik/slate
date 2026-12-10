package com.braniik.slate.data

import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperConfigTest {
    private val black = 0xFF000000.toInt()
    private val white = 0xFFFFFFFF.toInt()

    @Test
    fun toJson_allFields() {
        val config = WallpaperConfig(
            mode = "gradient",
            solidColor = 0xFF112233.toInt(),
            gradientStart = black,
            gradientEnd = white,
            gradientDirection = "left_to_right",
            imagePath = "/data/wall.png",
            imageDominantColor = 0xFF445566.toInt()
        )

        val json = JSONObject(config.toJson())

        assertEquals("gradient", json.getString("mode"))
        assertEquals(0xFF112233.toInt(), json.getInt("solidColor"))
        assertEquals(black, json.getInt("gradientStart"))
        assertEquals(white, json.getInt("gradientEnd"))
        assertEquals("left_to_right", json.getString("gradientDirection"))
        assertEquals("/data/wall.png", json.getString("imagePath"))
        assertEquals(0xFF445566.toInt(), json.getInt("imageDominantColor"))
    }

    @Test
    fun fromJson_allFields() {
        val expected = WallpaperConfig(
            mode = "system",
            solidColor = 0xFFEEDDCC.toInt(),
            gradientStart = white,
            gradientEnd = black,
            gradientDirection = "bottom_to_top",
            imagePath = "/data/sun.jpg",
            imageDominantColor = 0xFFBBAA99.toInt()
        )
        val raw = """
            {
                "mode": "system",
                "solidColor": 4293844428,
                "gradientStart": 4294967295,
                "gradientEnd": 4278190080,
                "gradientDirection": "bottom_to_top",
                "imagePath": "/data/sun.jpg",
                "imageDominantColor": 4290488985
            }
        """.trimIndent()

        assertEquals(expected, WallpaperConfig.fromJson(raw))
    }

    @Test
    fun fromJson_defaultsForEmptyOrInvalid() {
        val default = WallpaperConfig()

        assertEquals(default, WallpaperConfig.fromJson(""))
        assertEquals(default, WallpaperConfig.fromJson("{}"))
        assertEquals(default, WallpaperConfig.fromJson("{not json"))
    }

    @Test
    fun jsonRoundTrip() {
        val original = WallpaperConfig(
            mode = "image",
            solidColor = 0xFF123456.toInt(),
            gradientStart = 0xFF654321.toInt(),
            gradientEnd = 0xFFABCDEF.toInt(),
            gradientDirection = "bottom_right_to_top_left",
            imagePath = "/files/bg.webp",
            imageDominantColor = white
        )

        assertEquals(original, WallpaperConfig.fromJson(original.toJson()))
    }

    @Test
    fun textColor_picksForegroundForSolidAndImageModes() {
        assertEquals(LightText, WallpaperConfig(mode = "image", imageDominantColor = black, solidColor = white).textColor())
        assertEquals(DarkText, WallpaperConfig(mode = "image", imageDominantColor = white, solidColor = black).textColor())

        assertEquals(LightText, WallpaperConfig(mode = "gradient", gradientStart = black, gradientEnd = black).textColor())
        assertEquals(DarkText, WallpaperConfig(mode = "gradient", gradientStart = white, gradientEnd = white).textColor())

        assertEquals(LightText, WallpaperConfig(mode = "solid", solidColor = black).textColor())
        assertEquals(DarkText, WallpaperConfig(mode = "solid", solidColor = white).textColor())

        assertEquals(LightText, WallpaperConfig(mode = "system", solidColor = black).textColor())
        assertEquals(DarkText, WallpaperConfig(mode = "system", solidColor = white).textColor())
    }

    @Test
    fun textColorAt_gradientsAlongXorYaxis() {
        val topToBottom = WallpaperConfig(
            mode = "gradient",
            gradientStart = black,
            gradientEnd = white,
            gradientDirection = "top_to_bottom"
        )
        assertEquals(LightText, topToBottom.textColorAt("top"))
        assertEquals(DarkText, topToBottom.textColorAt("bottom"))
        assertEquals(LightText, topToBottom.textColorAt("left"))
        assertEquals(LightText, topToBottom.textColorAt("right"))

        val bottomToTop = topToBottom.copy(gradientDirection = "bottom_to_top")
        assertEquals(DarkText, bottomToTop.textColorAt("top"))
        assertEquals(LightText, bottomToTop.textColorAt("bottom"))
        assertEquals(LightText, bottomToTop.textColorAt("left"))
        assertEquals(LightText, bottomToTop.textColorAt("right"))

        val leftToRight = topToBottom.copy(gradientDirection = "left_to_right")
        assertEquals(LightText, leftToRight.textColorAt("left"))
        assertEquals(DarkText, leftToRight.textColorAt("right"))
        assertEquals(LightText, leftToRight.textColorAt("top"))
        assertEquals(LightText, leftToRight.textColorAt("bottom"))

        val rightToLeft = topToBottom.copy(gradientDirection = "right_to_left")
        assertEquals(DarkText, rightToLeft.textColorAt("left"))
        assertEquals(LightText, rightToLeft.textColorAt("right"))
        assertEquals(LightText, rightToLeft.textColorAt("top"))
        assertEquals(LightText, rightToLeft.textColorAt("bottom"))
    }

    @Test
    fun textColorAt_gradientAlongDiagonals() {
        val tlToBr = WallpaperConfig(
            mode = "gradient",
            gradientStart = black,
            gradientEnd = white,
            gradientDirection = "top_left_to_bottom_right"
        )
        assertEquals(LightText, tlToBr.textColorAt("top"))
        assertEquals(DarkText, tlToBr.textColorAt("bottom"))
        assertEquals(LightText, tlToBr.textColorAt("left"))
        assertEquals(DarkText, tlToBr.textColorAt("right"))

        val trToBl = tlToBr.copy(gradientDirection = "top_right_to_bottom_left")
        assertEquals(LightText, trToBl.textColorAt("top"))
        assertEquals(DarkText, trToBl.textColorAt("bottom"))
        assertEquals(DarkText, trToBl.textColorAt("left"))
        assertEquals(LightText, trToBl.textColorAt("right"))

        val blToTr = tlToBr.copy(gradientDirection = "bottom_left_to_top_right")
        assertEquals(DarkText, blToTr.textColorAt("top"))
        assertEquals(LightText, blToTr.textColorAt("bottom"))
        assertEquals(LightText, blToTr.textColorAt("left"))
        assertEquals(DarkText, blToTr.textColorAt("right"))

        val brToTl = tlToBr.copy(gradientDirection = "bottom_right_to_top_left")
        assertEquals(DarkText, brToTl.textColorAt("top"))
        assertEquals(LightText, brToTl.textColorAt("bottom"))
        assertEquals(DarkText, brToTl.textColorAt("left"))
        assertEquals(LightText, brToTl.textColorAt("right"))
    }

    @Test
    fun textColorAt_unknownDirectionAndNonGradientModesUseMidpoint() {
        val unknownDir = WallpaperConfig(
            mode = "gradient",
            gradientStart = black,
            gradientEnd = white,
            gradientDirection = "radial"
        )
        assertEquals(unknownDir.textColor(), unknownDir.textColorAt("top"))

        val solid = WallpaperConfig(mode = "solid", solidColor = black)
        assertEquals(LightText, solid.textColorAt("top"))
        assertEquals(LightText, solid.textColorAt("bottom"))
    }

    @Test
    fun gradientAxisFractions_mapsAllDirectionsAndFallsBackToTopToBottom() {
        assertArrayEquals(floatArrayOf(0f, 0f, 0f, 1f), gradientAxisFractions("top_to_bottom"), 0f)
        assertArrayEquals(floatArrayOf(0f, 1f, 0f, 0f), gradientAxisFractions("bottom_to_top"), 0f)
        assertArrayEquals(floatArrayOf(0f, 0f, 1f, 0f), gradientAxisFractions("left_to_right"), 0f)
        assertArrayEquals(floatArrayOf(1f, 0f, 0f, 0f), gradientAxisFractions("right_to_left"), 0f)
        assertArrayEquals(floatArrayOf(0f, 0f, 1f, 1f), gradientAxisFractions("top_left_to_bottom_right"), 0f)
        assertArrayEquals(floatArrayOf(1f, 0f, 0f, 1f), gradientAxisFractions("top_right_to_bottom_left"), 0f)
        assertArrayEquals(floatArrayOf(0f, 1f, 1f, 0f), gradientAxisFractions("bottom_left_to_top_right"), 0f)
        assertArrayEquals(floatArrayOf(1f, 1f, 0f, 0f), gradientAxisFractions("bottom_right_to_top_left"), 0f)
        assertArrayEquals(floatArrayOf(0f, 0f, 0f, 1f), gradientAxisFractions("unknown"), 0f)
    }
}