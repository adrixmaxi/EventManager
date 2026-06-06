package com.example.eventmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.eventmanager.data.local.AppDatabase
import com.example.eventmanager.data.local.ThemePreferences
import com.example.eventmanager.data.remote.ApiService
import com.example.eventmanager.data.repository.EventRepository
import com.example.eventmanager.ui.MainScreen
import com.example.eventmanager.ui.theme.TechEventTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import coil.ImageLoader
import coil.decode.SvgDecoder

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Removed imageLoader initialization until dependency is fully resolved
        // and using Default ImageLoader for now.

        val apiService = Retrofit.Builder()
            .baseUrl("https://run.mocky.io/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
            
        val database = AppDatabase.getDatabase(this)
        val repository = EventRepository(apiService, database.eventDao())
        val themePreferences = ThemePreferences(this)

        enableEdgeToEdge()
        setContent {
            val isDarkMode by themePreferences.isDarkMode.collectAsState(initial = false)
            val windowSizeClass = calculateWindowSizeClass(this)
            
            TechEventTheme(darkTheme = isDarkMode) {
                // Se usa MainScreen para dispositivos móviles/compactos (con barra de navegación inferior)
                // O TechEventApp si se prefiere la lógica de tablet directamente. 
                // Dado que MainScreen es el punto de entrada principal configurado antes:
                MainScreen(repository = repository, themePreferences = themePreferences)
            }
        }
    }
}
