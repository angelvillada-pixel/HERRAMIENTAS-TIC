package com.example.myapplication.data.remote

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object FullAudioStreamResolver {

    private const val TAG = "FullAudioResolver"
    private val gson = Gson()

    // OkHttpClient con User-Agent de navegador móvil para evitar bloqueos HTTP 403
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                .header("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    // Instancias de Invidious API
    private val invidiousInstances = listOf(
        "https://inv.tux.pizza",
        "https://invidious.nerdvpn.de",
        "https://vid.puffyan.us",
        "https://invidious.drgns.space",
        "https://invidious.fdn.fr"
    )

    // Instancias de Piped API
    private val pipedInstances = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.mha.fi",
        "https://api.piped.video",
        "https://pipedapi.adminforge.de"
    )

    // DTOs Invidious
    data class InvidiousSearchItem(
        @SerializedName("videoId") val videoId: String? = null
    )

    data class InvidiousFormat(
        @SerializedName("url") val url: String? = null,
        @SerializedName("mimeType") val mimeType: String? = null,
        @SerializedName("bitrate") val bitrate: Long? = null
    )

    data class InvidiousVideoResponse(
        @SerializedName("adaptiveFormats") val adaptiveFormats: List<InvidiousFormat>? = null
    )

    // DTOs Piped
    data class PipedSearchItem(
        @SerializedName("url") val url: String? = null
    )

    data class PipedSearchResponse(
        @SerializedName("items") val items: List<PipedSearchItem>? = null
    )

    data class AudioStreamInfo(
        @SerializedName("url") val url: String? = null,
        @SerializedName("mimeType") val mimeType: String? = null,
        @SerializedName("bitrate") val bitrate: Long? = null
    )

    data class PipedStreamsResponse(
        @SerializedName("audioStreams") val audioStreams: List<AudioStreamInfo>? = null
    )

    /**
     * Resuelve la URL de transmisión de audio completo en segundo plano.
     */
    suspend fun resolveFullAudioUrl(trackTitle: String, artistName: String): String? {
        return withContext(Dispatchers.IO) {
            val query = "$trackTitle $artistName audio"
            val encodedQuery = URLEncoder.encode(query, "UTF-8")

            // 1. Probar Invidious API (Altamente confiable)
            for (baseUrl in invidiousInstances) {
                try {
                    val searchUrl = "$baseUrl/api/v1/search?q=$encodedQuery&type=video"
                    val searchRequest = Request.Builder().url(searchUrl).build()
                    val searchResponse = client.newCall(searchRequest).execute()

                    if (searchResponse.isSuccessful) {
                        val body = searchResponse.body?.string() ?: continue
                        val searchItems = gson.fromJson(body, Array<InvidiousSearchItem>::class.java)
                        val videoId = searchItems.firstOrNull()?.videoId ?: continue

                        val videoUrl = "$baseUrl/api/v1/videos/$videoId"
                        val videoRequest = Request.Builder().url(videoUrl).build()
                        val videoResponse = client.newCall(videoRequest).execute()

                        if (videoResponse.isSuccessful) {
                            val videoBody = videoResponse.body?.string() ?: continue
                            val videoData = gson.fromJson(videoBody, InvidiousVideoResponse::class.java)
                            val bestAudio = videoData.adaptiveFormats
                                ?.filter { it.mimeType?.contains("audio", ignoreCase = true) == true }
                                ?.maxByOrNull { it.bitrate ?: 0L }

                            if (bestAudio?.url != null) {
                                Log.d(TAG, "Éxito Invidious: ${bestAudio.url}")
                                return@withContext bestAudio.url
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Error Invidious $baseUrl: ${e.localizedMessage}")
                    continue
                }
            }

            // 2. Probar Piped API (Respaldo secundario)
            for (baseUrl in pipedInstances) {
                try {
                    val searchUrl = "$baseUrl/search?q=$encodedQuery&filter=music_songs"
                    val searchRequest = Request.Builder().url(searchUrl).build()
                    val searchResponse = client.newCall(searchRequest).execute()

                    if (searchResponse.isSuccessful) {
                        val body = searchResponse.body?.string() ?: continue
                        val searchData = gson.fromJson(body, PipedSearchResponse::class.java)
                        val videoPath = searchData.items?.firstOrNull()?.url ?: continue
                        val videoId = videoPath.removePrefix("/watch?v=")

                        val streamsUrl = "$baseUrl/streams/$videoId"
                        val streamsRequest = Request.Builder().url(streamsUrl).build()
                        val streamsResponse = client.newCall(streamsRequest).execute()

                        if (streamsResponse.isSuccessful) {
                            val streamBody = streamsResponse.body?.string() ?: continue
                            val streamData = gson.fromJson(streamBody, PipedStreamsResponse::class.java)
                            val bestAudio = streamData.audioStreams?.maxByOrNull { it.bitrate ?: 0L }
                            if (!bestAudio?.url.isNullOrEmpty()) {
                                Log.d(TAG, "Éxito Piped: ${bestAudio!!.url}")
                                return@withContext bestAudio.url
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Error Piped $baseUrl: ${e.localizedMessage}")
                    continue
                }
            }

            Log.e(TAG, "No se pudo obtener el audio completo, se usará el preview de Deezer (30s).")
            null
        }
    }
}
