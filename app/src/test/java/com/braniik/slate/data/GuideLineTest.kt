package com.braniik.slate.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.util.UUID

class GuideLineTest {
    @Test
    fun toJson_single() {
        val actual = GuideLine(
            id = "guide-1",
            orientation = GuideOrientation.HORIZONTAL,
            positionDp = 123f
        ).toJson()

        assertEquals("guide-1", actual.getString("id"))
        assertEquals("HORIZONTAL", actual.getString("orientation"))
        assertEquals(123.0, actual.getDouble("positionDp"), 0.0001)
    }

    @Test
    fun toJson_autoId() {
        val actual = GuideLine(
            orientation = GuideOrientation.VERTICAL,
            positionDp = 456.789f
        ).toJson()

        assertNotNull(UUID.fromString(actual.getString("id")))
        assertEquals("VERTICAL", actual.getString("orientation"))
        assertEquals(456.789, actual.getDouble("positionDp"), 0.0001)
    }

    @Test
    fun toGuideJsonString_toJson_list() {
        val guides = listOf(
            GuideLine(id = "test-1", orientation = GuideOrientation.HORIZONTAL, positionDp = 1234f),
            GuideLine(id = "test-2", orientation = GuideOrientation.VERTICAL, positionDp = 5.67f)
        )
        val actual = guides.toGuideJsonString()
        val actualAsArray = JSONArray(actual)

        assertEquals(2, actualAsArray.length())

        val actualFirst = actualAsArray.getJSONObject(0)
        assertEquals("test-1", actualFirst.getString("id"))
        assertEquals("HORIZONTAL", actualFirst.getString("orientation"))
        assertEquals(1234.0, actualFirst.getDouble("positionDp"), 0.0001)

        val actualSecond = actualAsArray.getJSONObject(1)
        assertEquals("test-2", actualSecond.getString("id"))
        assertEquals("VERTICAL", actualSecond.getString("orientation"))
        assertEquals(5.67, actualSecond.getDouble("positionDp"), 0.0001)
    }

    @Test
    fun toGuideLine_single() {
        val actual = JSONObject("""
            {
                "id": "new-line",
                "orientation": "HORIZONTAL",
                "positionDp": 987.6543
            }
        """).toGuideLine()

        assertEquals("new-line", actual.id)
        assertEquals(GuideOrientation.HORIZONTAL, actual.orientation)
        assertEquals(987.6543f, actual.positionDp)
    }

    @Test
    fun toGuideLines_toGuideLine_list() {
        val input = """
            [
                {"id":"new1","orientation":"VERTICAL","positionDp":999.0},
                {"id":"new3","orientation":"VERTICAL","positionDp":111.222}
            ]
        """.trimIndent()
        val actual = input.toGuideLines()

        assertEquals(2, actual.size)

        assertEquals("new1", actual[0].id)
        assertEquals(GuideOrientation.VERTICAL, actual[0].orientation)
        assertEquals(999f, actual[0].positionDp)

        assertEquals("new3", actual[1].id)
        assertEquals(GuideOrientation.VERTICAL, actual[1].orientation)
        assertEquals(111.222f, actual[1].positionDp)
    }

    @Test
    fun toGuideLines_blank() {
        assertEquals(emptyList<GuideLine>(), "".toGuideLines())
        assertEquals(emptyList<GuideLine>(), "   \n\t  ".toGuideLines())
    }

    @Test
    fun toGuideLines_malformed() {
        assertEquals(emptyList<GuideLine>(), "{not valid json".toGuideLines())
        assertEquals(emptyList<GuideLine>(), """{"id":"only-an-object"}""".toGuideLines())
    }

    @Test
    fun toGuideLines_partialCorruption() {
        val mixed = """
            [
              {"id":"ok","orientation":"HORIZONTAL","positionDp":10.0},
              {"id":"bad","orientation":"DIAGONAL","positionDp":20.0}
            ]
        """.trimIndent()

        assertEquals(emptyList<GuideLine>(), mixed.toGuideLines())
    }

    @Test
    fun jsonRoundTrip_single() {
        val original = GuideLine(
            id = "guide-2",
            orientation = GuideOrientation.VERTICAL,
            positionDp = 42.25f
        )

        assertEquals(original, original.toJson().toGuideLine())
    }

    @Test
    fun jsonRoundTrip_list() {
        val guides = listOf(
            GuideLine(id = "a", orientation = GuideOrientation.HORIZONTAL, positionDp = 10f),
            GuideLine(id = "b", orientation = GuideOrientation.VERTICAL, positionDp = 250.75f)
        )

        val restored = guides.toGuideJsonString().toGuideLines()

        assertEquals(guides, restored)
    }

    @Test
    fun jsonRoundTrip_emptyList() {
        assertEquals(emptyList<GuideLine>(), emptyList<GuideLine>().toGuideJsonString().toGuideLines())
    }
}