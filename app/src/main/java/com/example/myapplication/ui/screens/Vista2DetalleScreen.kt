package com.example.myapplication.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.data.model.Track
import com.example.myapplication.ui.viewmodel.MusicViewModel
import com.example.myapplication.ui.viewmodel.UiState
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Vista2DetalleScreen(
    trackId: Long,
    viewModel: MusicViewModel,
    onBackClick: () -> Unit
) {
    LaunchedEffect(trackId) {
        if (!viewModel.isLocalMode.value || viewModel.selectedLocalTrack.value?.id != trackId) {
            viewModel.selectTrack(trackId)
        }
    }

    val selectedTrackState by viewModel.selectedTrackState.collectAsState()
    val playlist by viewModel.currentPlaylist.collectAsState()
    val currentTrackIndex by viewModel.currentTrackIndex.collectAsState()
    val activeAudioUrl by viewModel.activeAudioUrl.collectAsState()
    val isFullAudioMode by viewModel.isFullAudioMode.collectAsState()
    val isLocalMode by viewModel.isLocalMode.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Canción & Reproductor") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val trackState = selectedTrackState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.padding(32.dp))
                }
                is UiState.Error -> {
                    Text(
                        text = "Error al cargar la pista: ${trackState.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is UiState.Success -> {
                    val track = trackState.data
                    val minutes = track.duration / 60
                    val seconds = track.duration % 60
                    val durationStr = String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)

                    // Carátula del Álbum (Entidad 3: Album)
                    Card(
                        elevation = CardDefaults.cardElevation(8.dp),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(240.dp)
                    ) {
                        AsyncImage(
                            model = track.album?.coverMedium ?: track.artist?.pictureMedium,
                            contentDescription = track.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Título de la Pista (Entidad 4: Track)
                    Text(
                        text = track.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Nombre del Artista (Entidad 2: Artist)
                    Text(
                        text = track.artist?.name ?: "Artista Desconocido",
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Álbum: ${track.album?.title ?: "Sencillo"}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metadatos adicionales (Duración, Rank)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MetadataBadge(title = "Duración", value = durationStr)
                        MetadataBadge(title = "Ranking Deezer", value = "#${track.rank ?: 0}")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Reproductor de Audio Completo (MP3 Local / Streaming HQ)
                    RealAudioPlayerCard(
                        currentTrack = track,
                        audioUrl = activeAudioUrl ?: track.preview,
                        isFullAudio = isFullAudioMode,
                        isLocalMode = isLocalMode,
                        onNextClick = { viewModel.playNextTrack() },
                        onPreviousClick = { viewModel.playPreviousTrack() }
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Sección de Lista de Reproducción (Queue / Canciones Siguientes)
                    if (playlist.isNotEmpty() && !isLocalMode) {
                        Text(
                            text = "Lista de Reproducción (${playlist.size} canciones)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            playlist.forEachIndexed { index, queueTrack ->
                                val isCurrent = index == currentTrackIndex || queueTrack.id == track.id
                                PlaylistRowItem(
                                    track = queueTrack,
                                    isPlayingCurrent = isCurrent,
                                    onClick = { viewModel.selectTrack(queueTrack.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RealAudioPlayerCard(
    currentTrack: Track,
    audioUrl: String?,
    isFullAudio: Boolean,
    isLocalMode: Boolean,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit
) {
    val context = LocalContext.current

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPreparing by remember { mutableStateOf(false) }
    var isRepeatEnabled by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableFloatStateOf(0f) }

    // Duración total real de la canción (en milisegundos)
    val initialDurationMs = if (currentTrack.duration > 0) (currentTrack.duration * 1000).toFloat() else 30000f
    var totalDurationMs by remember(currentTrack.id) { mutableFloatStateOf(initialDurationMs) }

    // Función para iniciar o cargar un nuevo audio sin forzar autoreproducción inesperada
    fun prepareOrStartAudio(url: String, shouldPlayImmediately: Boolean = false) {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaPlayer = null
        isPlaying = false
        currentPositionMs = 0f

        if (url.isEmpty()) return

        isPreparing = true
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )

                val parsedUri = Uri.parse(url)
                if (url.startsWith("content://") || url.startsWith("file://")) {
                    setDataSource(context, parsedUri)
                } else {
                    setDataSource(url)
                }

                setOnPreparedListener { mp ->
                    isPreparing = false
                    if (mp.duration > 0) {
                        totalDurationMs = mp.duration.toFloat()
                    }
                    if (shouldPlayImmediately) {
                        mp.start()
                        isPlaying = true
                    }
                }
                setOnCompletionListener {
                    if (isRepeatEnabled) {
                        currentPositionMs = 0f
                        it.seekTo(0)
                        it.start()
                        isPlaying = true
                    } else {
                        isPlaying = false
                        currentPositionMs = 0f
                        onNextClick()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    isPreparing = false
                    isPlaying = false
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isPreparing = false
            isPlaying = false
        }
    }

    // Al cambiar de canción o URL activa, preparar el audio
    LaunchedEffect(currentTrack.id, audioUrl) {
        if (!audioUrl.isNullOrEmpty()) {
            prepareOrStartAudio(audioUrl, shouldPlayImmediately = isPlaying)
        }
    }

    // Actualización continua de la barra de progreso mientras suena el audio
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    currentPositionMs = player.currentPosition.toFloat()
                    if (player.duration > 0) {
                        totalDurationMs = player.duration.toFloat()
                    }
                }
            }
            delay(200)
        }
    }

    // Liberación del reproductor de audio al salir de la pantalla
    DisposableEffect(currentTrack.id) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            mediaPlayer = null
            isPlaying = false
            isPreparing = false
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val badgeText = when {
                audioUrl.isNullOrEmpty() -> "Audio No Disponible"
                isLocalMode -> "🎵 Canción Local MP3 (Completa)"
                isFullAudio -> "🎵 Canción Completa (Streaming HQ)"
                else -> "Muestra de Audio (30s)"
            }

            Surface(
                color = if (isLocalMode || isFullAudio) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = badgeText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = if (isLocalMode || isFullAudio) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val currentSec = (currentPositionMs / 1000).toInt()
            val totalSec = (totalDurationMs / 1000).toInt()
            val currentFormatted = String.format(Locale.getDefault(), "%d:%02d", currentSec / 60, currentSec % 60)
            val totalFormatted = String.format(Locale.getDefault(), "%d:%02d", totalSec / 60, totalSec % 60)

            Slider(
                value = currentPositionMs.coerceIn(0f, totalDurationMs),
                onValueChange = { newValue ->
                    currentPositionMs = newValue
                    mediaPlayer?.seekTo(newValue.toInt())
                },
                valueRange = 0f..totalDurationMs.coerceAtLeast(1f),
                modifier = Modifier.fillMaxWidth(),
                enabled = !audioUrl.isNullOrEmpty() && !isPreparing
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(currentFormatted, fontSize = 12.sp, color = Color.Gray)
                Text(totalFormatted, fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fila de Controles de Reproducción (Repetir, Anterior, Play/Pausa, Siguiente, Me Gusta)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Botón Repetir (Toggle)
                IconButton(onClick = { isRepeatEnabled = !isRepeatEnabled }) {
                    RepeatIcon(tint = if (isRepeatEnabled) MaterialTheme.colorScheme.primary else Color.Gray)
                }

                // Botón Canción Anterior
                IconButton(onClick = onPreviousClick) {
                    SkipPreviousIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Botón Principal Play / Pausa
                FloatingActionButton(
                    onClick = {
                        if (audioUrl.isNullOrEmpty()) return@FloatingActionButton

                        if (mediaPlayer == null) {
                            prepareOrStartAudio(audioUrl, shouldPlayImmediately = true)
                        } else {
                            mediaPlayer?.let { player ->
                                if (player.isPlaying) {
                                    player.pause()
                                    isPlaying = false
                                } else {
                                    player.start()
                                    isPlaying = true
                                }
                            }
                        }
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    if (isPreparing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else if (isPlaying) {
                        PauseBarsIcon()
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Reproducir",
                            tint = Color.White
                        )
                    }
                }

                // Botón Canción Siguiente
                IconButton(onClick = onNextClick) {
                    SkipNextIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Botón Me Gusta
                IconButton(onClick = { isFavorite = !isFavorite }) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Me gusta",
                        tint = if (isFavorite) Color.Red else Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistRowItem(
    track: Track,
    isPlayingCurrent: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isPlayingCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(if (isPlayingCurrent) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = track.album?.coverMedium ?: track.artist?.pictureMedium,
                contentDescription = track.title,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    fontWeight = if (isPlayingCurrent) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp,
                    color = if (isPlayingCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist?.name ?: "Artista",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isPlayingCurrent) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Sonando",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproducir",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SkipNextIcon(tint: Color = Color.White) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.size(22.dp)
    ) {
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Siguiente",
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .background(tint, shape = RoundedCornerShape(1.dp))
        )
    }
}

@Composable
fun SkipPreviousIcon(tint: Color = Color.White) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.size(22.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .background(tint, shape = RoundedCornerShape(1.dp))
        )
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Anterior",
            tint = tint,
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer(rotationZ = 180f)
        )
    }
}

@Composable
fun RepeatIcon(tint: Color = Color.Gray) {
    Text(
        text = "🔁",
        fontSize = 16.sp,
        color = tint
    )
}

@Composable
fun PauseBarsIcon(tint: Color = Color.White) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.size(20.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(0.7f)
                .background(tint, shape = RoundedCornerShape(2.dp))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(0.7f)
                .background(tint, shape = RoundedCornerShape(2.dp))
        )
    }
}

@Composable
fun MetadataBadge(title: String, value: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
