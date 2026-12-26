package com.example

import com.example.data.BookmarkEntity
import com.example.data.BookmarkHtmlSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarkHtmlSerializerTest {

  @Test
  fun exportAndParseRoundTripPreservesFoldersAndItems() {
    val input = listOf(
      BookmarkEntity(
        title = "MDN Web Docs",
        url = "https://developer.mozilla.org/es/",
        folder = "Desarrollo",
        createdAt = 1_700_000_000_000L,
      ),
      BookmarkEntity(
        title = "GitHub",
        url = "https://github.com",
        folder = "Desarrollo",
        createdAt = 1_700_000_100_000L,
      ),
      BookmarkEntity(
        title = "Wikipedia",
        url = "https://es.wikipedia.org",
        folder = "Referencia",
        createdAt = 1_700_000_200_000L,
      ),
    )

    val html = BookmarkHtmlSerializer.exportToHtml(input)
    assertTrue(html.contains("DexBrowser"))

    val parsed = BookmarkHtmlSerializer.parseFromHtml(html)
    assertEquals(3, parsed.size)
    assertEquals("MDN Web Docs", parsed[0].title)
    assertEquals("Desarrollo", parsed[0].folder)
    assertEquals("GitHub", parsed[1].title)
    assertEquals("Desarrollo", parsed[1].folder)
    assertEquals("Wikipedia", parsed[2].title)
    assertEquals("Referencia", parsed[2].folder)
  }

  @Test
  fun unescapeHtmlDoesNotDoubleUnescapeAmpEntities() {
    val html = """
      <!DOCTYPE NETSCAPE-Bookmark-file-1>
      <DL><p>
        <DT><H3>Pruebas &amp; Notas</H3>
        <DL><p>
          <DT><A HREF="https://example.com/?a=1&amp;b=2">Literal &amp;lt;tag&amp;gt;</A>
        </DL><p>
      </DL><p>
    """.trimIndent()

    val parsed = BookmarkHtmlSerializer.parseFromHtml(html)
    assertEquals(1, parsed.size)
    assertEquals("Pruebas & Notas", parsed[0].folder)
    assertEquals("https://example.com/?a=1&b=2", parsed[0].url)
    assertEquals("Literal &lt;tag&gt;", parsed[0].title)
  }
}
