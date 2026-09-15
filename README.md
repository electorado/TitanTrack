# TitanTrack App
### Sistema Móvil de Registro y Seguimiento de Rendimiento Deportivo
**CorGon CyberSolutions** · Área de Desarrollo de Software  
*Proyecto formativo FCT — Desarrollo de Aplicaciones Multiplataforma (DAM)*

---

## 1. Descripción del Proyecto
TitanTrack es un aplicativo móvil nativo para plataforma Android orientado a la gestión de planes de entrenamiento, registro métrico de cargas y monitorización de volumen de trabajo físico.

El desarrollo se fundamenta en una arquitectura por capas desacoplada, priorizando la mantenibilidad, la escalabilidad modular y el cumplimiento estricto de las directrices técnicas y de control de versiones de CorGon CyberSolutions.

---

## 2. Especificaciones Técnicas y Entorno
- **Lenguaje de Programación:** Java (JDK 17)
- **Plataforma:** Android SDK
- **Compile / Target SDK:** API 34 (Android 14.0)
- **Minimum SDK:** API 26 (Android 8.0 Oreo)
- **Sistema de Compilación:** Gradle
- **Entorno de Desarrollo:** Android Studio (Linux Mint / Cinnamon)
- **Perfil de Ejecución Base:** AVD Pixel 4 (x86_64, API 34, Hardware GLES 2.0)

---

## 3. Arquitectura del Software
La solución implementa una estructura de paquetes bajo el espacio de nombres `com.titantrack`, aplicando el principio de responsabilidad única (SRP):

```text
com.titantrack
├── activities      Controladores de vista y gestión del ciclo de vida de la UI
├── models          Entidades de dominio, serialización y lógica de datos
├── adapters        Enlace de datos para componentes de presentación (RecyclerView)
└── [utils]         Utilidades transversales y funciones auxiliares (ampliación)# TitanTrack
