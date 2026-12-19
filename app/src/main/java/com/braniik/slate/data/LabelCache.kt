package com.braniik.slate.data

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File

data class CachedLabel(val apkPath: String, val label: String)

internal fun parseLabelCache(
    text: String,
    header: String,
    onSkip: (String) -> Unit = {}
): Map<String, CachedLabel> {
    val lines = text.lines()
    if (lines.first() != header) return emptyMap()
    return lines.drop(1).filter { it.isNotEmpty() }.mapNotNull { line ->
        val fields = line.split('\t')
        if (fields.size != 3) {
            onSkip(line)
            return@mapNotNull null
        }
        fields[0] to CachedLabel(fields[1], fields[2])
    }.toMap()
}

internal fun formatLabelCache(header: String, labels: Map<String, CachedLabel>): String =
    buildString {
        appendLine(header)
        labels.forEach { (key, cached) ->
            val fields = listOf(key, cached.apkPath, cached.label)
            if (fields.none { field -> field.any { it == '\t' || it == '\n' || it == '\r' } }) {
                appendLine(fields.joinToString("\t"))
            }
        }
    }

fun Context.labelCacheHeader(): String =
    "${resources.configuration.locales.toLanguageTags()}\t${Build.FINGERPRINT}"

fun Context.readLabelCache(header: String): Map<String, CachedLabel> {
    val text = runCatching { labelCacheFile().readText() }.getOrDefault("")
    return parseLabelCache(text, header) { Log.w("Slate", "Skipped unreadable label cache line: $it") }
}

fun Context.writeLabelCache(header: String, labels: Map<String, CachedLabel>) {
    runCatching {
        val temp = File.createTempFile("labels", null, cacheDir)
        temp.writeText(formatLabelCache(header, labels))
        if (!temp.renameTo(labelCacheFile())) temp.delete()
    }.onFailure { Log.w("Slate", "Couldn't write the label cache", it) }
}

private fun Context.labelCacheFile() = File(cacheDir, "labels.txt")