package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Album
import com.example.myapplication.data.model.Artist
import com.example.myapplication.data.model.DeezerChartResponse
import com.example.myapplication.data.model.Genre
import com.example.myapplication.data.model.Track
import com.example.myapplication.data.remote.DeezerApiService
import com.example.myapplication.data.remote.RetrofitClient

class DeezerRepository(
    private val apiService: DeezerApiService = RetrofitClient.deezerApiService
) {
    suspend fun searchTracks(query: String): Result<List<Track>> {
        return try {
            val response = apiService.searchTracks(query)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error en la API: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getChart(): Result<DeezerChartResponse> {
        return try {
            val response = apiService.getChart()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar chart: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGenres(): Result<List<Genre>> {
        return try {
            val response = apiService.getGenres()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Error al obtener géneros"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTrackDetail(trackId: Long): Result<Track> {
        return try {
            val response = apiService.getTrackDetail(trackId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("No se encontró el track $trackId"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAlbumDetail(albumId: Long): Result<Album> {
        return try {
            val response = apiService.getAlbumDetail(albumId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("No se encontró el álbum $albumId"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getArtistDetail(artistId: Long): Result<Artist> {
        return try {
            val response = apiService.getArtistDetail(artistId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("No se encontró el artista $artistId"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
