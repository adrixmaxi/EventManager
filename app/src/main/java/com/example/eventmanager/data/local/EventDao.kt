package com.example.eventmanager.data.local

import androidx.room.*
import com.example.eventmanager.data.model.Event
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events")
    fun getAllEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events")
    suspend fun getAllEventsSync(): List<Event>

    @Query("SELECT * FROM events WHERE isFavorite = 1")
    fun getFavoriteEvents(): Flow<List<Event>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEvents(events: List<Event>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event)

    @Update
    suspend fun updateEvent(event: Event)

    @Query("UPDATE events SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFav: Boolean)

    @Query("SELECT isFavorite FROM events WHERE id = :id")
    suspend fun isFavorite(id: String): Boolean

    @Query("SELECT * FROM events WHERE id = :id")
    fun getEventById(id: String): Flow<Event?>
}
