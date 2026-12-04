# PokéTrainer

Aplicación Android nativa en Kotlin con Jetpack Compose, Material 3, Navigation 3, MVVM, Retrofit y StateFlow. Consume la API de entrenadores Pokémon.

## Requisitos

- Android Studio estable con Android SDK 37.1.
- JDK configurado por Gradle.
- Android 8.0 o superior (minSdk 26).

## Configuración del servidor

La URL base vive en `app/build.gradle.kts`, como `BuildConfig.BASE_URL`, en los bloques `debug` y `release`. El valor actual es `https://pokeapi.uttics.com/api/`. Para Laravel local usa `http://10.0.2.2:8000/api/` en debug.

## Compilar e instalar

```bash
./gradlew :app:assembleDebug
```

El APK debug queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Funciones

- Inicio de sesión, registro y sesión persistente.
- Equipo Pokémon: listar, capturar, detalle, editar y liberar.
- Explorar entrenadores, consultar sus equipos y editar el perfil.
- Cierre de sesión remoto y eliminación de cuenta.

## Capturas y video

La práctica solicita capturas de las diez pantallas y un video de 3–5 minutos que recorra los 16 casos. Este entorno no tiene un dispositivo o emulador ADB funcional, así que esos archivos deben agregarse desde Android Studio antes de entregar:

1. Splash
2. Iniciar sesión
3. Registro
4. Mi equipo
5. Capturar Pokémon
6. Detalle de Pokémon
7. Editar Pokémon
8. Entrenadores
9. Detalle de entrenador
10. Mi perfil

