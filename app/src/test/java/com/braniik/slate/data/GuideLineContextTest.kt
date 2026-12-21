package com.braniik.slate.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic

class GuideLineContextMockitoTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun saveAndReadGuideLines() = runTest {
        val store = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tmp.newFile("test.preferences_pb") }
        )
        val context = mock(Context::class.java)
        val guides = listOf(
            GuideLine(id = "a", orientation = GuideOrientation.HORIZONTAL, positionDp = 10f),
            GuideLine(id = "b", orientation = GuideOrientation.VERTICAL, positionDp = 250.75f)
        )
        val prefsFacade = Class.forName("com.braniik.slate.data.LauncherPreferencesKt")

        mockStatic(prefsFacade).use { staticPrefs ->
            staticPrefs.`when`<Any> { context.dataStore }.thenReturn(store)

            assertEquals(emptyList<GuideLine>(), context.guideLinesFlow().first())

            context.saveGuideLines(guides)

            assertEquals(guides, context.guideLinesFlow().first())
        }
    }
}