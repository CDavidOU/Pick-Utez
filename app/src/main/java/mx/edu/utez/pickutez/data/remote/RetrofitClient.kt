package mx.edu.utez.pickutez.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    const val BASE_URL = "https://ge5d0b1662e53bc-o7hzebxy99yv5hrm.adb.us-phoenix-1.oraclecloudapps.com/ords/pick/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    fun getImageUrl(imageFilename: String?): String? {
        val raw = imageFilename?.takeIf { it.isNotBlank() } ?: return null
        return when {
            raw.startsWith("http") || raw.startsWith("data:image") -> raw
            raw.length > 60 -> "data:image/jpeg;base64,$raw"
            else -> "${BASE_URL}uploads/$raw"
        }
    }
}