package com.vibeplayer.app.data

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val cover: String,
    val preview: String,
    val duration: Int
)

data class Artist(val id: Long, val name: String, val picture: String)
