> Proyecto del curso — SAN MARK FOOD — UNMSM, VIII ciclo, 2026-II

## Descripción del proyecto

San Mark Food es un ecosistema de dos aplicaciones móviles independientes que conectan a los restaurantes cercanos a San Marcos con su público, sostenidas por un backend propio compartido:

- **App Comensal**: para estudiantes y público en general que buscan restaurantes, reservan mesa y hacen pedidos.
- **App Restaurante**: para que cada negocio gestione su propio perfil, menú, reservas y pedidos entrantes. También aloja, en una sección dedicada, el acceso del rol Administrador.

Ambas aplicaciones comparten la misma fuente de datos (Firebase + backend propio), de modo que una acción en una app se refleja en tiempo real en la otra: un pedido hecho desde la app del comensal aparece de inmediato en la app del restaurante correspondiente.

## Estructura del repositorio

El repo contiene **dos apps independientes y el backend** como carpetas hermanas (no un Gradle multi-módulo — cada app tiene su propio `build.gradle.kts` y se abre por separado en Android Studio):

```
SanMarkFood---Grupo-1/
├── app-comensal/       # Proyecto Android independiente — App Comensal
├── app-restaurante/    # Proyecto Android independiente — App Restaurante + sección Administrador
├── functions/          # Cloud Functions — backend propio (HU07, Sprint 2; aún no creado)
└── docs/               # Diseño, planificación y documentación técnica
```

El detalle de capas, las convenciones de código y qué carpetas existen hoy están en [`docs/arquitectura-proyecto.md`](docs/arquitectura-proyecto.md). **Léelo antes de crear tu primer paquete**, para que los tres escribamos la misma estructura.

## Diseño

Las pantallas de las dos apps ya están diseñadas y con sus decisiones de producto cerradas: 46 pantallas del comensal y 29 del restaurante, incluidos los estados de vacío, cargando, sin conexión, invitado y error. **Los prototipos y la guía de diseño los comparte el equipo por separado** — pídeselos a Jose antes de programar una pantalla, porque ahí están los estados que hay que implementar.

La paleta y la tipografía ya están implementadas en `ui/theme/` y `res/font/` de cada app (modo claro y oscuro). En las pantallas se usan **solo** vía `MaterialTheme.colorScheme` y `MaterialTheme.typography`.

## Equipo

Jose Chuque · Camila Bada · Rodrigo Puente

## Requisitos técnicos del curso (checklist)

Mínimos obligatorios según el sílabo. Se marcan conforme se implementan de verdad (el estado detallado por historia de usuario vive en Jira, no aquí):

- [x] Autenticación (Firebase Auth) — en las dos apps, con correo y con Google, y el rol administrador en la App Restaurante (HU01, HU05, HU23)
- [x] Mínimo 3 procesos de negocio — el proyecto cubre 6: gestión del restaurante, descubrimiento, pedidos, reservas, reseñas y moderación/administración
- [x] Uso de herramientas Firebase — Auth, Firestore, Storage, Cloud Messaging, Cloud Functions, App Check, AI Logic, Hosting y Test Lab (Robo y 8 pruebas de UI en un Pixel 5, HU17)
- [x] Material Design 3 con paleta de colores propia — tema con colores, tipografía y modo oscuro en las dos apps (`ui/theme/`), aplicado en todas las pantallas
- [x] Arquitectura MVVM + Clean Code (`data` / `domain` / `presentation` en cada app) — en las dos apps, con ViewModel + `StateFlow` y repositorios detrás de interfaces
- [x] Corrutinas + Retrofit — las Cloud Functions del equipo y Geocoding API, en las dos apps (HU07 a HU10)
- [x] WorkManager — en la App Comensal: el recordatorio de la reserva (HU10)
- [x] SQLite (Room) — en las dos apps: el borrador del menú del día (HU04) y el carrito del comensal (HU08)
- [x] Dashboards con Vico — el del restaurante (HU13: indicadores, pedidos por día o semana, platos más pedidos y evolución de la calificación) y el del administrador (HU26)
- [x] Mínimo 3 recursos del móvil — los 4: cámara (HU04, CameraX), GPS (HU06), biometría al pagar (HU08) y micrófono en el chatbot (HU11)
- [x] Mínimo 3 funcionalidades de IA — las 4, con Gemini: lectura de la pizarra y de la carta (HU04), chatbot con voz (HU11), resumen de reseñas (HU14) y alerta de reseñas negativas (HU15)
- [ ] Despliegue en Google Play Store (2 apps) — las dos en prueba cerrada (HU18); la prueba abierta exige 12 testers durante 14 días y el acceso a producción, que todavía no se cumplen

## Stack tecnológico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material Design 3
- **Arquitectura:** MVVM + Clean Architecture (`data` / `domain` / `presentation`)
- **Networking:** Retrofit + OkHttp + Corrutinas, para las Cloud Functions del equipo y Geocoding API
- **Persistencia local:** Room (SQLite)
- **Cámara:** CameraX
- **IA:** Gemini con Firebase AI Logic (Agent Platform Gemini API), protegido con App Check
- **Navegación:** Navigation Compose con rutas tipadas
- **Backend as a service:** Firebase (Auth, Firestore, Storage, Cloud Messaging, Cloud Functions, AI Logic y App Check), en el plan Blaze
- **Backend propio:** Cloud Functions de Firebase sobre la misma base Firestore (HU07); todos los datos viven en Firestore
- **Tareas en background:** WorkManager
- **Inyección de dependencias:** Hilt (con KSP)
- **Dashboards:** Vico

## Planificación (Jira)

Épicas, historias de usuario y sprints:

https://jlchuque.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?selectedIssue=SCRUM-6

## Cómo levantar el proyecto localmente

```bash
git clone https://github.com/JLCCAST/SanMarkFood---Grupo-1.git
cd SanMarkFood---Grupo-1
```

Este repo contiene **dos apps independientes**, así que se abren por separado (no la carpeta raíz):

- Para trabajar en la app de comensal: Android Studio → `File > Open` → seleccionar la carpeta `app-comensal/`.
- Para trabajar en la app de restaurante: otra ventana de Android Studio → `File > Open` → seleccionar la carpeta `app-restaurante/`.

Antes de compilar, pide al equipo el `google-services.json` correspondiente (nunca se sube al repo, ya está en `.gitignore`) y colócalo en:

```
app-comensal/app/google-services.json
app-restaurante/app/google-services.json
```

Luego Sync Gradle y ejecutar.

## Convenciones

Ver [`CONTRIBUTING.md`](CONTRIBUTING.md) para estrategia de ramas, formato de commits y flujo de Pull Requests.
