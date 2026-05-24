# Personal Memory Assistant AI

Personal Memory Assistant AI is a production-style full-stack application that combines secure personal memory storage with AI-assisted natural-language retrieval. It is designed as a fresher-level portfolio project that still follows real product architecture: layered Spring Boot backend, JWT auth, MySQL persistence through Spring Data JPA, React dashboard, OpenAI-backed search with fallback mode, rate limiting, pagination, and API documentation.

## Tech Stack

- Frontend: React, Vite, Tailwind CSS, Axios, React Router
- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA, Spring Validation
- Database: MySQL
- Authentication: JWT + BCrypt
- AI Layer: OpenAI Responses API with graceful mock-style fallback when `OPENAI_API_KEY` is missing

## Folder Structure

```text
PersonalMemoryAssistantAI/
├── backend/
│   ├── src/main/java/com/pmaai/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── util/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── schema.sql
│   └── pom.xml
├── frontend/
│   ├── src/components/
│   ├── src/context/
│   ├── src/pages/
│   ├── src/services/
│   └── package.json
└── docs/
    └── api-endpoints.md
```

## Features

- User registration and login with BCrypt password hashing
- JWT-based stateless authentication
- Memory CRUD with ownership enforcement
- Paginated timeline view
- Tag-based filtering
- Keyword search using Spring Data JPA
- AI-enhanced search that combines memory retrieval and response generation
- Search history tracking
- In-memory rate limiting for AI endpoints
- Global exception handling
- Swagger/OpenAPI documentation
- Environment-based configuration with no hardcoded secrets

## Backend Setup

1. Create a MySQL database:

```sql
CREATE DATABASE personal_memory_assistant;
```

2. Copy `backend/.env.example` values into your environment or IDE run configuration.

3. Run the backend from the `backend` folder. Maven is not on the default PATH in this environment, so this machine can use:

```powershell
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.1\plugins\maven\lib\maven3\bin\mvn.cmd' spring-boot:run
```

4. Backend URLs:

- API: `http://localhost:8081/api/v1`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`

## Frontend Setup

1. From `frontend`, install dependencies:

```powershell
npm.cmd install
```

2. Create `.env` with:

```env
VITE_API_BASE_URL=http://localhost:8081/api/v1
```

3. Start the frontend:

```powershell
npm.cmd run dev
```

4. Open `http://localhost:3000`.

## AI Integration

The backend uses an `AIService` that:

- Collects relevant memories through keyword search and recent-memory fallback
- Sends the user query plus contextual memories to the OpenAI Responses API
- Falls back to a grounded summary if the API key is unavailable or the request fails
- Stores every AI interaction in `search_history`

If `OPENAI_API_KEY` is empty, the product still works in deterministic fallback mode.

## Database Schema

Primary tables:

- `users(id, name, email, password)`
- `memories(id, user_id, title, content, tags, created_at)`
- `search_history(id, user_id, query, ai_response, created_at)`

Schema SQL is available in [backend/src/main/resources/schema.sql](/C:/Users/shak5/OneDrive/Attachments/Desktop/Projects/PersonalMemoryAssistantAI/backend/src/main/resources/schema.sql).

## Sample Resume Talking Points

- Built a secure full-stack memory intelligence platform using Spring Boot, React, MySQL, JWT, and OpenAI.
- Implemented hybrid retrieval by combining structured JPA search with contextual AI summarization.
- Added pagination, rate limiting, search history, DTO-based APIs, and centralized exception handling for production readiness.
- Designed a dashboard UX with timeline-based memory browsing and conversational AI recall.

## Notes

- This repository is production-structured, but local execution still depends on installed MySQL, Maven dependency resolution, and frontend package installation.
- The AI rate limiter is intentionally simple and in-memory for portfolio use. For multi-instance deployment, move that concern to Redis or API gateway middleware.
- Uploaded documents are not yet implemented as binary storage; the current system stores structured memory text entries that can reference documents.
