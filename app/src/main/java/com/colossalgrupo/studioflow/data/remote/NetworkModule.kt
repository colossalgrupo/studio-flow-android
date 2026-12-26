package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val TIMEOUT_SECONDS = 15L

    private val json = Json { ignoreUnknownKeys = true }

    fun clientBuilder(): OkHttpClient.Builder =
        OkHttpClient.Builder()
            .apply {
                if (BuildConfig.DEBUG) {
                    // Sem corpo nem cabeçalhos: eles levam senhas, códigos e tokens.
                    addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
                }
            }
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)

    fun retrofit(client: OkHttpClient, baseUrl: String = BuildConfig.API_BASE_URL): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
