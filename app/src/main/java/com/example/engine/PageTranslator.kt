package com.example.engine

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object PageTranslator {

  private const val MAX_BATCH_CHARS = 2200
  private const val SEP_PREFIX = "[[KOMA_"
  private const val SEP_SUFFIX = "]]"

  suspend fun translateSegments(
    segments: List<Pair<String, String>>,
    targetLang: String,
  ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
    runCatching {
      if (segments.isEmpty()) return@runCatching emptyMap()
      val cleanLang = targetLang.trim().ifBlank { "es" }
      val translatedMap = linkedMapOf<String, String>()

      var idx = 0
      while (idx < segments.size) {
        val batch = mutableListOf<Pair<String, String>>()
        var charCount = 0
        while (idx < segments.size) {
          val item = segments[idx]
          val approx = item.second.length + 18
          if (batch.isNotEmpty() && charCount + approx > MAX_BATCH_CHARS) break
          batch.add(item)
          charCount += approx
          idx++
          if (batch.size >= 24) break
        }

        val payloadText = buildString {
          batch.forEachIndexed { bIdx, pair ->
            if (bIdx > 0) append("\n")
            append("${SEP_PREFIX}${bIdx}${SEP_SUFFIX} ${pair.second}")
          }
        }

        val translatedPayload = fetchGoogleTranslate(payloadText, cleanLang)
        val parsed = parseBatchResponse(translatedPayload, batch)
        translatedMap.putAll(parsed)
      }
      translatedMap
    }
  }

  private fun parseBatchResponse(
    translated: String,
    batch: List<Pair<String, String>>,
  ): Map<String, String> {
    val result = linkedMapOf<String, String>()
    if (batch.size == 1) {
      val cleaned = translated
        .replace(Regex("""\[\[\s*KOMA_0\s*\]\]"""), "")
        .trim()
      if (cleaned.isNotBlank()) {
        result[batch[0].first] = cleaned
      }
      return result
    }

    val markerRegex = Regex("""\[\[\s*KOMA_(\d+)\s*\]\]\s*""")
    val matches = markerRegex.findAll(translated).toList()
    if (matches.isEmpty()) {
      // Fallback: line-by-line matching if markers were stripped
      val lines = translated.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
      batch.forEachIndexed { i, pair ->
        if (i < lines.size) {
          result[pair.first] = lines[i]
        }
      }
      return result
    }

    for (mIdx in matches.indices) {
      val match = matches[mIdx]
      val batchIdx = match.groupValues[1].toIntOrNull() ?: continue
      if (batchIdx !in batch.indices) continue
      val start = match.range.last + 1
      val end = if (mIdx + 1 < matches.size) matches[mIdx + 1].range.first else translated.length
      if (start <= end && end <= translated.length) {
        val text = translated.substring(start, end).trim()
        if (text.isNotBlank()) {
          result[batch[batchIdx].first] = text
        }
      }
    }
    return result
  }

  private fun fetchGoogleTranslate(text: String, targetLang: String): String {
    val encodedQuery = URLEncoder.encode(text, "UTF-8")
    val endpoint =
      "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encodedQuery"
    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"
      connectTimeout = 15_000
      readTimeout = 20_000
      setRequestProperty("User-Agent", "Mozilla/5.0 (Android 14; Mobile) Koma/1.0")
    }
    return try {
      val code = conn.responseCode
      if (code !in 200..299) error("HTTP $code")
      val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      val root = JSONArray(raw)
      val sentences = root.optJSONArray(0) ?: error("Respuesta inesperada del traductor")
      buildString {
        for (i in 0 until sentences.length()) {
          val piece = sentences.optJSONArray(i)?.optString(0).orEmpty()
          append(piece)
        }
      }
    } finally {
      conn.disconnect()
    }
  }
}
