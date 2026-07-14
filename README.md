# UTNG Runner — Wear OS

¡Bienvenido al repositorio de **UTNG Runner**! Este proyecto es un juego estilo *endless runner* desarrollado nativamente para pantallas circulares de relojes inteligentes con **Wear OS 3.0+**, utilizando **Compose for Wear OS** y siguiendo los principios de **Arquitectura Limpia (Clean Architecture)**.

El personaje (un ingeniero) corre por el campus de la Universidad Tecnológica del Norte de Guanajuato (UTNG), esquivando obstáculos académicos (tareas, exámenes, bugs) y recolectando créditos (monedas).

---

## 🚀 Características principales
- **Compose for Wear OS**: UI reactiva diseñada específicamente para pantallas circulares.
- **Motor de Juego a 60 FPS**: Implementado mediante un bucle de juego basado en Corrutinas de Kotlin.
- **Entrada Rotatoria**: Soporte nativo para la corona física o bisel giratorio del reloj (girar hacia arriba para saltar, hacia abajo para deslizarse).
- **Sensor de Ritmo Cardíaco**: Lectura del sensor BPM en tiempo real usando **Google Health Services Client**.
- **Persistencia**: Registro del récord personal (High Score) usando **Jetpack DataStore Preferences**.
- **Eventos Hápticos (Haptics)**: Vibración táctil al saltar e impactar obstáculos.
- **Clean Architecture (3 Capas)**:
  - **Presentación (`presentation`)**: Vistas, Composables, renderizado en Canvas nativo y ViewModel.
  - **Dominio (`domain`)**: Entidades puras en Kotlin (física del juego, modelos) y casos de uso.
  - **Datos (`data`)**: Acceso a DataStore, sensor de ritmo cardíaco y repositorios.

---

## 🛠️ Stack Tecnológico
- **Lenguaje**: Kotlin 2.x
- **Min SDK**: 30 (Wear OS 3.0)
- **Target SDK**: 36 (Wear OS 4.0+)
- **Persistencia**: DataStore Preferences
- **Sensores**: Health Services API
- **Testing**: JUnit 4 & Coroutines Test

---

## 📁 Estructura de Capas
```text
app/src/main/java/mx/utng/utngrunner/
├── domain/
│   ├── model/
│   │   ├── GameState.kt
│   │   ├── Player.kt
│   │   ├── Obstacle.kt
│   │   └── Coin.kt
│   ├── repository/
│   │   └── ScoreRepository.kt
│   └── usecase/
│       ├── GetHighScoreUseCase.kt
│       └── SaveHighScoreUseCase.kt
├── data/
│   ├── datasource/
│   │   └── PreferencesDataSource.kt
│   ├── health/
│   │   └── HeartRateDataSource.kt
│   └── repository/
│       └── ScoreRepositoryImpl.kt
└── presentation/
    ├── game/
    │   ├── GameEngine.kt
    │   ├── GameViewModel.kt
    │   ├── GameViewModelFactory.kt
    │   ├── GameRenderer.kt
    │   └── GameScreen.kt
    ├── theme/
    │   └── Theme.kt
    └── GameActivity.kt
```

---

## 🧪 Pruebas Unitarias
El motor del juego (`GameEngine`) está diseñado con funciones puras, lo que permite realizar pruebas unitarias rápidas sin necesidad de un emulador o dispositivo físico. 

Para ejecutar los tests automatizados:
```powershell
./gradlew :app:test
```

---

## 📸 Capturas de pantalla
![Imagen de UTNG Runner](image.png)

![Jugando UTNG Runner](image-1.png)

![Estadísticas de UTNG Runner](image-2.png)
---

## 📄 Licencia
Este proyecto es desarrollado para fines académicos en la **Universidad Tecnológica del Norte de Guanajuato (UTNG)** - 2026.
