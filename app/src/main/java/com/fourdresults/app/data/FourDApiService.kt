package com.fourdresults.app.data

import com.fourdresults.app.model.FourDApiResponse
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface FourDApiService {
    @GET("4d/latest.json")
    suspend fun getLatestResults(): FourDApiResponse
}

object NetworkModule {
    /**
     * TODO: Replace with your live JSON API base URL before publishing.
     * Expected JSON shape:
     * {
     *   "draws": [
     *     {
     *       "operator": "magnum",
     *       "draw_no": "012/26",
     *       "draw_date": "2026-12-16",
     *       "first": "4829",
     *       "second": "1053",
     *       "third": "7741",
     *       "special": ["2310", ...],
     *       "consolation": ["0842", ...]
     *     }
     *   ]
     * }
     */
    const val BASE_URL = "https://your-api-domain.example.com/"

    fun isConfigured(): Boolean = !BASE_URL.contains("example.com")

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val apiService: FourDApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FourDApiService::class.java)
    }
}
