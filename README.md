# Travel Companion

A local-first Java travel companion prototype. This is the application foundation, not yet connected to real Gmail, weather, maps, flight-status, or LLM credentials.

## Stack
- Java 25
- Spring Boot 4.2.0, Maven
- PostgreSQL
- React + TypeScript + Vite
- Executable Spring Boot JAR

## Prerequisites
- JDK 25+
- Docker Desktop (for PostgreSQL)
- Node.js 20+
- Maven 3.6.3+ (or add the Maven Wrapper)

## Start locally

1. Start PostgreSQL:

   ```bash
   docker compose up -d
   ```

2. Start the backend:

   ```bash
   cd backend
   mvn spring-boot:run
   ```

   Backend: http://localhost:8080  
   Health: http://localhost:8080/actuator/health

3. In another terminal, start the UI:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   UI: http://localhost:5173

The UI calls the backend at `/api`. Vite proxies those requests to port 8080.

## Build the executable JAR

```bash
cd backend
mvn clean package
java -jar target/travel-companion-0.1.0-SNAPSHOT.jar
```

For the first iteration, run the UI with Vite. Later we will add a frontend build step that copies the compiled UI into Spring Boot's static resources, so the same JAR serves both UI and API.

## Current endpoints
- `GET /api/trips`
- `POST /api/trips` (requires trip name and destination; start and end dates are optional)
- `GET /api/trips/{tripId}`
- `GET /api/trips/{tripId}/reservations`
- `POST /api/trips/{tripId}/reservations`
- `GET /api/trips/{tripId}/briefings/latest`
- `POST /api/trips/{tripId}/briefings/generate` (currently a clearly-labelled placeholder briefing)
- `GET /actuator/health`

Trip dates use ISO `YYYY-MM-DD` values and are stored as nullable PostgreSQL `DATE` columns. Either date may be supplied independently. When both dates are present, the API rejects an end date earlier than the start date.

## What is intentionally not implemented yet
1. Gmail OAuth and Gmail history/watch ingestion.
2. OpenAI Responses API agent loop and tool registry.
3. Real weather, Maps/Places/Routes, and flight-status clients.
4. User authentication, per-mailbox authorization, encrypted token storage.
5. Durable scheduler, push notifications, and cloud deployment.

We will implement these incrementally and test each integration. Do not put OAuth tokens or API keys in source control. Use environment variables or a local secrets manager.

## Suggested next milestone
Create the first trip, then implement Gmail OAuth for one mailbox in read-only mode. Add the second traveler only after the first authorization and ingestion flow works.
