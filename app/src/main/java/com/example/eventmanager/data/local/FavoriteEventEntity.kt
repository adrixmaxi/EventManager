package com.example.eventmanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEventEntity(
    @PrimaryKey val eventId: String
)
