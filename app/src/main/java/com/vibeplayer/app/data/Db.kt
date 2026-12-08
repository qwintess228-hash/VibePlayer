package com.vibeplayer.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val cover: String,
    val preview: String,
    val duration: Int,
    val addedAt: Long
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "playlist_tracks", primaryKeys = ["playlistId", "id"])
data class PlaylistTrackEntity(
    val playlistId: Long,
    val id: Long,
    val title: String,
    val artist: String,
    val cover: String,
    val preview: String,
    val duration: Int,
    val addedAt: Long
)

@Entity(tableName = "search_history")
data class HistoryEntity(
    @PrimaryKey val text: String,
    val ts: Long
)

fun FavoriteEntity.toTrack() = Track(id, title, artist, cover, preview, duration)
fun PlaylistTrackEntity.toTrack() = Track(id, title, artist, cover, preview, duration)

@Dao
interface VibeDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun favorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(e: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun removeFavorite(id: Long)

    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun playlists(): Flow<List<PlaylistEntity>>

    @Insert
    suspend fun addPlaylist(p: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :id")
    suspend fun clearPlaylist(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToPlaylist(e: PlaylistTrackEntity)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :pid AND id = :tid")
    suspend fun removeFromPlaylist(pid: Long, tid: Long)

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :pid ORDER BY addedAt")
    fun playlistTracks(pid: Long): Flow<List<PlaylistTrackEntity>>

    @Query("SELECT * FROM search_history ORDER BY ts DESC LIMIT 20")
    fun history(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHistory(h: HistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearHistory()
}

@Database(
    entities = [FavoriteEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class, HistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VibeDb : RoomDatabase() {
    abstract fun dao(): VibeDao

    companion object {
        @Volatile private var inst: VibeDb? = null
        fun get(ctx: Context): VibeDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(ctx.applicationContext, VibeDb::class.java, "vibe.db")
                .build().also { inst = it }
        }
    }
}
