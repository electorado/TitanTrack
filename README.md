# TitanTrack Fitness Solutions

Aplicación nativa Android (Java) desarrollada bajo arquitectura **MVVM** con persistencia local cifrada, sincronización REST y suite de pruebas automatizadas.

## Arquitectura y Tecnologías
- **Patrón Arquitectónico:** Model-View-ViewModel (`view`, `viewmodel`, `repository`, `models`, `database`, `network`).
- **Persistencia:** Room (SQLite) + `EncryptedSharedPreferences` respaldado por Android Keystore (`AES256-GCM`).
- **Red y Multimedia:** Retrofit 2.11.0, OkHttp Logging Interceptor, Gson y Glide 4.16.0.
- **Notificaciones:** `NotificationManager` con canal dedicado (`titantrack_training_reminders`).
- **Testing (QA):** JUnit 4 (lógica de volumen) y Espresso (flujo de autenticación).

## Compilación Release
```bash
./gradlew clean assembleRelease
```
El binario firmado se genera en `app/build/outputs/apk/release/app-release.apk`.
