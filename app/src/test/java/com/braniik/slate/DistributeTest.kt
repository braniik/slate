package com.braniik.slate

import androidx.compose.ui.geometry.Size
import com.braniik.slate.data.HomeScreenApp
import com.braniik.slate.ui.drawer.freescreen.Axis
import com.braniik.slate.ui.drawer.freescreen.distribute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DistributeTest {
    private fun app(pkg: String, x: Float, y: Float): HomeScreenApp =
        HomeScreenApp(packageName = pkg, xPos = x, yPos = y)

    @Test
    fun invalidAxis() {
        val exception = assertThrows(IllegalArgumentException::class.java) {
            val appsMap = mapOf(
                app("one", 1f, 1f) to Size(1f, 1f),
                app("two", 2f, 2f) to Size(2f, 2f),
                app("three", 3f, 3f) to Size(3f, 3f)
            )
            distribute(Axis.Z, appsMap)
        }
        assertEquals("Invalid axis: Z", exception.message)
    }

    @Test
    fun lessThanThreeApps() {
        val appsMap = mapOf(
            app("one", 1f, 1f) to Size(1f, 1f),
            app("two", 2f, 2f) to Size(2f, 2f),
        )
        assertEquals(appsMap.keys.toList(), distribute(Axis.X, appsMap))
    }

    @Test
    fun xAxisThreeApps() {
        val appsMap = mapOf(
            app("one", 1f, 5f) to Size(3f, 3f),
            app("two", 2f, 6f) to Size(3f, 3f),
            app("three", 10f, 3f) to Size(3f, 3f)
        )
        assertEquals(
            listOf(
                app("one", 1f, 5f),
                app("two", 5.5f, 6f),
                app("three", 10f, 3f)
            ),
            distribute(Axis.X, appsMap)
        )
    }

    @Test
    fun yAxisFourApps() {
        val appsMap = mapOf(
            app("one", 1f, 5f) to Size(3f, 3f),
            app("two", 2f, 6f) to Size(3f, 3f),
            app("three", 3f, 7f) to Size(3f, 3f),
            app("four", 4f, 14f) to Size(3f, 3f),
        )
        assertEquals(
            listOf(
                app("one", 1f, 5f),
                app("two", 2f, 8f),
                app("three", 3f, 11f),
                app("four", 4f, 14f),
            ),
            distribute(Axis.Y, appsMap)
        )
    }

    @Test
    fun appsOutOfOrder() {
        val appsMap = mapOf(
            app("one", 1f, 5f) to Size(3f, 3f),
            app("three", 10f, 3f) to Size(3f, 3f),
            app("two", 2f, 6f) to Size(3f, 3f),
        )
        assertEquals(
            listOf(
                app("one", 1f, 5f),
                app("two", 5.5f, 6f),
                app("three", 10f, 3f)
            ),
            distribute(Axis.X, appsMap)
        )
    }
}