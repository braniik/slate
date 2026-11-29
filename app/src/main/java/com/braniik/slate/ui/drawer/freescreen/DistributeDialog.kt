package com.braniik.slate.ui.drawer.freescreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.braniik.slate.data.HomeScreenApp
import com.braniik.slate.ui.drawer.common.EditDialogShell
import com.braniik.slate.ui.drawer.common.IconShapePicker
import com.braniik.slate.ui.drawer.common.OptionLabel
import com.braniik.slate.ui.drawer.freescreen.Axis
import com.braniik.slate.ui.theme.SlateBackground
import com.braniik.slate.ui.theme.SlateOnBackground
import com.braniik.slate.ui.theme.SlateSubtle

private val radioButtonColors
    @Composable get() = RadioButtonDefaults.colors(
        selectedColor = SlateOnBackground,
        unselectedColor = SlateSubtle
    )

@Composable
fun DistributeDialog(
    title: String,
    onDismiss: () -> Unit,
    onApply: (distributionAxis: Axis) -> Unit
) {
    var distribution by remember { mutableStateOf("none") }

    EditDialogShell(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            if ("horizontally" == distribution)
                onApply(Axis.X)
            else if ("vertically" == distribution)
                onApply(Axis.Y)
            else
                // "none", equivalent of
                onDismiss()
        }
    ) {
        OptionLabel("distribute")
        val distributeOptions = listOf("horizontally", "vertically", "none")

        Column(Modifier.selectableGroup()) {
            distributeOptions.forEach { label ->
                val isSelected = (label == distribution)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .selectable(
                            selected = isSelected,
                            onClick = {
                                distribution = label
                            },
                            role = Role.RadioButton
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = null, // Row handles the click
                        colors = radioButtonColors
                    )
                    Text(
                        text = label,
                        color = if (isSelected) SlateOnBackground else SlateSubtle,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }
            }
        }
    }
}