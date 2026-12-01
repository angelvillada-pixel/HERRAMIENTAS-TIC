package com.example.myapplication.data.model

import com.google.gson.annotations.SerializedName

// 1. Entidad Musical: Genre (Género Musical)
data class Genre(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("picture") val picture: String? = null,
    @SerializedName("picture_medium") val pictureMedium: String? = null
)

data class GenreListResponse(
    @SerializedName("data") val data: List<Genre>
)

// 2. Entidad Musical: Artist (Artista)
data class Artist(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("link") val link: String? = null,
    @SerializedName("picture") val picture: String? = null,
    @SerializedName("picture_medium") val pictureMedium: String? = null,
    @SerializedName("nb_album") val nbAlbum: Int? = null,
    @SerializedName("nb_fan") val nbFan: Int? = null
)

// 3. Entidad Musical: Album (Álbum)
data class Album(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("cover_medium") val coverMedium: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("genre_id") val genreId: Long? = null,
    @SerializedName("artist") val artist: Artist? = null,
    @SerializedName("tracks") val tracks: TrackListResponse? = null
)

// 4. Entidad Musical: Track (Canción / Pista)
data class Track(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("duration") val duration: Int = 0,
    @SerializedName("preview") val preview: String? = null,
    @SerializedName("rank") val rank: Int? = null,
    @SerializedName("artist") val artist: Artist? = null,
    @SerializedName("album") val album: Album? = null
)

data class TrackListResponse(
    @SerializedName("data") val data: List<Track>
)

data class DeezerSearchResponse(
    @SerializedName("data") val data: List<Track>,
    @SerializedName("total") val total: Int? = null
)

data class DeezerChartResponse(
    @SerializedName("tracks") val tracks: TrackListResponse? = null,
    @SerializedName("albums") val albums: AlbumListResponse? = null,
    @SerializedName("artists") val artistList: ArtistListResponse? = null
)

data class AlbumListResponse(
    @SerializedName("data") val data: List<Album>
)

data class ArtistListResponse(
    @SerializedName("data") val data: List<Artist>
)
