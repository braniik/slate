package com.braniik.slate.ui.drawer.freescreen

import androidx.compose.ui.geometry.Size
import com.braniik.slate.data.HomeScreenApp

private data class SizedIcon(
    val app: HomeScreenApp,
    val position: Float,
    val size: Float
) {
    val center: Float get() = position + (size / 2f)

    fun withCenter(
        center: Float,
        updatePos: (HomeScreenApp, Float) -> HomeScreenApp
    ): HomeScreenApp {
        return updatePos(app, center - (size / 2f))
    }
}

fun distribute(axis: Axis, appToSizeMap: Map<HomeScreenApp, Size>): List<HomeScreenApp> {
    if (appToSizeMap.size < 3)
        return appToSizeMap.keys.toList()

    val (getPos, getSize, withPos) = when (axis) {
        Axis.X -> Triple(HomeScreenApp::xPos, Size::width) { app: HomeScreenApp, x: Float -> app.copy(xPos = x) }
        Axis.Y -> Triple(HomeScreenApp::yPos, Size::height) { app: HomeScreenApp, y: Float -> app.copy(yPos = y) }
        else -> throw IllegalArgumentException("Invalid axis: $axis")
    }

    val sortedItems = appToSizeMap.map { (app, size) ->
        SizedIcon(
            app = app,
            position = getPos(app),
            size = getSize(size)
        )
    }.sortedBy(SizedIcon::center)

    val lastIndex = sortedItems.lastIndex
    val firstCenter = sortedItems.first().center
    val spacing = (sortedItems.last().center - firstCenter) / lastIndex

    return sortedItems.mapIndexed { i, icon ->
        if (i in 1 until lastIndex) {
            icon.withCenter(firstCenter + (i * spacing), withPos)
        } else {
            icon.app
        }
    }
}