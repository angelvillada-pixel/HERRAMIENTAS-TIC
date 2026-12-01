package com.example.myapplication.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.myapplication.data.model.LocalTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalMusicRepository(private val context: Context) {

    suspend fun getLocalAudioFiles(): List<LocalTrack> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<LocalTrack>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID
        )

        // Filtrar audios de duración mayor a 15 segundos y clasificados como música
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 15000"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            val query = context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )

            query?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(titleColumn) ?: "Música Desconocida"
                    val artist = cursor.getString(artistColumn) ?: "Artista Desconocido"
                    val album = cursor.getString(albumColumn) ?: "Álbum Desconocido"
                    val duration = cursor.getLong(durationColumn)
                    val albumId = cursor.getLong(albumIdColumn)

                    // Filtrar notas de voz de WhatsApp o audios de llamadas
                    val titleLower = title.lowercase()
                    val artistLower = artist.lowercase()
                    val albumLower = album.lowercase()

                    val isWhatsAppOrVoiceNote = titleLower.contains("aud-") ||
                            titleLower.contains("ptt-") ||
                            titleLower.contains("whatsapp") ||
                            artistLower.contains("whatsapp") ||
                            albumLower.contains("whatsapp") ||
                            titleLower.startsWith("rec-") ||
                            titleLower.startsWith("voice")

                    if (!isWhatsAppOrVoiceNote) {
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            id
                        )
                        val albumArtUri = LocalTrack.createAlbumArtUri(albumId)

                        tracks.add(
                            LocalTrack(
                                id = id,
                                title = title,
                                artist = if (artist.contains("<unknown>", ignoreCase = true)) "Artista Desconocido" else artist,
                                album = if (album.contains("<unknown>", ignoreCase = true)) "Álbum MP3" else album,
                                durationMs = duration,
                                contentUri = contentUri,
                                albumArtUri = albumArtUri
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        tracks
    }
}
