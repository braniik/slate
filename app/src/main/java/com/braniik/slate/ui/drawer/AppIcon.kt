package com.braniik.slate.ui.drawer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Blank = ImageBitmap(1, 1)

@Composable
fun rememberAppIcon(info: AppInfo, sizeDp: Int): ImageBitmap {
    val sizePx = with(LocalDensity.current) { sizeDp.dp.roundToPx() }
    val icon = remember(info.key) { mutableStateOf(info.cachedBitmap(sizePx)) }
    LaunchedEffect(info, sizePx) {
        icon.value = info.cachedBitmap(sizePx) ?: withContext(Dispatchers.IO) { info.bitmap(sizePx) }
    }
    return icon.value ?: Blank
}