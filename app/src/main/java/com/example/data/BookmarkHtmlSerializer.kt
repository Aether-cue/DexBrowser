package com.example.data

object BookmarkHtmlSerializer {

  fun exportToHtml(bookmarks: List<BookmarkEntity>): String {
    val grouped = bookmarks.groupBy { it.folder.ifBlank { "General" } }
    val sb = StringBuilder()
    sb.appendLine("<!DOCTYPE NETSCAPE-Bookmark-file-1>")
    sb.appendLine("<!-- This is an automatically generated file.")
    sb.appendLine("     It will be read and overwritten.")
    sb.appendLine("     DO NOT EDIT! -->")
    sb.appendLine("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">")
    sb.appendLine("<TITLE>Marcadores de DexBrowser</TITLE>")
    sb.appendLine("<H1>Marcadores de DexBrowser</H1>")
    sb.appendLine("<DL><p>")

    grouped.forEach { (folderName, items) ->
      sb.appendLine("    <DT><H3>${escapeHtml(folderName)}</H3>")
      sb.appendLine("    <DL><p>")
      items.forEach { bm ->
        val addDateSec = (bm.createdAt / 1000L).coerceAtLeast(0L)
        sb.appendLine(
          "        <DT><A HREF=\"${escapeHtml(bm.url)}\" ADD_DATE=\"$addDateSec\">${escapeHtml(bm.title)}</A>",
        )
      }
      sb.appendLine("    </DL><p>")
    }

    sb.appendLine("</DL><p>")
    return sb.toString()
  }

  fun parseFromHtml(html: String): List<BookmarkEntity> {
    if (html.isBlank()) return emptyList()
    val results = mutableListOf<BookmarkEntity>()
    val folderStack = ArrayDeque<String>()
    folderStack.addLast("Importados")

    val tokenRegex = Regex(
      pattern = """<(h3|a)\b([^>]*)>(.*?)</\1>|<(/?dl)\b[^>]*>""",
      options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )

    var pendingFolder: String? = null
    tokenRegex.findAll(html).forEach { match ->
      val tag = (match.groupValues[1].ifBlank { match.groupValues[4] }).lowercase()
      val attrs = match.groupValues[2]
      val inner = match.groupValues[3]

      when (tag) {
        "h3" -> {
          val cleaned = unescapeHtml(stripTags(inner)).trim()
          if (cleaned.isNotBlank()) {
            pendingFolder = cleaned
          }
        }
        "dl" -> {
          val folder = pendingFolder
          if (folder != null) {
            folderStack.addLast(folder)
            pendingFolder = null
          }
        }
        "/dl" -> {
          if (folderStack.size > 1) {
            folderStack.removeLast()
          }
          pendingFolder = null
        }
        "a" -> {
          val href = extractAttr(attrs, "href").trim()
          if (href.isNotBlank() && isSupportedBookmarkUrl(href)) {
            val title = unescapeHtml(stripTags(inner)).trim().ifBlank { href }
            val addDateSec = extractAttr(attrs, "add_date").toLongOrNull()
            val createdAt = if (addDateSec != null && addDateSec > 0L) {
              addDateSec * 1000L
            } else {
              System.currentTimeMillis()
            }
            val folder = pendingFolder ?: folderStack.lastOrNull() ?: "Importados"
            results.add(
              BookmarkEntity(
                title = title,
                url = href,
                folder = folder,
                createdAt = createdAt,
              ),
            )
          }
        }
      }
    }

    return results.distinctBy { it.url.trim().lowercase() }
  }

  private fun isSupportedBookmarkUrl(url: String): Boolean {
    val lower = url.lowercase()
    return lower.startsWith("https://") ||
      lower.startsWith("http://") ||
      lower.startsWith("koma://")
  }

  private fun extractAttr(attrs: String, name: String): String {
    val regex = Regex("""\b$name\s*=\s*("([^"]*)"|'([^']*)'|([^\s>]+))""", RegexOption.IGNORE_CASE)
    val m = regex.find(attrs) ?: return ""
    val raw = m.groupValues[2].ifEmpty { m.groupValues[3] }.ifEmpty { m.groupValues[4] }
    return unescapeHtml(raw)
  }

  private fun stripTags(input: String): String =
    input.replace(Regex("<[^>]+>"), "")

  private fun escapeHtml(text: String): String = buildString(text.length) {
    text.forEach { ch ->
      when (ch) {
        '&' -> append("&amp;")
        '<' -> append("&lt;")
        '>' -> append("&gt;")
        '"' -> append("&quot;")
        '\'' -> append("&#39;")
        else -> append(ch)
      }
    }
  }

  private fun unescapeHtml(text: String): String =
    text
      .replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&quot;", "\"")
      .replace("&#39;", "'")
      .replace("&apos;", "'")
      .replace("&amp;", "&")
}
