package com.murilo.petcare.data

import com.murilo.petcare.data.auth.AuthInterceptor
import com.murilo.petcare.data.auth.SessionEvents
import com.murilo.petcare.data.auth.TokenStore
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthInterceptorTest {
    private val server = MockWebServer()
    private val tokenStore = mockk<TokenStore>()
    private val events = SessionEvents()
    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenStore, events))
        .build()

    @After fun tearDown() = server.shutdown()

    private fun call(path: String) =
        client.newCall(Request.Builder().url(server.url(path)).build()).execute().close()

    @Test
    fun `401 com token anexa o header e avisa expiracao`() = runTest(UnconfinedTestDispatcher()) {
        var expired = 0
        backgroundScope.launch { events.expired.collect { expired++ } }
        every { tokenStore.currentToken() } returns "abc"
        server.enqueue(MockResponse().setResponseCode(401))

        call("/api/v1/pets")

        assertEquals("Bearer abc", server.takeRequest().getHeader("Authorization"))
        assertEquals(1, expired)
    }

    @Test
    fun `401 no login nao e sessao expirada`() = runTest(UnconfinedTestDispatcher()) {
        var expired = 0
        backgroundScope.launch { events.expired.collect { expired++ } }
        every { tokenStore.currentToken() } returns null
        server.enqueue(MockResponse().setResponseCode(401))

        call("/api/v1/auth/login")

        assertEquals(0, expired)
    }

    @Test
    fun `200 nao dispara expiracao`() = runTest(UnconfinedTestDispatcher()) {
        var expired = 0
        backgroundScope.launch { events.expired.collect { expired++ } }
        every { tokenStore.currentToken() } returns "abc"
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))

        call("/api/v1/pets")

        assertEquals(0, expired)
    }
}
