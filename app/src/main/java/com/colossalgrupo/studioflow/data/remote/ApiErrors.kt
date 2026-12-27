package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.remote.dto.ErrorResponseDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

private val errorJson = Json { ignoreUnknownKeys = true }

/** Executa uma chamada e troca qualquer falha por uma mensagem que pode ir para a tela. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val error = e.response()?.errorBody()?.string()
            ?.let { runCatching { errorJson.decodeFromString<ErrorResponseDto>(it) }.getOrNull() }
        Result.failure(Exception(error?.fieldErrors?.values?.firstOrNull() ?: error?.message ?: "Algo deu errado. Tente novamente."))
    } catch (e: IOException) {
        Result.failure(Exception("Não foi possível conectar. Verifique sua internet e tente novamente."))
    } catch (e: Exception) {
        Result.failure(Exception("Algo deu errado. Tente novamente."))
    }
