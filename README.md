# Regulatory Fine Estimator

Production-style capstone web application for estimating regulatory fine exposure, generating AI summaries, recommending mitigations, and exporting case data.

## Architecture

```text
Browser
  |
  v
React + Vite + Tailwind (port 80)
  |
  v
Spring Boot 3 API (port 8080) -- PostgreSQL 15
  |             |
  |             +-- Redis 7 cache
  v
Flask AI service (port 5000) -- Groq API when configured, deterministic fallback otherwise
```

## Features

- JWT login and registration with role-ready Spring Security.
- Regulatory case CRUD with soft delete, search, status filtering, dashboard stats, CSV export, and audit log.
- Flyway migrations and seeded demo data.
- Flask AI endpoints for describe, recommend, and report generation.
- Prompt-injection and HTML sanitisation checks in both application layers.
- Swagger UI at `http://localhost:8080/swagger-ui.html`.
- Docker Compose for PostgreSQL, Redis, backend, AI service, and frontend.

## Quick Start

1. Copy `.env.example` to `.env`.
2. Set `GROQ_API_KEY` in `.env` to use Groq. Without it, the AI service returns safe deterministic fallback output.
3. Run:

```bash
docker-compose up --build
```

4. Open:

- Frontend: `http://localhost`
- Backend Swagger: `http://localhost:8080/swagger-ui.html`
- AI health: `http://localhost:5000/health`

Demo login:

- Email: `admin@regulatory.local`
- Password: `Admin@12345`

## Local Development

Backend:

```bash
cd backend
./mvnw spring-boot:run
```

AI service:

```bash
cd ai-service
pip install -r requirements.txt
flask --app app run --port 5000
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

## Environment Reference

| Variable | Purpose |
| --- | --- |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `REDIS_HOST` | Redis hostname |
| `REDIS_PORT` | Redis port |
| `JWT_SECRET` | Long random HMAC secret |
| `AI_SERVICE_URL` | Flask AI service base URL |
| `GROQ_API_KEY` | Optional Groq API key |
| `GROQ_MODEL` | Groq model name |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origins allowed by the backend |
| `AI_RATE_LIMIT_STORAGE_URI` | Rate-limit storage URI, normally Redis in Docker |

## Groq Setup

Put your key in `.env`:

```bash
GROQ_API_KEY=your_groq_key_here
GROQ_MODEL=llama-3.3-70b-versatile
```

The Flask service calls Groq from `ai-service/services/groq_client.py`. If the key is missing, invalid, rate-limited, or Groq is unavailable, it returns structured fallback JSON instead of breaking the workflow.

## API Summary

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/fines/all`
- `POST /api/fines/create`
- `GET /api/fines/{id}`
- `PUT /api/fines/{id}`
- `DELETE /api/fines/{id}`
- `GET /api/fines/search?q=&status=`
- `GET /api/fines/stats`
- `GET /api/fines/export`
- `GET /api/audit`

## Testing

```bash
cd backend
mvn test

cd ../ai-service
pytest

cd ../frontend
npm run build
```

## Security Notes

See `SECURITY.md` for the threat model, implemented controls, tests, and residual risks.
