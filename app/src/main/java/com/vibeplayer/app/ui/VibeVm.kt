package com.vibeplayer.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vibeplayer.app.data.Api
import com.vibeplayer.app.data.AppSettings
import com.vibeplayer.app.data.Artist
import com.vibeplayer.app.data.FavoriteEntity
import com.vibeplayer.app.data.HistoryEntity
import com.vibeplayer.app.data.PlaylistEntity
import com.vibeplayer.app.data.PlaylistTrackEntity
import com.vibeplayer.app.data.SettingsRepo
import com.vibeplayer.app.data.Track
import com.vibeplayer.app.data.VibeDb
import com.vibeplayer.app.data.toTrack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VibeVm(app: Application) : AndroidViewModel(app) {
    private val dao = VibeDb.get(app).dao()
    private val repo = SettingsRepo(app)

    val settings: StateFlow<AppSettings> =
        repo.flow.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    var chart by mutableStateOf<List<Track>>(emptyList())
    var topArtists by mutableStateOf<List<Artist>>(emptyList())
    var homeLoading by mutableStateOf(false)
    var homeError by mutableStateOf<String?>(null)

    var query by mutableStateOf("")
    var foundTracks by mutableStateOf<List<Track>>(emptyList())
    var foundArtists by mutableStateOf<List<Artist>>(emptyList())
    var searching by mutableStateOf(false)
    var searchError by mutableStateOf<String?>(null)
    var searched by mutableStateOf(false)

    var pickTrack by mutableStateOf<Track?>(null)

    val history: StateFlow<List<HistoryEntity>> =
        dao.history().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val favorites: StateFlow<List<Track>> =
        dao.favorites().map { l -> l.map { it.toTrack() } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val playlists: StateFlow<List<PlaylistEntity>> =
        dao.playlists().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            homeLoading = true
            homeError = null
            try {
                chart = Api.chart()
                topArtists = Api.topArtists()
            } catch (e: Exception) {
                homeError = e.message ?: "Ошибка сети"
            }
            homeLoading = false
        }
    }

    fun search(q: String) {
        query = q
        val text = q.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            searching = true
            searchError = null
            try {
                foundTracks = Api.searchTracks(text)
                foundArtists = Api.searchArtists(text)
                searched = true
                dao.addHistory(HistoryEntity(text, System.currentTimeMillis()))
            } catch (e: Exception) {
                searchError = e.message ?: "Ошибка сети"
            }
            searching = false
        }
    }

    fun clearHistory() {
        viewModelScope.launch { dao.clearHistory() }
    }

    fun toggleFavorite(t: Track, isFav: Boolean) {
        viewModelScope.launch {
            if (isFav) {
                dao.removeFavorite(t.id)
            } else {
                dao.addFavorite(
                    FavoriteEntity(t.id, t.title, t.artist, t.cover, t.preview, t.duration, System.currentTimeMillis())
                )
            }
        }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { dao.addPlaylist(PlaylistEntity(name = name.trim())) }
    }

    fun deletePlaylist(p: PlaylistEntity) {
        viewModelScope.launch {
            dao.clearPlaylist(p.id)
            dao.deletePlaylist(p.id)
        }
    }

    fun addToPlaylist(pid: Long, t: Track) {
        viewModelScope.launch {
            dao.addToPlaylist(
                PlaylistTrackEntity(pid, t.id, t.title, t.artist, t.cover, t.preview, t.duration, System.currentTimeMillis())
            )
        }
    }

    fun removeFromPlaylist(pid: Long, t: Track) {
        viewModelScope.launch { dao.removeFromPlaylist(pid, t.id) }
    }

    fun playlistTracks(pid: Long): Flow<List<Track>> =
        dao.playlistTracks(pid).map { l -> l.map { it.toTrack() } }

    fun setTheme(v: Int) { viewModelScope.launch { repo.setTheme(v) } }
    fun setDynamic(v: Boolean) { viewModelScope.launch { repo.setDynamic(v) } }
    fun setAccent(v: Int) { viewModelScope.launch { repo.setAccent(v) } }
    fun setCover(v: Int) { viewModelScope.launch { repo.setCover(v) } }
    fun setRadius(v: Int) { viewModelScope.launch { repo.setRadius(v) } }
}
