package com.colossalgrupo.studioflow.data.remote

import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CepApiTest {

    private fun api(answer: () -> CepDto) = object : CepApi {
        var asked: String? = null
        override suspend fun find(digits: String): CepDto {
            asked = digits
            return answer()
        }
    }

    @Test
    fun `finds the address of a typed CEP`() = runBlocking {
        val api = api { CepDto("Avenida Sete de Setembro", "Barra", "Salvador", "BA") }
        assertEquals("Avenida Sete de Setembro, Barra, Salvador - BA", api.address(" 40140-110 ")?.line)
        assertEquals("40140110", api.asked)
    }

    @Test
    fun `leaves out what a city wide CEP does not have`() = runBlocking {
        val address = api { CepDto(localidade = "Barreiras", uf = "BA") }.address("47800000")
        assertEquals("Barreiras - BA", address?.line)
        assertEquals("Barreiras", address?.area)
    }

    @Test
    fun `does not ask for text that is not a CEP`() = runBlocking {
        val api = api { CepDto() }
        assertNull(api.address("Pinheiros, São Paulo"))
        assertNull(api.asked)
    }

    @Test
    fun `returns nothing for an unknown CEP or a failure`() = runBlocking {
        assertNull(api { CepDto() }.address("00000000"))
        assertNull(api { throw IOException() }.address("40140110"))
    }
}
