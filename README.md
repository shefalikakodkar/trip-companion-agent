# Travel Companion

A local-first Java travel companion prototype. The email integration framework is implemented with Google/Gmail as its first provider; reservation extraction, live flight status, weather, maps, and LLM integrations are still in progress.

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
- `GET /api/integrations/email/status`
- `GET /api/integrations/email/google/authorize`
- `GET /api/integrations/email/google/callback`
- `GET /api/integrations/email/messages?tripId={tripId}` (up to 50 destination-matching travel emails; metadata/snippets only)
- `GET /api/trips/{tripId}/briefings/latest`
- `POST /api/trips/{tripId}/briefings/generate` (currently a clearly-labelled placeholder briefing)
- `GET /actuator/health`

Trip dates use ISO `YYYY-MM-DD` values and are stored as nullable PostgreSQL `DATE` columns. Either date may be supplied independently. When both dates are present, the API rejects an end date earlier than the start date.

## Email provider architecture and Google OAuth prototype

The Google email adapter uses Google's OAuth 2.0 web-server flow and requests only the read-only scope:
`https://www.googleapis.com/auth/gmail.readonly`.

Configure these environment variables for the backend (never commit real values). They are mapped in `application.yml` into typed `@ConfigurationProperties` classes; controllers, services, and provider adapters consume those configuration objects rather than embedding Spring placeholders:

- `GOOGLE_CLIENT_ID`: OAuth Web application client ID (`app.email.providers.google.client-id`).
- `GOOGLE_CLIENT_SECRET`: OAuth Web application client secret (`app.email.providers.google.client-secret`).
- `GOOGLE_REDIRECT_URI`: must exactly match the redirect URI configured in Google Cloud (`app.email.providers.google.redirect-uri`); default is `http://localhost:8080/api/integrations/email/google/callback`.
- `EMAIL_TOKEN_ENCRYPTION_KEY`: Base64-encoded 32-byte key used to encrypt the refresh token at rest (`app.email.token-encryption-key`). Generate one with `openssl rand -base64 32`.
- `FRONTEND_URL`: frontend callback destination (`app.email.frontend-url`); defaults to `http://localhost:5173/`.

The provider-neutral email connection service stores encrypted refresh tokens in PostgreSQL. Providers implement the `EmailProvider` contract and register themselves by a stable provider id; adding another provider does not require changing the registry or shared email workflows. The current implementation intentionally includes only the Google adapter. The access token is refreshed server-side and is never sent to the browser. The initial UI milestone can connect one Google mailbox and search for destination-related travel emails for the selected trip.

Google Cloud setup:
1. Enable Gmail API.
2. Configure the OAuth consent screen and add your own Google account as a test user while the app is in testing.
3. Create an OAuth client of type Web application.
4. Add the exact redirect URI above.

Start the backend with the environment variables set in the same terminal session. Do not paste client secrets or encryption keys into GitHub or chat.

## What is intentionally not implemented yet
1. Gmail message-body parsing, reservation extraction, deduplication, and trip-date reconciliation; Gmail history/watch ingestion.
2. OpenAI Responses API agent loop and tool registry.
3. Real weather, Maps/Places/Routes, and flight-status clients.
4. User authentication and per-mailbox authorization for multiple travelers.
5. Durable scheduler, push notifications, and cloud deployment.

We will implement these incrementally and test each integration. Do not put OAuth tokens or API keys in source control. Use environment variables or a local secrets manager.

## Suggested next milestone
Next: parse the retrieved message bodies into candidate flight/hotel reservations, validate dates and destinations against the selected trip, deduplicate updates/cancellations, persist reservations, and include verified data in the briefing.
