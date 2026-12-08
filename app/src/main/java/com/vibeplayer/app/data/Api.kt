package com.vibeplayer.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object Api {
    private const val BASE = "https://api.deezer.com"

    private suspend fun get(url: String): JSONObject = withContext(Dispatchers.IO) {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 10000
        c.readTimeout = 15000
        try {
            JSONObject(c.inputStream.bufferedReader().readText())
        } finally {
            c.disconnect()
        }
    }

    private fun tracks(j: JSONObject): List<Track> {
        val a = j.optJSONArray("data") ?: return emptyList()
        val out = ArrayList<Track>()
        for (i in 0 until a.length()) {
            val o = a.getJSONObject(i)
            out.add(
                Track(
                    id = o.getLong("id"),
                    title = o.optString("title"),
                    artist = o.optJSONObject("artist")?.optString("name") ?: "",
                    cover = o.optJSONObject("album")?.optString("cover_big") ?: "",
                    preview = o.optString("preview"),
                    duration = o.optInt("duration")
                )
            )
        }
        return out
    }

    private fun artists(j: JSONObject): List<Artist> {
        val a = j.optJSONArray("data") ?: return emptyList()
        val out = ArrayList<Artist>()
        for (i in 0 until a.length()) {
            val o = a.getJSONObject(i)
            out.add(Artist(o.getLong("id"), o.optString("name"), o.optString("picture_big")))
        }
        return out
    }

    suspend fun chart(): List<Track> = tracks(get("$BASE/chart/0/tracks?limit=40"))
    suspend fun topArtists(): List<Artist> = artists(get("$BASE/chart/0/artists?limit=15"))
    suspend fun searchTracks(q: String): List<Track> =
        tracks(get("$BASE/search?limit=30&q=" + URLEncoder.encode(q, "UTF-8")))
    suspend fun searchArtists(q: String): List<Artist> =
        artists(get("$BASE/search/artist?limit=12&q=" + URLEncoder.encode(q, "UTF-8")))
}
