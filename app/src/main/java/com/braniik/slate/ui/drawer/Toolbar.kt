package com.braniik.slate.ui.drawer

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BorderInner
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braniik.slate.data.LocalToolbarTextColor
import com.composables.icons.lucide.AlignHorizontalDistributeCenter
import com.composables.icons.lucide.Lucide

@Composable
internal fun Toolbar(
    mode: HomeMode,
    showSettings: Boolean,
    position: String,
    title: String,
    showPattern: Boolean,
    patternMode: Boolean,
    showDistribute: Boolean,
    selectionActive: Boolean,
    onModeChange: (HomeMode) -> Unit,
    onSettingsToggle: () -> Unit,
    onPatternToggle: () -> Unit,
    onDistribute: () -> Unit,
    onBlanketSet: () -> Unit
) {
    val actions: @Composable (vertical: Boolean) -> Unit = { vertical ->
        ToolbarActions(
            vertical = vertical,
            mode = mode,
            showSettings = showSettings,
            showPattern = showPattern,
            patternMode = patternMode,
            showDistribute = showDistribute,
            selectionActive = selectionActive,
            onModeChange = onModeChange,
            onSettingsToggle = onSettingsToggle,
            onPatternToggle = onPatternToggle,
            onDistribute = onDistribute,
            onBlanketSet = onBlanketSet
        )
    }

    if (position == "left" || position == "right") {
        VerticalToolbar(position, title) { actions(true) }
    } else {
        HorizontalToolbar(position, title) { actions(false) }
    }
}

@Composable
private fun HorizontalToolbar(
    position: String,
    title: String,
    actions: @Composable () -> Unit
) {
    val textColor = LocalToolbarTextColor.current
    val insets = if (position == "bottom") Modifier.navigationBarsPadding()
    else Modifier.statusBarsPadding()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(insets)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolbarTitle(title, textColor)
        actions()
    }
}

@Composable
private fun RowScope.ToolbarTitle(title: String, textColor: Color) {
    if (title.isBlank()) {
        Spacer(Modifier)
        return
    }
    Text(
        title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Light,
        color = textColor,
        letterSpacing = 4.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false)
    )
}

@Composable
private fun VerticalToolbar(
    position: String,
    title: String,
    actions: @Composable () -> Unit
) {
    val textColor = LocalToolbarTextColor.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VerticalToolbarTitle(title, textColor, (position == "right"))
        actions()
    }
}

@Composable
private fun ColumnScope.VerticalToolbarTitle(title: String, textColor: Color, rotateClockwise : Boolean) {
    if (title.isBlank()) {
        Spacer(Modifier)
        return
    }

    Text(
        title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Light,
        color = textColor,
        letterSpacing = 4.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false).rotateVertically(rotateClockwise)
    )
}

// Influenced by https://dev.to/vladleesi/vertical-text-in-jetpack-compose-without-rotation-width-problems-4n2m
private fun Modifier.rotateVertically(rotateClockwise: Boolean): Modifier {
    // Swap height and width (because it is rotated 90 degrees)
    val adjustBounds = layout { m, c ->
        val p = m.measure(
            // Keep within existing bounds
            c.copy(
                minWidth = c.minHeight,
                maxWidth = c.maxHeight,
                minHeight = c.minWidth,
                maxHeight = c.maxWidth
            )
        )
        // Swapped height and width (because it is rotated)
        val h = p.width
        val w = p.height
        layout(w, h) {
            // Reposition after rotation
            p.place(
                x = -h / 2 + w / 2,
                y = -w / 2 + h / 2
            )
        }
    }

    return this
        .then(Modifier.rotate(if (rotateClockwise) 90f else -90f))
        .then(adjustBounds)
}

@Composable
private fun ToolbarActions(
    vertical: Boolean,
    mode: HomeMode,
    showSettings: Boolean,
    showPattern: Boolean,
    patternMode: Boolean,
    showDistribute: Boolean,
    selectionActive: Boolean,
    onModeChange: (HomeMode) -> Unit,
    onSettingsToggle: () -> Unit,
    onPatternToggle: () -> Unit,
    onDistribute: () -> Unit,
    onBlanketSet: () -> Unit
) {
    val buttons: @Composable () -> Unit = {
        ToolbarIcon(Icons.Filled.Settings, "settings", showSettings) { onSettingsToggle() }
        ToolbarIcon(Icons.Filled.Add, "add", mode == HomeMode.ADDING) { onModeChange(HomeMode.ADDING) }
        ToolbarIcon(Icons.Filled.Edit, "edit", mode == HomeMode.EDITING) { onModeChange(HomeMode.EDITING) }
        if (mode == HomeMode.EDITING && showPattern) {
            ToolbarIcon(Icons.Filled.BorderInner, "guide patterns", patternMode) { onPatternToggle() }
        }
        if (mode == HomeMode.EDITING && showDistribute) {
            ToolbarIcon(Lucide.AlignHorizontalDistributeCenter, "distribute", true) { onDistribute() }
        }
        if (mode == HomeMode.EDITING) {
            ToolbarIcon(
                Icons.Filled.Tune,
                if (selectionActive) "edit selection" else "blanket set",
                selectionActive
            ) { onBlanketSet() }
        }
        ToolbarIcon(Icons.Filled.Delete, "remove", mode == HomeMode.DELETING) { onModeChange(HomeMode.DELETING) }
    }

    if (vertical) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) { buttons() }
    } else {
        Row { buttons() }
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val foreground = LocalToolbarTextColor.current
    val tint by animateColorAsState(
        if (active) foreground else foreground.copy(alpha = 0.55f),
        label = "toolbar_$label"
    )
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
    }
}