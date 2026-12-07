package com.braniik.slate

import android.app.WallpaperManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.braniik.slate.data.LocalToolbarTextColor
import com.braniik.slate.data.LocalWallpaperImage
import com.braniik.slate.data.LocalWallpaperTextColor
import com.braniik.slate.data.WallpaperConfig
import com.braniik.slate.data.launcherSettingsFlow
import com.braniik.slate.data.loadWallpaperBitmap
import com.braniik.slate.data.resolveContentForeground
import com.braniik.slate.data.resolveEdgeForeground
import com.braniik.slate.data.saveSettings
import com.braniik.slate.data.systemWallpaperDarkTextFlow
import com.braniik.slate.data.wallpaperBackground
import com.braniik.slate.data.wallpaperConfigFlow
import com.braniik.slate.ui.SystemBarAppearance
import com.braniik.slate.ui.drawer.AppDrawerScreen
import com.braniik.slate.ui.setup.SetupScreen
import com.braniik.slate.ui.theme.SlateTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val homeResetSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SlateTheme {
                SlateApp(homeResetSignal.intValue)
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        runCatching {
            WallpaperManager.getInstance(this).setWallpaperOffsets(window.decorView.windowToken, 0.5f, 0.5f)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeResetSignal.intValue++
    }
}

@Composable
fun SlateApp(homeResetSignal: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val settings by remember { context.launcherSettingsFlow() }.collectAsState(initial = null)
    val wallpaper by remember { context.wallpaperConfigFlow() }.collectAsState(initial = WallpaperConfig(mode = "system"))

    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(wallpaper.mode, wallpaper.imagePath) {
        imageBitmap = if (wallpaper.mode == "image" && wallpaper.imagePath.isNotBlank())
            withContext(Dispatchers.IO) { loadWallpaperBitmap(wallpaper.imagePath) }
        else null
    }

    val systemDarkText by remember(wallpaper.mode) {
        if (wallpaper.mode == "system") context.systemWallpaperDarkTextFlow() else flowOf(null)
    }.collectAsState(initial = null)

    val toolbarPos = settings?.toolbarPosition ?: "top"
    var screenSize by remember { mutableStateOf(IntSize.Zero) }

    val toolbarTextColor = remember(wallpaper, imageBitmap, systemDarkText, toolbarPos, screenSize) {
        resolveEdgeForeground(wallpaper, imageBitmap, systemDarkText, screenSize.width, screenSize.height, toolbarPos)
    }

    val statusBarForeground = remember(wallpaper, imageBitmap, systemDarkText, screenSize) {
        resolveEdgeForeground(wallpaper, imageBitmap, systemDarkText, screenSize.width, screenSize.height, "top")
    }
    val navBarForeground = remember(wallpaper, imageBitmap, systemDarkText, screenSize) {
        resolveEdgeForeground(wallpaper, imageBitmap, systemDarkText, screenSize.width, screenSize.height, "bottom")
    }

    SystemBarAppearance(statusBarForeground, navBarForeground)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { screenSize = it }
            .wallpaperBackground(wallpaper, imageBitmap)
    ) {
        CompositionLocalProvider(
            LocalWallpaperTextColor provides resolveContentForeground(wallpaper, systemDarkText),
            LocalToolbarTextColor provides toolbarTextColor,
            LocalWallpaperImage provides imageBitmap
        ) {
            when {
                settings == null -> {}
                !settings!!.setupDone -> {
                    SetupScreen { chosenSettings ->
                        scope.launch {
                            context.saveSettings(chosenSettings)
                        }
                    }
                }
                else -> {
                    AppDrawerScreen(
                        settings = settings!!,
                        homeResetSignal = homeResetSignal
                    )
                }
            }
        }
    }
}