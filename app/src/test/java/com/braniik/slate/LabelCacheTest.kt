package com.braniik.slate

import com.braniik.slate.data.CachedLabel
import com.braniik.slate.data.formatLabelCache
import com.braniik.slate.data.parseLabelCache
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LabelCacheTest {

    private val header = "en-US,cs-CZ\tsamsung/a55/14"

    private val labels = mapOf(
        "com.foo/.Main:0" to CachedLabel("/data/app/~~a/com.foo-b/base.apk", "Foo"),
        "cz.mapy/.Maps:0" to CachedLabel("/data/app/~~c/cz.mapy-d/base.apk", "Mapy.cz - offline mapy"),
        "com.foo/.Main:10" to CachedLabel("/data/app/~~a/com.foo-b/base.apk", "Foo")
    )

    @Test
    fun whatIsWrittenReadsBackTheSame() {
        assertEquals(labels, parseLabelCache(formatLabelCache(header, labels), header))
    }

    @Test
    fun anotherLanguageOrSystemDropsTheWholeFile() {
        val text = formatLabelCache(header, labels)
        assertTrue(parseLabelCache(text, "de-DE\tsamsung/a55/14").isEmpty())
        assertTrue(parseLabelCache(text, "en-US,cs-CZ\tsamsung/a55/15").isEmpty())
    }

    @Test
    fun noFileMeansNoLabels() {
        assertTrue(parseLabelCache("", header).isEmpty())
    }

    @Test
    fun aBrokenLineIsSkippedAndReported() {
        val skipped = mutableListOf<String>()
        val text = "$header\ncom.foo/.Main:0\t/data/app/foo/base.apk\tFoo\nhalf a line\n"
        val read = parseLabelCache(text, header) { skipped += it }
        assertEquals(mapOf("com.foo/.Main:0" to CachedLabel("/data/app/foo/base.apk", "Foo")), read)
        assertEquals(listOf("half a line"), skipped)
    }

    @Test
    fun aLabelWithATabOrLineBreakIsNotWritten() {
        val odd = labels +
            ("com.tab/.Main:0" to CachedLabel("/data/app/tab/base.apk", "Tab\tbed")) +
            ("com.line/.Main:0" to CachedLabel("/data/app/line/base.apk", "Two\nlines"))
        assertEquals(labels, parseLabelCache(formatLabelCache(header, odd), header))
    }
}