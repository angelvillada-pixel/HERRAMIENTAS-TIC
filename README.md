# 🎵 Sonitcion — Deezer Music Explorer (`web-design-sonitcion`)

Aplicación Android nativa desarrollada en **Kotlin** con **Jetpack Compose** y **Android Studio**, diseñada bajo la arquitectura MVVM (Model-View-ViewModel) para el consumo en tiempo real de la **Deezer API**.

---

## 🚀 Elevator Pitch

**Sonitcion** es una plataforma móvil moderna e intuitiva para descubrir, explorar y reproducir música. Conectada a la API REST de Deezer, permite a los usuarios buscar canciones, explorar géneros musicales, acceder a detalles completos de tracks/álbumes/artistas y escuchar muestras de audio de 30 segundos en alta calidad.

---

## 🛠️ Stack Tecnológico

- **Lenguaje:** Kotlin 2.2.10
- **IDE:** Android Studio (Ladybug / 2026.1+)
- **UI Toolkit:** Jetpack Compose con Material Design 3 (Material3)
- **Arquitectura:** MVVM (Model-View-ViewModel) + StateFlow & Coroutines
- **Cliente HTTP & REST:** Retrofit 2.11.0 + Gson Converter + OkHttp Logging Interceptor
- **Carga Asíncrona de Imágenes:** Coil 2.7.0 for Compose
- **Navegación:** Navigation Compose 2.8.8
- **Construcción:** Gradle 9.4 + Kotlin DSL (`build.gradle.kts`)

---

## 📱 Flujo de Usuario y Endpoints Exactos de Deezer API

```
+-----------------------------------+       Seleccionar Track       +-----------------------------------+
|    Vista 1: Búsqueda y Exploración| ----------------------------> |    Vista 2: Detalle y Reproductor |
|   - GET /search?q={query}         |                               |   - GET /track/{id}               |
|   - GET /genre                    | <---------------------------- |   - GET /album/{id}               |
|   - GET /chart                    |       Regresar a Búsqueda     |   - GET /artist/{id}              |
+-----------------------------------+                               +-----------------------------------+
```

### Endpoints Deezer API Consumidos:
1. **Vista 1 (Búsqueda y Exploración):**
   - `GET https://api.deezer.com/search?q={query}`: Búsqueda dinámica de canciones, artistas y álbumes.
   - `GET https://api.deezer.com/genre`: Consulta del catálogo de géneros musicales populares.
   - `GET https://api.deezer.com/chart`: Obtención de las canciones en tendencia global.
2. **Vista 2 (Detalle de Canción & Reproductor):**
   - `GET https://api.deezer.com/track/{id}`: Detalles completos del track (título, duración, rank y URL de preview de audio de 30s).
   - `GET https://api.deezer.com/album/{id}`: Información del álbum (título, carátula `cover_medium`, fecha de lanzamiento).
   - `GET https://api.deezer.com/artist/{id}`: Datos del artista (nombre, foto `picture_medium`, número de fans).

---

## 📊 Diagrama Entidad-Relación (Mermaid `erDiagram`)

Las 4 entidades musicales del modelo Deezer son: **GENRE**, **ARTIST**, **ALBUM** y **TRACK**.

```mermaid
erDiagram
    GENRE {
        bigint id PK
        string name
        string picture
        string picture_medium
    }

    ARTIST {
        bigint id PK
        string name
        string link
        string picture
        string picture_medium
        int nb_album
        int nb_fan
    }

    ALBUM {
        bigint id PK
        string title
        string cover
        string cover_medium
        string release_date
        bigint genre_id FK
        bigint artist_id FK
    }

    TRACK {
        bigint id PK
        string title
        int duration
        string preview
        int rank
        bigint artist_id FK
        bigint album_id FK
    }

    GENRE ||--o{ ALBUM : "categoriza"
    ARTIST ||--o{ ALBUM : "publica"
    ARTIST ||--o{ TRACK : "interpreta"
    ALBUM ||--|{ TRACK : "contiene"
```

---

## 🏗️ Diagrama de Arquitectura (Mermaid `flowchart`)

```mermaid
flowchart TD
    subgraph UI_Layer["Capa de UI (Jetpack Compose + Material3)"]
        V1["Vista 1: Búsqueda y Exploración"]
        V2["Vista 2: Detalle y Reproductor Audio"]
    end

    subgraph State_Layer["Capa de Presentación / ViewModel"]
        VM["MusicViewModel (StateFlow & Coroutines)"]
    end

    subgraph Data_Layer["Capa de Datos / Repositorio"]
        REPO["DeezerRepository"]
        RETROFIT["RetrofitClient & DeezerApiService"]
    end

    subgraph External_Services["Servicio Externo API"]
        DEEZER["Deezer API (https://api.deezer.com)"]
    end

    V1 <--> VM
    V2 <--> VM

    VM <--> REPO

    REPO <--> RETROFIT
    RETROFIT <--> DEEZER
```

---

## 🔄 GitHub Flow y Organización del Repositorio

El proyecto se gestiona de forma estricta bajo la metodología **GitHub Flow** en el repositorio público:
`https://github.com/usuario/web-design-sonitcion`

### Estrategia de Ramas:
1. `main`: Rama principal estable.
2. `feature/deezer-api-integration`: Desarrollo de los modelos DTOs, Retrofit Client y consumo de endpoints de Deezer.
3. `docs/readme-diagrams`: Elaboración de la documentación, diagramas Mermaid y entregables.

---

## 🖼️ Capturas y Medios del Proyecto

### 1. Capturas de la Aplicación en Ejecución
- **Captura App Vista 1 (Búsqueda):** `![App Vista 1](docs/screenshots/app_vista1.png)`
- **Captura App Vista 2 (Reproductor/Detalle):** `![App Vista 2](docs/screenshots/app_vista2.png)`

### 2. Video de Presentación
- **Enlace al Video (Máximo 5 minutos):** [Ver Video de Presentación en YouTube / Drive](https://youtube.com/watch?v=ejemplo_sonitcion)

---

## ⚡ Instrucciones de Compilación y Ejecución

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/usuario/web-design-sonitcion.git
   cd web-design-sonitcion
   ```
2. **Abrir en Android Studio:**
   Seleccionar *Open Project* y abrir la carpeta raíz del proyecto.
3. **Sincronizar Gradle:**
   Verificar conexión a Internet para la descarga de dependencias.
4. **Ejecutar la app:**
   Seleccionar un dispositivo o emulador Android (API 24+) y presionar `Shift + F10`.
