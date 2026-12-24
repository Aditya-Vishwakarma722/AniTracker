<div align="center">

```text
   _____         .__ ___________                     __                 
  /  _  \   ____ |__|__    ___/___________    ____ |  | __ ___________ 
 /  /_\  \ /    \|  | |    |  \_  __ \__  \ _/ ___\|  |/ // __ \_  __ \
/    |    \   |  \  | |    |   |  | \// __ \\  \___|    <\  ___/|  | \/
\____|__  /___|  /__| |____|   |__|  (____  /\___  >__|_ \\___  >__|   
        \/     \/                         \/     \/     \/    \/       
```

### 🎬 Personal Media Discovery & Watchlist Engine

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 4.1.1" />
  <img src="https://img.shields.io/badge/MongoDB-Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white" alt="MongoDB Atlas" />
  <img src="https://img.shields.io/badge/JWT-Security-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT Security" />
  <img src="https://img.shields.io/badge/OpenAPI-Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black" alt="Swagger OpenAPI" />
</p>

</div>

---

## 💡 What Is AniTracker?

**AniTracker** is a multi-user backend API for discovering media (**Anime, Movies, TV Shows, Cartoons**), checking where to watch them on external platforms, organizing a personal library, tracking episode/season progress, and getting genre-based recommendations.

> **Scope:** AniTracker is a **metadata catalog and tracking engine**—it does **not** host or stream video. It also intentionally has **no rating feature**.

---

## 🗄️ Multi-User Data Model

Shared catalog info is separated from each user's personal tracking:

```text
  User (users)                 UserMedia (user_media)            Media (media)
  ────────────                 ──────────────────────            ─────────────
  • id                         • id                              • id
  • username (unique)          • userId  (unique pair)           • name (indexed)
  • email (unique)             • mediaId (unique pair)           • alternativeTitles
  • passwordHash (BCrypt)      • status (MediaStatus)            • description
  • preferredGenres            • episodesWatched                 • type (MediaType, indexed)
  • createdAt                  • seasonsWatched                  • genres (indexed)
                                                                 • releaseDate / releaseYear
                                                                 • totalEpisodes / totalSeasons
                                                                 • runtimeMinutes
                                                                 • watchPlatforms (name + url)
```

- **Media types (`MediaType`):** `ANIME`, `MOVIE`, `TV_SHOW`, `CARTOON`
- **Watch statuses (`MediaStatus`):** `PLANNED`, `IN_PROGRESS`, `COMPLETED`, `ON_HOLD`, `DROPPED`

---

## 🌐 API Endpoints

Interactive docs are available when running at **`http://localhost:8080/swagger-ui.html`** (OpenAPI JSON at `/v3/api-docs`).

### Auth (Public)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Create an account (`201 Created`) and return a JWT |
| `POST` | `/api/auth/login` | Sign in (`200 OK`) and return a JWT |

### Shared Media Catalog
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/media` | Public | List/search catalog (`?search=&type=&genre=&releaseYear=&platform=&page=&size=`) |
| `GET` | `/api/media/{id}` | Public | Get a single catalog title by ID |
| `POST` | `/api/media` | Bearer JWT | Add a new media title |
| `PUT` | `/api/media/{id}` | Bearer JWT | Update an existing media title |
| `DELETE` | `/api/media/{id}` | Bearer JWT | Delete a title and clean up matching `UserMedia` entries |

### Personal Library (Authenticated — scoped to logged-in user)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/library` | Add a catalog title to your library (`409` on duplicate) |
| `GET` | `/api/library` | List your library (optional `?type=&status=` filters) |
| `PUT` | `/api/library/{id}` | Update status, `episodesWatched`, and `seasonsWatched` |
| `DELETE` | `/api/library/{id}` | Remove an entry from your library |

### Profile & Recommendations (Authenticated)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/profile` | View your account profile (never exposes `passwordHash`) |
| `PUT` | `/api/profile` | Update `username` and `preferredGenres` |
| `GET` | `/api/profile/summary` | View `totalEntries`, `totalEpisodesWatched`, `countsByType`, and `countsByStatus` |
| `GET` | `/api/recommendations` | Get unwatched titles ranked by genre overlap (`?limit=10`) |

### Error Status Codes
- `400 Bad Request` — validation error, invalid enum, malformed JSON, or progress exceeding catalog totals
- `401 Unauthorized` — missing/invalid JWT or bad login credentials
- `404 Not Found` — resource does not exist (or belongs to another user)
- `409 Conflict` — duplicate email, username, or library entry

---

## ⚡ Quick Start

Copy `.env.example` values into your environment variables (**never commit real secrets**):

**Windows (PowerShell):**
```powershell
$env:MONGODB_URI="mongodb+srv://<user>:<password>@<cluster>.mongodb.net/anitracker"
$env:MONGODB_TEST_URI="mongodb+srv://<user>:<password>@<cluster>.mongodb.net/anitracker_test"
$env:JWT_SECRET="replace-with-a-strong-random-secret-at-least-32-chars"
# Optional:
$env:JWT_EXPIRATION_MS="86400000"
$env:CORS_ALLOWED_ORIGINS="http://localhost:3000,http://localhost:5173"
```

**Run locally:**
```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

**Run with Docker:**
```bash
docker build -t anitracker-backend .
docker run -p 8080:8080 \
  -e MONGODB_URI="..." \
  -e JWT_SECRET="..." \
  anitracker-backend
```

---

## 🧪 Running Tests

```bash
# All unit & controller tests (no database required)
mvnw.cmd test "-Dtest=*ServiceTest,*ControllerTest,JwtServiceTest,GlobalExceptionHandlerTest"

# Full test suite (requires MONGODB_TEST_URI)
mvnw.cmd test
```

---

## 📂 Project Structure

```text
src/main/java/com/codersHub/AniTracker/
├── AniTrackerApplication.java
├── config/       OpenApiConfig
├── controller/   AuthController, MediaController, LibraryController, UserController, RecommendationController
├── dto/          Auth, Media, Library, and Profile request/response DTOs
├── entity/       Media, WatchPlatform, MediaType, MediaStatus, User, UserMedia
├── exception/    GlobalExceptionHandler, ErrorResponse, ResourceNotFoundException, DuplicateResourceException, UnauthorizedException
├── mapper/       MediaMapper, LibraryMapper
├── repository/   MediaRepository, UserRepository, UserMediaRepository
├── security/     SecurityConfig, JwtAuthFilter, JwtService
└── service/      AuthService, MediaService, LibraryService, UserService, RecommendationService
```

---

## 🗺️ Status & Future Ideas

- [x] Shared `Media` catalog CRUD with rich metadata & watch platform links
- [x] Multi-user split (`User` → `UserMedia` → `Media`)
- [x] Spring Security + JWT auth (BCrypt, register/login)
- [x] Personal library tracking & progress validation
- [x] Profile editing & watch stats (`totalEpisodesWatched`, counts by type/status)
- [x] Media discovery search, filters, pagination & MongoDB indexes
- [x] Genre-based recommendations (no ratings)
- [x] CORS config, cascade cleanup on media delete, Swagger UI, Dockerfile
- [ ] External media metadata API integration (auto-fill catalog)
- [ ] Caching layer & frontend client
