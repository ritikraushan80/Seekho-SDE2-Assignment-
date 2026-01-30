# Seekho Anime

Android app that uses the [Jikan API](https://jikan.moe/) to fetch and display anime series, with details, trailers, pagination, and offline support.

## Features Implemented

### Core

- **Anime List (Home)**  
  - Fetches top anime from Jikan `top/anime` with server-side pagination, e.g.  
    `https://api.jikan.moe/v4/top/anime?page=1&limit=10`  
  - Shows: Title, Number of Episodes, **MAL Score**, Poster Image  
  - Infinite scroll (loads next pages as you scroll near the end of the list)  
  - Pull-to-refresh on the list  
  - Offline banner when there is no internet; shows cached list if available  

- **Anime Detail**  
  - Opens on item click, arguments passed via **Navigation SafeArgs** (`animeId`, `title`)  
  - **Trailer**: WebView plays YouTube trailer (`embed_url`) when available; otherwise poster image  
  - **Title**, **Synopsis** (expandable), **Genres**, **Main Cast** (character + voice actor)  
  - **Episodes**, **MAL Score**, **Content Rating**  
  - **Broadcast** info when available  
  - If offline and no cached detail exists, hides content under the toolbar and shows an offline message  

### Bonus

- **Room database**  
  - Caches **top anime list**, **anime details**, and **characters (Main Cast)** per anime  
  - Offline:  
    - Home: shows last cached list when no network  
    - Details: shows cached detail and characters if they were loaded at least once online  
  - Online: fetches from API and overwrites cache on every successful call  

- **Offline & sync**  
  - Works without internet using cached data  
  - Offline banner when network is unavailable on Home  
  - Syncs automatically when back online via the next list/detail request  

### Error handling

- **API**: Errors mapped to user-friendly messages and toasts  
- **DB**: Reads from cache on API/network failure  
- **Network**: Connectivity monitored (via a connectivity monitor); Home and Details react to offline state with banners/messages  

### Architecture & libraries

- **Clean Architecture + MVVM**  
  - Data:  
    - Remote: `ApiService` (Retrofit) + `NetworkModule` (base URL `https://api.jikan.moe/v4/`)  
    - Local: Room (`AnimeCacheEntity`, `AnimeDao`, `AppDatabase`, `AnimeLocalDataSource`)  
    - Repository: `AnimeRepositoryImpl` implements `AnimeDataRepository` and coordinates remote/local + offline logic  
  - Presentation: `AnimeViewModel` (paging + offline handling), `HomeFragment`, `AnimeSeriesDetailsFragment`, adapters  
- **Retrofit 2.9** – API calls with Kotlin coroutines (no RxJava)  
- **Coil** – Image loading into `ImageView` for posters and banners  
- **Room** – Local DB for list, details, and characters  
- **LiveData** – UI state (network + data)  
- **Hilt** – DI (`AppModule` for repository, DB, data sources, connectivity monitor)  
- **Navigation + SafeArgs** – Type-safe navigation args (e.g. `animeId`, `title`)  

### Design constraint

- **Image fallback**  
  - `UiConfig.SHOW_IMAGES` in `core/constants/StringConstants.kt`  
  - If set to `false` (e.g. legal change), poster/profile images are not loaded; placeholders keep layout intact  

### UX

- Offline banner when offline on Home  
- Pull-to-refresh on the list  
- Endless scroll pagination  
- Loading and error states  
- Expandable synopsis on details  
- Back press: “Press back again to exit” on Home  

---

## Assumptions

1. **Jikan v4** base URL: `https://api.jikan.moe/v4/`  
2. **Top anime** pagination: `page` and `limit` are used as per Jikan docs; the `Pagination` model maps `pagination` fields (`current_page`, `has_next_page`, `items`).  
3. **Main Cast** data comes from `/anime/{id}/characters` (character name + first voice actor and language).  
4. **Cache key**:  
   - Top list = single key (`"top_list"`) storing the last loaded page (not all pages).  
   - Details = per `malId`.  
   - Characters = per animeId (`"characters_{id}"`).  
   No TTL; cache is overwritten on successful fetch.  
5. **Trailer** played in WebView via `embed_url`; no native YouTube SDK.  
6. **SHOW_IMAGES** is a single app-wide flag; no per-screen toggle.  

---

## Known Limitations

1. **Characters**: only available offline for anime whose characters were loaded at least once online.  
2. **Pagination caching**: only the most recently loaded page is cached for the list; previous pages are not persisted separately.  
3. **Rate limiting**: Jikan allows 3 req/s and 60 req/min; there is no explicit throttling beyond natural user interaction.  
4. **WebView** for trailer depends on device WebView and may behave differently on older OS versions.  
5. **No search**; only a paginated top anime list is implemented.  
6. **No unit/UI tests** currently in this repo.  

 
---

## Project structure (high level)

```
app/src/main/java/com/seekho/anime/
├── core/                # BaseFragment, StringConstants, UiConfig (no SharedPref; Navigation args only)
├── data/local/          # Room DB, entities, DAO, local data source
├── di/                  # Hilt modules
├── model/               # API/UI models, NetworkState, ApiResult
├── network/             # ApiService, NetworkModule, ConnectivityMonitor
├── repository/          # AnimeDataRepository, AnimeRepositoryImpl
├── ui/                  # Fragments, adapters, Activity
└── viewmodel/           # AnimeViewModel
```

---

## API

- Top anime (paginated): `GET https://api.jikan.moe/v4/top/anime?page={page}&limit={limit}`  
- Anime by id: `GET https://api.jikan.moe/v4/anime/{id}`  
- Characters by anime: `GET https://api.jikan.moe/v4/anime/{id}/characters`  

