package com.moneymate.app.data.remote

import com.moneymate.app.data.local.TokenManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    fun create(tokenManager: TokenManager): MoneyMateApiService {
        val dynamicHostInterceptor = Interceptor { chain ->
            var request = chain.request()
            val configuredBaseUrl = tokenManager.getServerUrlSync().toHttpUrlOrNull()
            if (configuredBaseUrl != null) {
                val newUrl = request.url.newBuilder()
                    .scheme(configuredBaseUrl.scheme)
                    .host(configuredBaseUrl.host)
                    .port(configuredBaseUrl.port)
                    .build()
                request = request.newBuilder().url(newUrl).build()
            }

            val token = tokenManager.getTokenSync()
            if (!token.isNullOrBlank()) {
                request = request.newBuilder()
                    .addHeader("Authorization", "Bearer $token")
                    .build()
            }
            chain.proceed(request)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(dynamicHostInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(TokenManager.DEFAULT_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MoneyMateApiService::class.java)
    }
}
