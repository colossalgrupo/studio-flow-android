package com.colossalgrupo.studioflow.pro.data.remote

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

private val errorJson = Json { ignoreUnknownKeys = true }

/** Erro respondido pelo servidor, com o status HTTP. */
class ApiException(val status: Int, message: String) : Exception(message)

/** Executa uma chamada e troca qualquer falha por uma mensagem que pode ir para a tela. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val error = e.response()?.errorBody()?.string()
            ?.let { runCatching { errorJson.decodeFromString<ErrorDto>(it) }.getOrNull() }
        val message = error?.fieldErrors?.values?.firstOrNull() ?: error?.message ?: "Algo deu errado. Tente novamente."
        Result.failure(ApiException(e.code(), message))
    } catch (e: IOException) {
        Result.failure(Exception("Não foi possível conectar. Verifique sua internet e tente novamente."))
    } catch (e: Exception) {
        Result.failure(Exception("Algo deu errado. Tente novamente."))
    }
