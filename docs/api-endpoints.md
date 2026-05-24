# API Endpoints

Base URL: `http://localhost:8080/api/v1`

## Auth

### POST `/auth/register`
Request:

```json
{
  "name": "Shakthi",
  "email": "shakthi@example.com",
  "password": "StrongPass123"
}
```

Response:

```json
{
  "token": "jwt-token",
  "userId": 1,
  "name": "Shakthi",
  "email": "shakthi@example.com"
}
```

### POST `/auth/login`

```json
{
  "email": "shakthi@example.com",
  "password": "StrongPass123"
}
```

## Memories

Requires `Authorization: Bearer <token>`.

### POST `/memories`

```json
{
  "title": "Spring Boot design notes",
  "content": "Use service layer, DTO mapping, and global exception handling.",
  "tags": "spring boot, backend, interview"
}
```

### PUT `/memories/{memoryId}`

Same request body as create.

### DELETE `/memories/{memoryId}`

Returns `204 No Content`.

### GET `/memories?page=0&size=10&tag=spring boot`

Paginated memory list for the authenticated user.

### GET `/memories/search?keyword=Spring Boot`

Keyword-based hybrid search seed results.

## AI Search

### POST `/ai/search`

```json
{
  "query": "What did I note about Spring Boot?"
}
```

Response shape:

```json
{
  "query": "What did I note about Spring Boot?",
  "answer": "Grounded AI response...",
  "aiGenerated": true,
  "matchedMemories": []
}
```

### GET `/ai/history?page=0&size=10`

Returns paginated AI search history for the current user.

## Health And Docs

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`
