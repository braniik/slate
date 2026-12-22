package com.braniik.slate

import com.braniik.slate.data.HomeScreenApp
import com.braniik.slate.data.withDefaults
import org.junit.Assert.assertEquals
import org.junit.Test

class NewAppDefaultsTest {

    private val added = HomeScreenApp(
        packageName = "com.foo",
        userSerial = 10L,
        xPos = 120f,
        yPos = 340f,
        order = 4
    )

    @Test
    fun nothingSavedLeavesTheAppAsItIs() {
        assertEquals(added, added.withDefaults(null))
    }

    @Test
    fun takesTheLookButKeepsIdentityAndPlace() {
        val defaults = HomeScreenApp(
            packageName = "",
            iconSizeDp = 72,
            showLabel = false,
            listTextSizeSp = 20,
            listIconSizeDp = 48,
            iconShape = "hexagon",
            rotationDeg = 45f,
            xPos = 1f,
            yPos = 2f,
            order = 9
        )
        val expected = HomeScreenApp(
            packageName = "com.foo",
            userSerial = 10L,
            iconSizeDp = 72,
            showLabel = false,
            listTextSizeSp = 20,
            listIconSizeDp = 48,
            iconShape = "hexagon",
            rotationDeg = 45f,
            xPos = 120f,
            yPos = 340f,
            order = 4
        )
        assertEquals(expected, added.withDefaults(defaults))
    }
}