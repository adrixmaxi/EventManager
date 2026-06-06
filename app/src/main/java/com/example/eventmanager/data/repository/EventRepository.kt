package com.example.eventmanager.data.repository

import com.example.eventmanager.data.local.EventDao
import com.example.eventmanager.data.model.Event
import com.example.eventmanager.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import java.io.IOException

class EventRepository(
    private val apiService: ApiService,
    private val eventDao: EventDao
) {
    fun getEventsWithFavorites(isOfflineManualMode: Boolean = false): Flow<Triple<List<Event>, Boolean, String?>> = flow {
        var isOffline = false
        var error: String? = null
        
        if (!isOfflineManualMode) {
            try {
                val remoteResponse = apiService.getEvents()
                val remote = remoteResponse.map { dto ->
                    Event(
                        id = dto.id, titulo = dto.title, descripcion = dto.description,
                        fecha = dto.date, lugar = dto.location,
                        cuposDisponibles = dto.status == "Cupos Disponibles",
                        imageUrl = dto.imageUrl, speakers = dto.speakers, agenda = dto.agenda
                    )
                }
                if (remote.isNotEmpty()) {
                    eventDao.insertEvents(remote)
                }
            } catch (e: Exception) {
                isOffline = true
                error = "Modo sin conexión (automático)"
            }
        } else {
            isOffline = true
            error = "Modo sin conexión (manual)"
        }

        // Si la base de datos está vacía, insertamos datos de prueba para asegurar que se vea algo
        val currentEvents = eventDao.getAllEventsSync()
        if (currentEvents.isEmpty()) {
            eventDao.insertEvents(getMockEvents())
        }

        emitAll(eventDao.getAllEvents().map { Triple(it, isOffline, error) })
    }.flowOn(Dispatchers.IO)

    private fun getMockEvents() = listOf(
        Event(
            "1", "Congreso Internacional de Inteligencia Artificial",
            "Un espacio para explorar los avances más recientes en inteligencia artificial, aprendizaje automático y sus aplicaciones en la industria, la educación y la sociedad.",
            "23 - 24 Mayo 2025", "Guadalajara, México", true,
            "https://images.unsplash.com/photo-1677442136019-21780ecad995?w=800",
            listOf("Dra. Ana Torres|Investigadora en IA, Google", "Dr. Luis Hernández|CTO en NeuralSoft", "Mtra. Sofía Ramírez|Data Scientist, NVIDIA"),
            listOf("09:00 - Registro y bienvenida", "10:00 - IA Generativa: El futuro es ahora - Dra. Ana Torres", "11:30 - Coffee Break", "12:00 - Ética y regulación en IA - Dr. Luis Hernández", "13:30 - Networking Lunch")
        ),
        Event(
            "2", "Cloud & DevOps Summit 2025",
            "Aprende sobre arquitecturas cloud native, escalabilidad con Kubernetes y las últimas tendencias en automatización y CI/CD para equipos de alto rendimiento.",
            "12 Junio 2025", "Monterrey, México", true,
            "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=800",
            listOf("Ing. Carlos Ruiz|Cloud Architect, AWS", "Lic. Elena Gómez|DevOps Engineer, Microsoft"),
            listOf("08:30 - Intro a Multi-Cloud", "10:00 - Workshop Kubernetes", "12:00 - DevOps Culture Panel")
        ),
        Event(
            "3", "Kotlin Conf México 2025",
            "La reunión anual más importante para desarrolladores Kotlin en Latinoamérica. Charlas técnicas, workshops y networking con expertos de JetBrains y Google.",
            "5 Julio 2025", "Ciudad de México", true,
            "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=800",
            listOf("Sebastian Aigner|Kotlin Developer Advocate", "Mila Kiseleva|JetBrains Expert", "Diego Martínez|Google Developer Expert"),
            listOf("09:00 - Keynote Kotlin 2.0", "11:00 - Coroutines deep dive", "14:00 - Multiplatform for Mobile"),
            isFavorite = true
        ),
        Event(
            "4", "CyberSecurity Latam 2025",
            "Protegiendo el futuro digital. Conoce las últimas amenazas y estrategias de defensa en ciberseguridad para infraestructuras críticas y empresas globales.",
            "18 - 19 Julio 2025", "Bogotá, Colombia", false,
            "https://images.unsplash.com/photo-1550751827-4bd374c3f58b?w=800",
            listOf("Gral. Roberto Silva|CISO, TechDefend", "Analista Sarah Connor|Security Analyst, CyberDyne"),
            listOf("09:00 - Zero Trust Architecture", "11:00 - Ransomware Defense", "15:00 - Ethical Hacking Live")
        ),
        Event(
            "5", "Workshop: Android Compose Avanzado",
            "Taller intensivo para dominar Jetpack Compose de principio a fin. Crearemos interfaces dinámicas, animaciones complejas y arquitecturas modernas.",
            "2 Agosto 2025", "Online", true,
            "https://images.unsplash.com/photo-1607705703571-c5a8695f18f6?w=800",
            listOf("Ing. Pedro Pascal|Android Lead, Disney+", "Mtra. Gal Gadot|UI/UX Specialist"),
            listOf("10:00 - Custom Layouts", "12:00 - Advanced Animations", "15:00 - Performance Profiling")
        ),
        Event(
            "6", "Blockchain & Web3 Forum",
            "Explorando la descentralización y el futuro de internet. Un foro abierto sobre criptografía, DAOs y la economía de los protocolos abiertos.",
            "15 Agosto 2025", "Cancún, México", true,
            "https://images.unsplash.com/photo-1639762681485-074b7f938ba0?w=800",
            listOf("Vitalik Buterin|Co-founder Ethereum", "Dra. Alice Bob|Blockchain Researcher"),
            listOf("09:00 - The Merge Legacy", "11:00 - Smart Contracts Security", "14:00 - Layer 2 Solutions")
        ),
        Event(
            "7", "Data Science & Big Data Expo",
            "Convirtiendo datos en decisiones. Las mejores prácticas en ML, ingeniería de datos y visualización para impactar en el negocio real.",
            "10 Septiembre 2025", "Santiago, Chile", true,
            "https://images.unsplash.com/photo-1551288049-bbbda536639a?w=800",
            listOf("Dr. Data Scientist|Head of AI, DataFlow", "Ph.D. Maria Curie|Researcher, ScienceLab"),
            listOf("08:00 - Neural Networks Basics", "10:00 - ML Ops at Scale", "12:00 - Data Viz Workshop")
        ),
        Event(
            "8", "UX/UI Design Conference",
            "Diseñando para humanos. Una conferencia sobre accesibilidad, sistemas de diseño y cómo crear productos digitales que la gente ame usar.",
            "22 Septiembre 2025", "Lima, Perú", true,
            "https://images.unsplash.com/photo-1586717791821-3f44a563eb4c?w=800",
            listOf("Designer X|Principal Designer, Figma", "Jefe de Producto Z|Product Manager, Adobe"),
            listOf("09:00 - Accessibility First", "11:00 - Component Architecture", "15:00 - User Testing")
        ),
        Event(
            "9", "Mobile App Innovation Day",
            "Lo último en desarrollo multiplataforma. Flutter, React Native y KMP frente a frente con expertos de toda la región.",
            "5 Octubre 2025", "Buenos Aires, Argentina", false,
            "https://images.unsplash.com/photo-1512941937669-90a1b58e7e9c?w=800",
            listOf("Dev Apple|Swift Expert", "Dev Google|Android Expert"),
            listOf("10:00 - KMP for iOS", "13:00 - Flutter Performance", "16:00 - App Store Opt")
        ),
        Event(
            "10", "AI for Good Hackathon",
            "Usa tu talento para resolver problemas sociales reales. 48 horas de código intenso para crear soluciones con impacto positivo.",
            "15 - 17 Noviembre 2025", "Guadalajara, México", true,
            "https://images.unsplash.com/photo-1485827404703-89b55fcc595e?w=800",
            listOf("Mentor AI|AI Ethics Advisor", "Juez Social|Impact Specialist"),
            listOf("18:00 - Kickoff", "20:00 - Team Matching", "Next Day - Hacking begins")
        ),
        Event(
            "11", "Game Dev Con 2025",
            "El paraíso de los desarrolladores de videojuegos. Motores, arte 3D y diseño de niveles con profesionales de la industria AAA.",
            "20 Enero 2026", "Madrid, España", true,
            "https://images.unsplash.com/photo-1552824769-6d3380486c8d?w=800",
            listOf("Hideo Kojima|Game Director", "Dra. Unity|Game Engine Specialist"),
            listOf("09:00 - Unreal Engine 5.3", "12:00 - Sound Design", "15:00 - Level Design")
        ),
        Event(
            "12", "Fintech Latam Summit",
            "Revolucionando las finanzas en Latinoamérica. Pagos digitales, neobancos y regulación financiera en un mercado en constante cambio.",
            "5 Febrero 2026", "Panamá", true,
            "https://images.unsplash.com/photo-1551288049-bbbda536639a?w=800",
            listOf("CEO Banco Digital|Fintech Leader", "Experto Cripto|DeFi Specialist"),
            listOf("10:00 - Open Banking Laws", "13:00 - Digital Wallets UX", "16:00 - Crypto Regulation")
        ),
        Event(
            "13", "React Summit México",
            "Todo sobre el ecosistema de React, Next.js y el desarrollo frontend moderno. Optimización de rendimiento y mejores prácticas.",
            "12 Marzo 2026", "Online", true,
            "https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800",
            listOf("Dan Abramov|React Core Team", "Ing. Frontend|Vercel Expert"),
            listOf("10:00 - React Server Components", "12:00 - State Management", "15:00 - Edge Computing")
        ),
        Event(
            "14", "Agile Conference 2026",
            "Liderazgo y agilidad organizacional. Cómo transformar equipos tradicionales en unidades ágiles, autónomas y eficientes.",
            "25 Abril 2026", "Barcelona, España", true,
            "https://images.unsplash.com/photo-1531403009284-440f080d1e12?w=800",
            listOf("Scrum Master Pro|Agile Coach", "Agile Coach Latam|Transformation Expert"),
            listOf("09:00 - Scaled Agile Framework", "11:00 - Kanban Mastery", "14:00 - Leadership in Tech")
        ),
        Event(
            "15", "IoT World Expo",
            "El mundo conectado. Sensores, redes 5G y ciudades inteligentes. Descubre cómo el hardware y el software se unen para cambiarlo todo.",
            "10 Mayo 2026", "Guadalajara, México", true,
            "https://images.unsplash.com/photo-1518770660439-4636190af475?w=800",
            listOf("Ing. Robotín|IoT Hardware Engineer", "Dra. Antena|Connectivity Expert"),
            listOf("09:00 - 5G for IoT", "12:00 - Smart Home Standards", "15:00 - Industrial IoT")
        )
    )

    suspend fun toggleFavorite(eventId: String) {
        val current = eventDao.isFavorite(eventId)
        eventDao.updateFavoriteStatus(eventId, !current)
    }
}
