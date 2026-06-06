package com.example.eventmanager.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey val id: String,
    val titulo: String,
    val descripcion: String,
    val fecha: String,
    val lugar: String,
    val cuposDisponibles: Boolean,
    val imageUrl: String,
    val speakers: List<String> = emptyList(),
    val agenda: List<String> = emptyList(),
    val isFavorite: Boolean = false
)
