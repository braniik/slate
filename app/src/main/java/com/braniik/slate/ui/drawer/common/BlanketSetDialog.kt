package com.braniik.slate.ui.drawer.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.braniik.slate.data.HomeScreenApp
import com.braniik.slate.ui.theme.SlateBackground
import com.braniik.slate.ui.theme.SlateOnBackground
import com.braniik.slate.ui.theme.SlateSubtle

private val sliderColors
    @Composable get() = SliderDefaults.colors(
        thumbColor = SlateOnBackground,
        activeTrackColor = SlateOnBackground,
        inactiveTrackColor = SlateSubtle
    )

private val switchColors
    @Composable get() = SwitchDefaults.colors(
        checkedThumbColor = SlateOnBackground,
        checkedTrackColor = SlateSubtle,
        uncheckedThumbColor = SlateSubtle,
        uncheckedTrackColor = SlateBackground
    )

private val checkboxColors
    @Composable get() = CheckboxDefaults.colors(
        checkedColor = SlateOnBackground,
        checkmarkColor = SlateBackground,
        uncheckedColor = SlateSubtle
    )

@Composable
fun BlanketSetDialog(
    isFreescreen: Boolean,
    selectedCount: Int = 0,
    newAppDefaults: HomeScreenApp?,
    onDismiss: () -> Unit,
    onApply: (transform: HomeScreenApp.() -> HomeScreenApp, forNewApps: Boolean) -> Unit
) {
    val title = when (selectedCount) {
        0 -> "all apps"
        1 -> "1 app"
        else -> "$selectedCount apps"
    }
    val start = newAppDefaults ?: HomeScreenApp(packageName = "")
    var forNewApps by remember { mutableStateOf(newAppDefaults != null) }
    val onSave: (HomeScreenApp.() -> HomeScreenApp) -> Unit = { onApply(it, forNewApps) }
    val newAppsOption: @Composable () -> Unit = {
        if (selectedCount == 0) NewAppsCheckbox(forNewApps) { forNewApps = it }
    }

    if (isFreescreen) FreescreenBlanket(title, start, onDismiss, onSave, newAppsOption)
    else ListBlanket(title, start, onDismiss, onSave, newAppsOption)
}

@Composable
private fun NewAppsCheckbox(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange)
            .heightIn(min = 48.dp)
    ) {
        OptionLabel("also use for new apps")
        Checkbox(checked = checked, onCheckedChange = null, colors = checkboxColors)
    }
}

@Composable
private fun FreescreenBlanket(
    title: String,
    start: HomeScreenApp,
    onDismiss: () -> Unit,
    onApply: (HomeScreenApp.() -> HomeScreenApp) -> Unit,
    newAppsOption: @Composable () -> Unit
) {
    var iconSize by remember { mutableIntStateOf(start.iconSizeDp) }
    var showLabel by remember { mutableStateOf(start.showLabel) }
    var iconShape by remember { mutableStateOf(start.iconShape) }
    var rotation by remember { mutableFloatStateOf(start.rotationDeg) }

    EditDialogShell(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            onApply {
                val shift = (iconSize - iconSizeDp) / 2f
                copy(
                    iconSizeDp = iconSize,
                    showLabel = showLabel,
                    iconShape = iconShape,
                    rotationDeg = rotation,
                    xPos = xPos - shift,
                    yPos = yPos - shift
                )
            }
        }
    ) {
        OptionLabel("icon size — ${iconSize}dp")
        Slider(
            value = iconSize.toFloat(),
            onValueChange = { iconSize = it.toInt() },
            valueRange = 32f..96f,
            steps = 15,
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OptionLabel("icon shape")
        Spacer(Modifier.height(4.dp))
        IconShapePicker(selected = iconShape, onSelect = { iconShape = it })

        Spacer(Modifier.height(16.dp))

        OptionLabel("rotation — ${rotation.toInt()}°")
        Slider(
            value = rotation,
            onValueChange = { rotation = it },
            valueRange = -360f..360f,
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            OptionLabel("show name")
            Switch(
                checked = showLabel,
                onCheckedChange = { showLabel = it },
                colors = switchColors
            )
        }

        newAppsOption()
    }
}

@Composable
private fun ListBlanket(
    title: String,
    start: HomeScreenApp,
    onDismiss: () -> Unit,
    onApply: (HomeScreenApp.() -> HomeScreenApp) -> Unit,
    newAppsOption: @Composable () -> Unit
) {
    var textSize by remember { mutableIntStateOf(start.listTextSizeSp) }
    var iconSize by remember { mutableIntStateOf(start.listIconSizeDp) }
    var showIcon by remember { mutableStateOf(start.showLabel) }
    var iconShape by remember { mutableStateOf(start.iconShape) }
    var rotation by remember { mutableFloatStateOf(start.rotationDeg) }

    EditDialogShell(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            onApply { copy(listTextSizeSp = textSize, listIconSizeDp = iconSize, showLabel = showIcon, iconShape = iconShape, rotationDeg = rotation) }
        }
    ) {
        OptionLabel("text size — ${textSize}sp")
        Slider(
            value = textSize.toFloat(),
            onValueChange = { textSize = it.toInt() },
            valueRange = 12f..24f,
            steps = 11,
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OptionLabel("icon size — ${iconSize}dp")
        Slider(
            value = iconSize.toFloat(),
            onValueChange = { iconSize = it.toInt() },
            valueRange = 20f..64f,
            steps = 10,
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OptionLabel("icon shape")
        Spacer(Modifier.height(4.dp))
        IconShapePicker(selected = iconShape, onSelect = { iconShape = it })

        Spacer(Modifier.height(12.dp))

        OptionLabel("rotation — ${rotation.toInt()}°")
        Slider(
            value = rotation,
            onValueChange = { rotation = it },
            valueRange = -360f..360f,
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            OptionLabel("show icon")
            Switch(
                checked = showIcon,
                onCheckedChange = { showIcon = it },
                colors = switchColors
            )
        }

        newAppsOption()
    }
}