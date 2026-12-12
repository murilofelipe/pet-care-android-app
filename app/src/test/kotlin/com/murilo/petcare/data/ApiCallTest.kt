package com.murilo.petcare.data

import com.murilo.petcare.data.repository.apiCall
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ApiCallTest {

    private fun http(code: Int, body: String = "") =
        HttpException(Response.error<Unit>(code, body.toResponseBody("application/json".toMediaType())))

    @Test
    fun `403 usa a mensagem da operacao mesmo com mensagem do servidor`() = runTest {
        val r = apiCall(forbiddenMessage = "Só quem criou o registro pode alterá-lo") {
            throw http(403, """{"message":"Acesso negado"}""")
        }
        assertEquals("Só quem criou o registro pode alterá-lo", r.exceptionOrNull()?.message)
    }

    @Test
    fun `409 entrega a mensagem do servidor`() = runTest {
        val r = apiCall(forbiddenMessage = "x") {
            throw http(409, """{"message":"Registro ligado a uma administração de medicamento"}""")
        }
        assertEquals("Registro ligado a uma administração de medicamento", r.exceptionOrNull()?.message)
    }

    @Test
    fun `403 sem mensagem da operacao mantem o padrao`() = runTest {
        val r = apiCall { throw http(403) }
        assertEquals("Você não tem permissão para esta ação", r.exceptionOrNull()?.message)
    }
}
