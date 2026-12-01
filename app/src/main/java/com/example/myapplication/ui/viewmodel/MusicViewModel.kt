package com.example.myapplication.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Album
import com.example.myapplication.data.model.Artist
import com.example.myapplication.data.model.Genre
import com.example.myapplication.data.model.LocalTrack
import com.example.myapplication.data.model.Track
import com.example.myapplication.data.remote.FullAudioStreamResolver
import com.example.myapplication.data.repository.DeezerRepository
import com.example.myapplication.data.repository.LocalMusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MusicViewModel(
    private val repository: DeezerRepository = DeezerRepository()
) : ViewModel() {

    // Estado Vista 1: Búsqueda y exploración
    private val _searchQuery = MutableStateFlow("rock")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResultsState = MutableStateFlow<UiState<List<Track>>>(UiState.Loading)
    val searchResultsState: StateFlow<UiState<List<Track>>> = _searchResultsState.asStateFlow()

    private val _genresState = MutableStateFlow<UiState<List<Genre>>>(UiState.Loading)
    val genresState: StateFlow<UiState<List<Genre>>> = _genresState.asStateFlow()

    // Lista de reproducción (Queue / Playlist activa online)
    private val _currentPlaylist = MutableStateFlow<List<Track>>(emptyList())
    val currentPlaylist: StateFlow<List<Track>> = _currentPlaylist.asStateFlow()

    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    // Estado Vista "Tu Música" (MP3 Local)
    private val _localTracksState = MutableStateFlow<UiState<List<LocalTrack>>>(UiState.Loading)
    val localTracksState: StateFlow<UiState<List<LocalTrack>>> = _localTracksState.asStateFlow()

    private val _selectedLocalTrack = MutableStateFlow<LocalTrack?>(null)
    val selectedLocalTrack: StateFlow<LocalTrack?> = _selectedLocalTrack.asStateFlow()

    private val _isLocalMode = MutableStateFlow(false)
    val isLocalMode: StateFlow<Boolean> = _isLocalMode.asStateFlow()

    // Estado Vista 2: Detalle de pista / álbum / artista
    private val _selectedTrackState = MutableStateFlow<UiState<Track>>(UiState.Loading)
    val selectedTrackState: StateFlow<UiState<Track>> = _selectedTrackState.asStateFlow()

    private val _selectedAlbumState = MutableStateFlow<UiState<Album>>(UiState.Loading)
    val selectedAlbumState: StateFlow<UiState<Album>> = _selectedAlbumState.asStateFlow()

    private val _selectedArtistState = MutableStateFlow<UiState<Artist>>(UiState.Loading)
    val selectedArtistState: StateFlow<UiState<Artist>> = _selectedArtistState.asStateFlow()

    // URL de audio activa (Full Stream gratuito o URI MP3 local)
    private val _activeAudioUrl = MutableStateFlow<String?>(null)
    val activeAudioUrl: StateFlow<String?> = _activeAudioUrl.asStateFlow()

    private val _isFullAudioMode = MutableStateFlow(false)
    val isFullAudioMode: StateFlow<Boolean> = _isFullAudioMode.asStateFlow()

    init {
        loadGenres()
        searchTracks("rock")
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun searchTracks(query: String = _searchQuery.value) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _searchResultsState.value = UiState.Loading
            val result = repository.searchTracks(query)
            result.fold(
                onSuccess = { tracks ->
                    _searchResultsState.value = UiState.Success(tracks)
                    _currentPlaylist.value = tracks
                },
                onFailure = { error ->
                    _searchResultsState.value = UiState.Error(error.localizedMessage ?: "Error desconocido")
                }
            )
        }
    }

    fun loadGenres() {
        viewModelScope.launch {
            _genresState.value = UiState.Loading
            val result = repository.getGenres()
            result.fold(
                onSuccess = { genres ->
                    _genresState.value = UiState.Success(genres)
                },
                onFailure = { error ->
                    _genresState.value = UiState.Error(error.localizedMessage ?: "Error al cargar géneros")
                }
            )
        }
    }

    // Escanear canciones MP3 locales del teléfono
    fun loadLocalTracks(context: Context) {
        viewModelScope.launch {
            _localTracksState.value = UiState.Loading
            try {
                val localRepo = LocalMusicRepository(context)
                val localFiles = localRepo.getLocalAudioFiles()
                _localTracksState.value = UiState.Success(localFiles)
            } catch (e: Exception) {
                _localTracksState.value = UiState.Error(e.localizedMessage ?: "Error al escanear música local")
            }
        }
    }

    // Seleccionar canción MP3 local
    fun selectLocalTrack(localTrack: LocalTrack) {
        _isLocalMode.value = true
        _selectedLocalTrack.value = localTrack
        _activeAudioUrl.value = localTrack.contentUri.toString()
        _isFullAudioMode.value = true

        // Adaptar a la estructura de Track para el reproductor
        val dummyTrack = Track(
            id = localTrack.id,
            title = localTrack.title,
            duration = (localTrack.durationMs / 1000).toInt(),
            preview = localTrack.contentUri.toString(),
            artist = Artist(id = 0, name = localTrack.artist),
            album = Album(id = 0, title = localTrack.album, cover = localTrack.albumArtUri?.toString())
        )
        _selectedTrackState.value = UiState.Success(dummyTrack)
    }

    fun selectTrack(trackId: Long) {
        // Si estamos en modo MP3 Local y es la pista seleccionada, conservar la reproducción local
        if (_isLocalMode.value && _selectedLocalTrack.value?.id == trackId) {
            return
        }

        _isLocalMode.value = false
        _selectedLocalTrack.value = null

        val index = _currentPlaylist.value.indexOfFirst { it.id == trackId }
        if (index != -1) {
            _currentTrackIndex.value = index
        }

        viewModelScope.launch {
            _selectedTrackState.value = UiState.Loading
            _activeAudioUrl.value = null
            _isFullAudioMode.value = false

            val result = repository.getTrackDetail(trackId)
            result.fold(
                onSuccess = { track ->
                    _selectedTrackState.value = UiState.Success(track)
                    _activeAudioUrl.value = track.preview // Respaldo inmediato sin retraso

                    track.album?.id?.let { loadAlbumDetail(it) }
                    track.artist?.id?.let { loadArtistDetail(it) }

                    // Resolución asíncrona de canción completa en segundo plano
                    resolveFullAudioInBackground(track.title, track.artist?.name ?: "")
                },
                onFailure = { error ->
                    _selectedTrackState.value = UiState.Error(error.localizedMessage ?: "Error al cargar pista")
                }
            )
        }
    }

    private fun resolveFullAudioInBackground(title: String, artist: String) {
        viewModelScope.launch {
            val fullUrl = FullAudioStreamResolver.resolveFullAudioUrl(title, artist)
            if (!fullUrl.isNullOrEmpty() && !_isLocalMode.value) {
                _activeAudioUrl.value = fullUrl
                _isFullAudioMode.value = true
            }
        }
    }

    fun playNextTrack() {
        if (_isLocalMode.value) {
            val localList = (_localTracksState.value as? UiState.Success)?.data ?: return
            if (localList.isEmpty()) return
            val currentIndex = localList.indexOfFirst { it.id == _selectedLocalTrack.value?.id }
            val nextIndex = if (currentIndex == -1) 0 else (currentIndex + 1) % localList.size
            selectLocalTrack(localList[nextIndex])
            return
        }

        val playlist = _currentPlaylist.value
        if (playlist.isEmpty()) return
        val nextIndex = (_currentTrackIndex.value + 1) % playlist.size
        _currentTrackIndex.value = nextIndex
        val nextTrack = playlist[nextIndex]
        selectTrack(nextTrack.id)
    }

    fun playPreviousTrack() {
        if (_isLocalMode.value) {
            val localList = (_localTracksState.value as? UiState.Success)?.data ?: return
            if (localList.isEmpty()) return
            val currentIndex = localList.indexOfFirst { it.id == _selectedLocalTrack.value?.id }
            val prevIndex = if (currentIndex <= 0) localList.size - 1 else currentIndex - 1
            selectLocalTrack(localList[prevIndex])
            return
        }

        val playlist = _currentPlaylist.value
        if (playlist.isEmpty()) return
        val prevIndex = if (_currentTrackIndex.value - 1 < 0) playlist.size - 1 else _currentTrackIndex.value - 1
        _currentTrackIndex.value = prevIndex
        val prevTrack = playlist[prevIndex]
        selectTrack(prevTrack.id)
    }

    private fun loadAlbumDetail(albumId: Long) {
        viewModelScope.launch {
            _selectedAlbumState.value = UiState.Loading
            val result = repository.getAlbumDetail(albumId)
            result.fold(
                onSuccess = { album ->
                    _selectedAlbumState.value = UiState.Success(album)
                },
                onFailure = { error ->
                    _selectedAlbumState.value = UiState.Error(error.localizedMessage ?: "Error al cargar álbum")
                }
            )
        }
    }

    private fun loadArtistDetail(artistId: Long) {
        viewModelScope.launch {
            _selectedArtistState.value = UiState.Loading
            val result = repository.getArtistDetail(artistId)
            result.fold(
                onSuccess = { artist ->
                    _selectedArtistState.value = UiState.Success(artist)
                },
                onFailure = { error ->
                    _selectedArtistState.value = UiState.Error(error.localizedMessage ?: "Error al cargar artista")
                }
            )
        }
    }
}
