package com.murilo.petcare

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.murilo.petcare.data.auth.AuthInterceptor
import com.murilo.petcare.data.auth.SessionEvents
import com.murilo.petcare.data.auth.TokenStore
import com.murilo.petcare.data.local.PetCareDatabase
import com.murilo.petcare.data.remote.PetCareApi
import com.murilo.petcare.data.repository.AuthRepository
import com.murilo.petcare.data.repository.PetRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Fluxo mínimo: login (token salvo) -> lista de pets vinda da API e gravada no Room. */
@RunWith(AndroidJUnit4::class)
class LoginToPetListTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val server = MockWebServer()
    private lateinit var db: PetCareDatabase
    private lateinit var tokenStore: TokenStore
    private lateinit var auth: AuthRepository
    private lateinit var pets: PetRepository

    @Before
    fun setUp() {
        server.start()
        db = Room.inMemoryDatabaseBuilder(context, PetCareDatabase::class.java).build()
        tokenStore = TokenStore(context)
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore, SessionEvents()))
            .build()
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(PetCareApi::class.java)
        auth = AuthRepository(api, tokenStore, db)
        pets = PetRepository(api, db.petDao(), db.healthRecordDao())
        runBlocking { tokenStore.clear() }
    }

    @After
    fun tearDown() {
        runBlocking { tokenStore.clear() }
        db.close()
        server.shutdown()
    }

    @Test
    fun loginThenListPets() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """{"token":"jwt-1","type":"Bearer","user":{"id":"u1","fullName":"Ana","email":"a@b.com","role":"USER"}}""",
            ),
        )
        server.enqueue(MockResponse().setBody("""[{"id":"p1","name":"Rex","species":"DOG"}]"""))

        assertTrue(auth.login("a@b.com", "senha").isSuccess)
        assertTrue(pets.refreshMyPets().isSuccess)

        val login = server.takeRequest()
        assertEquals("/api/v1/auth/login", login.path)
        val list = server.takeRequest()
        assertEquals("/api/v1/pets", list.path)
        assertEquals("Bearer jwt-1", list.getHeader("Authorization"))
        assertEquals(listOf("Rex"), pets.myPets.first().map { it.name })
    }
}
