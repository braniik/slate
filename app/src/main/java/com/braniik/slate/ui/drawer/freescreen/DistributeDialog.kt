package com.braniik.slate.ui.drawer.freescreen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braniik.slate.ui.drawer.common.EditDialogShell
import com.braniik.slate.ui.drawer.common.OptionLabel
import com.braniik.slate.ui.theme.SlateOnBackground
import com.braniik.slate.ui.theme.SlateSubtle

private val segmentedButtonColors
    @Composable get() = SegmentedButtonDefaults.colors(
        activeContainerColor = SlateSubtle.copy(alpha = 0.25f),
        activeContentColor = SlateOnBackground,
        inactiveContainerColor = Color.Transparent,
        inactiveContentColor = SlateSubtle,
        activeBorderColor = SlateSubtle,
        inactiveBorderColor = SlateSubtle
    )

private data class DistributionOption(
    val axis: Axis,
    val label: String
)

@Composable
fun DistributeDialog(
    title: String,
    onDismiss: () -> Unit,
    onApply: (distributionAxis: Axis) -> Unit
) {
    val options = remember {
        listOf(
            DistributionOption(
                Axis.X,
                "horizontally"
            ),
            DistributionOption(
                Axis.Y,
                "vertically"
            )
        )
    }
    var selectedAxis by remember { mutableStateOf(Axis.X) }

    EditDialogShell(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            onApply(selectedAxis)
        }
    ) {
        OptionLabel("distribute centers")
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = selectedAxis == option.axis

                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    ),
                    onClick = { selectedAxis = option.axis },
                    selected = isSelected,
                    colors = segmentedButtonColors,
                    label = {
                        Text(
                            text = option.label,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }
    }
}