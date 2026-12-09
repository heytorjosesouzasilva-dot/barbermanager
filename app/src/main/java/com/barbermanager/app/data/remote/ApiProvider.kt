package com.barbermanager.app.data.remote

import android.content.Context
import android.content.SharedPreferences
import com.barbermanager.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cria o cliente Retrofit e guarda a URL da API em SharedPreferences
 * (persistência local de configuração: sobrevive ao fechar o app).
 */
object ApiProvider {
    private const val PREFS = "barbermanager_prefs"
    private const val KEY_URL = "api_base_url"

    private lateinit var prefs: SharedPreferences
    @Volatile private var cached: ApiService? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    val service: ApiService
        get() = cached ?: synchronized(this) {
            cached ?: build(baseUrl()).also { cached = it }
        }

    fun baseUrl(): String = prefs.getString(KEY_URL, null) ?: BuildConfig.API_BASE_URL

    /** Salva a nova URL e recria o cliente HTTP. Lança IllegalArgumentException se for inválida. */
    fun setBaseUrl(url: String) {
        val normalizada = normalize(url)
        val novo = build(normalizada) // valida a URL antes de salvar
        prefs.edit().putString(KEY_URL, normalizada).apply()
        cached = novo
    }

    fun normalize(url: String): String {
        var u = url.trim()
        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "http://$u"
        if (!u.endsWith("/")) u += "/"
        return u
    }

    private fun build(baseUrl: String): ApiService {
        val log = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(log)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
