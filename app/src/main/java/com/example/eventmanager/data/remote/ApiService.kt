package com.example.eventmanager.data.remote

import retrofit2.http.GET

interface ApiService {
    @GET("v3/32b6a85c-2fc0-4a77-a5bc-7f81db3d1cff")
    suspend fun getEvents(): List<EventDto>
}
