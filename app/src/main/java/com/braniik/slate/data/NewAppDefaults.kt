package com.braniik.slate.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun HomeScreenApp.withDefaults(defaults: HomeScreenApp?): HomeScreenApp =
    if (defaults == null) this
    else copy(
        iconSizeDp = defaults.iconSizeDp,
        showLabel = defaults.showLabel,
        listTextSizeSp = defaults.listTextSizeSp,
        listIconSizeDp = defaults.listIconSizeDp,
        iconShape = defaults.iconShape,
        rotationDeg = defaults.rotationDeg
    )

fun Context.newAppDefaultsFlow(): Flow<HomeScreenApp?> =
    dataStore.data.map { prefs ->
        (prefs[PreferenceKeys.NEW_APP_DEFAULTS] ?: "").toHomeScreenApps {
            Log.w("Slate", "Skipped unreadable new app defaults: $it")
        }.firstOrNull()
    }

suspend fun Context.saveNewAppDefaults(defaults: HomeScreenApp?) {
    dataStore.edit { prefs ->
        if (defaults == null) prefs.remove(PreferenceKeys.NEW_APP_DEFAULTS)
        else prefs[PreferenceKeys.NEW_APP_DEFAULTS] = listOf(defaults).toJsonString()
    }
}