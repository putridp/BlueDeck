package com.bluedeck.data.api

import okhttp3.Cookie
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.*
import org.junit.Test

class CookieJarTest {
    @Test fun securePathScopedCookieStaysOnItsOriginAndPath() {
        val jar = inMemoryCookieJar()
        val origin = "https://example.com/auth/login".toHttpUrl()
        val cookie = Cookie.Builder().name("session").value("synthetic-test-value")
            .hostOnlyDomain("example.com").path("/auth").secure().build()
        jar.saveFromResponse(origin, listOf(cookie))
        assertEquals(listOf(cookie), jar.loadForRequest("https://example.com/auth/token".toHttpUrl()))
        assertTrue(jar.loadForRequest("https://example.com/other".toHttpUrl()).isEmpty())
        assertTrue(jar.loadForRequest("http://example.com/auth/token".toHttpUrl()).isEmpty())
        assertTrue(jar.loadForRequest("https://other.example.com/auth/token".toHttpUrl()).isEmpty())
    }

    @Test fun expiredCookieIsNotReturned() {
        val jar = inMemoryCookieJar()
        val origin = "https://example.com/".toHttpUrl()
        jar.saveFromResponse(origin, listOf(Cookie.Builder().name("session").value("expired")
            .hostOnlyDomain("example.com").expiresAt(1).build()))
        assertTrue(jar.loadForRequest(origin).isEmpty())
    }
}
