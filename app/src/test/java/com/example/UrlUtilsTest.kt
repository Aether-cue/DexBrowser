package com.example

import com.example.engine.UrlUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class UrlUtilsTest {

  private val searchTemplate = "https://duckduckgo.com/?q=%s"

  @Test
  fun numericDomainPrefixStaysHttps() {
    assertEquals("https://10.ejemplo.com", UrlUtils.resolveInput("10.ejemplo.com", searchTemplate))
    assertEquals("https://127.miweb.org/ruta", UrlUtils.resolveInput("127.miweb.org/ruta", searchTemplate))
  }

  @Test
  fun localhostAndPrivateIpv4UseHttp() {
    assertEquals("http://localhost:3000", UrlUtils.resolveInput("localhost:3000", searchTemplate))
    assertEquals("http://10.0.0.1:8080", UrlUtils.resolveInput("10.0.0.1:8080", searchTemplate))
    assertEquals("http://127.0.0.1/panel", UrlUtils.resolveInput("127.0.0.1/panel", searchTemplate))
    assertEquals("http://192.168.1.10", UrlUtils.resolveInput("192.168.1.10", searchTemplate))
  }

  @Test
  fun plainSearchQueryUsesSearchTemplate() {
    assertEquals(
      "https://duckduckgo.com/?q=hola+mundo",
      UrlUtils.resolveInput("hola mundo", searchTemplate),
    )
  }
}
