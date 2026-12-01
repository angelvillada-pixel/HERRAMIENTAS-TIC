package com.example.myapplication.data.remote

import com.example.myapplication.data.model.Album
import com.example.myapplication.data.model.Artist
import com.example.myapplication.data.model.DeezerChartResponse
import com.example.myapplication.data.model.DeezerSearchResponse
import com.example.myapplication.data.model.GenreListResponse
import com.example.myapplication.data.model.Track
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DeezerApiService {

    // Endpoint Vista 1: Búsqueda de canciones/artistas/álbumes
    // GET https://api.deezer.com/search?q={query}
    @GET("search")
    suspend fun searchTracks(
        @Query("q") query: String
    ): Response<DeezerSearchResponse>

    // Endpoint Vista 1: Chart / Tendencias principales
    // GET https://api.deezer.com/chart
    @GET("chart")
    suspend fun getChart(): Response<DeezerChartResponse>

    // Endpoint Vista 1: Géneros musicales
    // GET https://api.deezer.com/genre
    @GET("genre")
    suspend fun getGenres(): Response<GenreListResponse>

    // Endpoint Vista 2: Detalle específico de una Pista / Track
    // GET https://api.deezer.com/track/{id}
    @GET("track/{id}")
    suspend fun getTrackDetail(
        @Path("id") trackId: Long
    ): Response<Track>

    // Endpoint Vista 2: Detalle específico de un Álbum
    // GET https://api.deezer.com/album/{id}
    @GET("album/{id}")
    suspend fun getAlbumDetail(
        @Path("id") albumId: Long
    ): Response<Album>

    // Endpoint Vista 2: Detalle específico de un Artista
    // GET https://api.deezer.com/artist/{id}
    @GET("artist/{id}")
    suspend fun getArtistDetail(
        @Path("id") artistId: Long
    ): Response<Artist>
}
