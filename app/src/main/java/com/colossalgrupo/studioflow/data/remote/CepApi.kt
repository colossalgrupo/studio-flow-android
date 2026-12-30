package com.colossalgrupo.studioflow.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path

/** ViaCEP: base gratuita de CEPs (a API oficial dos Correios exige contrato). */
interface CepApi {
    @GET("ws/{cep}/json/")
    suspend fun find(@Path("cep") digits: String): CepDto
}

/** Para um CEP que não existe a ViaCEP responde só {"erro": "true"}, e tudo aqui fica vazio. */
@Serializable
data class CepDto(
    val logradouro: String = "",
    val bairro: String = "",
    val localidade: String = "",
    val uf: String = ""
) {
    /** "Rua, Bairro, Cidade - UF", sem o que a base não tiver. */
    val line: String
        get() = listOf(logradouro, bairro, "$localidade - $uf").filter { it.isNotBlank() }.joinToString(", ")

    /** "Bairro, Cidade", para mostrar como local escolhido. */
    val area: String
        get() = listOf(bairro, localidade).filter { it.isNotBlank() }.joinToString(", ")
}

private val CEP = Regex("""\d{5}-?\d{3}""")

/** Nulo se o texto não for um CEP, se ele não existir ou se a consulta falhar. */
suspend fun CepApi.address(text: String): CepDto? {
    val cep = text.trim()
    if (!CEP.matches(cep)) return null
    return apiCall { find(cep.filter(Char::isDigit)) }.getOrNull()?.takeIf { it.localidade.isNotBlank() }
}
