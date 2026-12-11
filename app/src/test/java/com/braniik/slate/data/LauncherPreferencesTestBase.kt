package com.braniik.slate.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito
import org.mockito.Mockito.mock
import java.util.UUID

abstract class LauncherPreferencesTestBase {
    @get:Rule
    val tmp = TemporaryFolder()

    protected fun runWithDataStore(
        block: suspend TestScope.(context: Context, store: DataStore<Preferences>) -> Unit
    ) = runTest {
        val store = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tmp.newFile("${UUID.randomUUID()}.preferences_pb") }
        )
        val context = mock(Context::class.java)

        Mockito.mockStatic(prefsFacade, Mockito.CALLS_REAL_METHODS).use { staticPrefs ->
            staticPrefs.`when`<Any> { context.dataStore }.thenReturn(store)
            block(context, store)
        }
    }

    private companion object {
        val prefsFacade: Class<*> =
            Class.forName("com.braniik.slate.data.LauncherPreferencesKt")
    }
}