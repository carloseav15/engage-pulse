# Documentación completa (explicación sencilla)
Esta sección explica el proyecto como si estuvieras empezando: qué hace cada parte, cómo fluye la información y qué tecnologías se usan.

## 1) Idea general
EngagePulse es una app Android que muestra un feed de contenido, permite marcar favoritos, funciona offline y tiene un experimento A/B para el botón de favoritos. También registra eventos de analítica en Logcat.

## 2) Arquitectura en pocas palabras (capas)
La app sigue un patrón MVVM con repositorios:
- **UI (Compose)**: muestra pantallas y componentes.
- **ViewModel**: maneja estado y orquesta acciones.
- **Repository**: decide de dónde vienen los datos (red, base de datos).
- **Data sources**: Retrofit para red, Room para base local.

Flujo típico:
UI → ViewModel → Repository → (Room + Retrofit) → Repository → ViewModel → UI.

## 3) Flujo de datos principal (feed)
1. La UI (Home) pide el feed al ViewModel.
2. El ViewModel usa el repositorio para observar datos paginados.
3. El repositorio usa **Paging 3** con **RemoteMediator**:
   - Carga de red con Retrofit.
   - Guarda en Room.
   - La UI lee siempre desde Room (offline‑first).
4. Si no hay internet, se muestran datos cacheados y un banner de “Offline mode”.

## 4) Tecnologías usadas (y para qué sirven)
- **Kotlin**: lenguaje principal.
- **Jetpack Compose + Material 3**: UI declarativa.
- **Navigation Compose**: navegación entre pantallas.
- **ViewModel + StateFlow**: manejo de estado.
- **Paging 3**: listas grandes paginadas.
- **Room**: base de datos local.
- **Retrofit + OkHttp + Moshi**: red + JSON.
- **The Guardian Open Platform**: fuente real de noticias (requiere API key).
- **DataStore**: preferencias (experimento A/B y contenido reciente).
- **Hilt**: DI básico; en esta app se usa sobre todo un Service Locator.
- **Coil**: carga de imágenes.

## 5) Mapa de carpetas (lo más importante)
- `app/src/main/java/com/example/engagepulse/`
  - `ui/` → pantallas y componentes de UI.
  - `ui/state/` → ViewModels y estados.
  - `ui/navigation/` → rutas y navegación.
  - `data/` → red, base local, repositorios.
  - `domain/` → modelos y contrato del repositorio.
  - `analytics/` → tracker simple de eventos.
  - `di/` → Service Locator y módulo Hilt.

## 6) Pantallas principales
- **Home** (`ui/screens/HomeScreen.kt`):
  - Feed paginado con “cards”.
  - Banner offline si no hay internet.
  - Botón de favoritos con experimento A/B (Save vs Like).
  - Chips “Latest/Trending/Saved” (por ahora sin lógica).
- **Favorites** (`ui/screens/FavoritesScreen.kt`):
  - Lista de favoritos (Room).
  - Si no hay favoritos, muestra un estado vacío.
- **Detail** (`ui/screens/DetailScreen.kt`):
  - Muestra detalle de un item.
  - Permite Favorite, Share y Open link.

## 7) Componentes de UI reutilizables
- **FeedCard** (`ui/components/FeedCards.kt`): tarjeta principal del feed.
- **SponsoredCard**: tarjeta de anuncio (placeholder).
- **FeedSkeletonCard**: skeleton mientras carga.
- **AsyncImageCard** (`ui/components/AsyncImageCard.kt`): imagen con Coil.

## 8) Capa de datos (red + base local)
**Red**
- API: `GuardianApi` en `data/remote/EngagePulseApi.kt`.
- Endpoints: `/search` y `/{id}` (The Guardian Open Platform).
- Mapeos: `GuardianContent` → `ContentItem` / `ContentEntity`.
  - `publishedAt` usa la fecha real del artículo.
  - Imágenes vienen de `thumbnail` o un fallback si no existe.

**Base local (Room)**
- DB: `ContentDatabase` (`data/local/ContentDatabase.kt`).
- Entidades:
  - `ContentEntity` (tabla `content_items`).
  - `RemoteKeys` (tabla `remote_keys`).
- DAO:
  - `ContentDao` → leer, insertar y favoritos.
  - `RemoteKeysDao` → llaves para Paging.

## 9) Repositorios
- **`CachedContentRepository`** (principal):
  - Combina Room + RemoteMediator.
  - Refresh inicial descarga y cachea.
  - `observeFeed()` lee desde Room.
- **`RemoteContentRepository`**:
  - Solo red (no cache).
  - No se usa por defecto.
- **`FakeContentRepository`**:
  - Datos en memoria para pruebas/demo.

## 10) Experimento A/B (Save vs Like)
- `ExperimentManager` (`data/experiment/ExperimentManager.kt`)
  - Guarda un `userId` y asigna variante A/B por hash.
  - Se guarda en DataStore.
  - En UI cambia el texto del botón de favoritos.

## 11) Retención: “Continuar leyendo”
- `RecentContentManager` (`data/retention/RecentContentManager.kt`)
  - Guarda el último artículo abierto.
  - En Home aparece un chip “Continue: …”.

## 12) Analytics
- `AnalyticsTracker` (`analytics/AnalyticsTracker.kt`) define la interfaz.
- `LogcatAnalyticsTracker` escribe eventos en Logcat.
- Eventos que se registran: `feed_loaded`, `content_opened`, `favorite_toggled`, `share_clicked`, `experiment_assigned`.

## 13) Navegación
- `EngagePulseNavGraph` y `EngagePulseDestinations` en `ui/navigation/`.
- Rutas: `home`, `favorites`, `detail/{itemId}`.

## 14) Inyección de dependencias
- La app usa **Hilt** en `MainActivity` y `EngagePulseApplication`.
- En la práctica, los ViewModels usan `ServiceLocator` para resolver dependencias.
- `AppModule` existe para Hilt pero no está conectado al flujo principal.

## 15) Qué está pendiente o es “placeholder”
- `ToggleFavoriteUseCase` está vacío (no se usa aún).
- Algunos chips y search son visuales (sin lógica).
- `RemoteContentRepository` y `FakeContentRepository` son alternativas opcionales.

## 16) ¿Dónde empiezo si quiero entender el flujo?
1. `MainActivity.kt` → entra a Compose y llama a `EngagePulseApp`.
2. `EngagePulseApp.kt` → crea navegación y el layout general.
3. `HomeScreen.kt` → ViewModel + feed + UI.
4. `CachedContentRepository.kt` → cómo llega la data.
5. `ContentRemoteMediator.kt` → sincronización red → Room.
