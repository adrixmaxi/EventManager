package com.example.eventmanager.data.remote

data class EventDto(
    val id: String,
    val title: String,
    val description: String,
    val date: String,
    val location: String,
    val status: String,
    val imageUrl: String,
    val speakers: List<String>,
    val agenda: List<String>
)
