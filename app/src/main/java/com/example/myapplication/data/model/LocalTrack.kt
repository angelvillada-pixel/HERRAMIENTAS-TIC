package com.example.myapplication.data.model

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore

data class LocalTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: Uri,
    val albumArtUri: Uri? = null
) {
    companion object {
        fun createAlbumArtUri(albumId: Long): Uri {
            val sArtworkUri = Uri.parse("content://media/external/audio/albumart")
            return ContentUris.withAppendedId(sArtworkUri, albumId)
        }
    }
}
