# MVAC 🏃 — Seguimiento de actividad física con gamificación

Aplicación **Android nativa (Java)** para registrar actividades al aire libre con GPS en
tiempo real, desarrollada como **Trabajo de Fin de Grado (TFG)**.

> ⚖️ Código publicado solo como portfolio. Ver [LICENSE.txt](LICENSE.txt).

## ✨ Funcionalidades

- **Tracking GPS en tiempo real** sobre Google Maps: ruta, distancia, ritmo y desnivel
  (altitud vía Google Elevation API), con servicio en primer plano para seguir
  registrando con la pantalla apagada.
- **Historial de actividades** con detalle de cada sesión y mapa de la ruta.
- **Gamificación**: misiones/retos que otorgan recompensas y **tienda** donde canjearlas.
- **"Wrapped" anual**: resumen de estadísticas del año al estilo Spotify Wrapped.
- **Perfil de usuario** editable y sistema de **notificaciones** programadas.
- **Panel de administración** con gestión de usuarios y estadísticas globales.
- Persistencia local con **SQLite**.

## 🛠️ Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 11 |
| UI | Android SDK (min 26 / target 36), Material Design, ViewPager2, RecyclerView |
| Mapas y ubicación | Google Maps SDK, Play Services Location, Elevation API |
| Tareas en segundo plano | Foreground Service, WorkManager, AlarmManager |
| Base de datos | SQLite (SQLiteOpenHelper) |
| Build | Gradle (Kotlin DSL) |

## 🚀 Cómo ejecutarlo

1. Clona el repositorio y ábrelo con **Android Studio**.
2. Crea una clave de **Google Maps** (con Maps SDK for Android y Elevation API
   habilitadas) en [Google Cloud Console](https://console.cloud.google.com/).
3. Añade la clave a tu `local.properties` (no se sube a git):
   ```properties
   MAPS_API_KEY=tu_clave_aqui
   ```
4. Ejecuta en un emulador o dispositivo con Android 8.0+ (API 26).

## 👤 Autor

**Fernando López-Picazo Torres** — flopezpicazotorres@gmail.com
