package com.braniik.slate.ui.drawer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braniik.slate.ui.drawer.common.AppRow
import com.braniik.slate.ui.drawer.common.SearchField
import com.braniik.slate.ui.drawer.common.SheetCard
import com.braniik.slate.ui.drawer.common.SheetHeader
import com.braniik.slate.ui.theme.SlateSubtle

@Composable
internal fun AddAppsOverlay(
    apps: List<AppInfo>,
    toolbarPosition: String,
    onAdd: (AppInfo) -> Unit,
    onAppInfo: (AppInfo) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val visible = apps.matching(query)

    SheetCard(toolbarPosition) {
        Column(modifier = Modifier.fillMaxSize()) {
            SheetHeader("add apps", onClose)

            if (apps.isNotEmpty()) {
                SearchField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            if (visible.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (apps.isEmpty()) "all apps added" else "nothing matches",
                        fontSize = 14.sp,
                        color = SlateSubtle
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visible, key = { it.key }) { app ->
                        AppRow(app, onAppInfo = { onAppInfo(app) }) { onAdd(app) }
                    }
                }
            }
        }
    }
}