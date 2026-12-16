# Travel Companion

A local-first Java travel companion application. Google sign-in provides each person a private profile; users can connect one or more Gmail accounts to find their travel confirmations.

## Stack
- Java 25
- Spring Boot 4.2.0, Maven
- Spring Security OAuth 2.0 / OpenID Connect
- PostgreSQL
- React + TypeScript + Vite
- Executable Spring Boot JAR

## Prerequisites
- JDK 25+
- Docker Desktop (for PostgreSQL)
- Node.js 20+
- Maven 3.6.3+ (or add the Maven Wrapper)

## Configure Google once (application owner)

Users do **not** create Google Cloud projects or supply client credentials. The application owner creates one Google OAuth Web application and configures its credentials for the backend. Every user then signs in with Google and separately grants Gmail read-only access for the mailbox(es) they choose.

1. In Google Cloud Console, create/select the Trip Companion project.
2. Enable the Gmail API.
3. Configure Google Auth Platform branding and audience. During development, use External + Testing and add your own Google account as a test user.
4. Create an OAuth client of type **Web application**.
5. Add these exact local authorized redirect URIs:
   - `http://localhost:8080/login/oauth2/code/google` (application sign-in)
   - `http://localhost:8080/api/integrations/email/google/callback` (Gmail mailbox authorization)
6. Add the authorized JavaScript origin `http://localhost:5173`.
7. Configure the OAuth consent screen scopes for OpenID sign-in (`openid`, `email`, `profile`) and Gmail read-only (`https://www.googleapis.com/auth/gmail.readonly`). The Gmail scope is requested only when a user chooses to connect a mailbox.

The same Google OAuth Client ID and Client Secret are used by the backend for sign-in and Gmail authorization. Never put either value in frontend code or commit them to Git.

## Local environment

Create a local environment file:

```bash
cp .env.example .env
```

Fill in `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` from the Google Cloud OAuth Web client. Generate the token encryption key:

```bash
openssl rand -base64 32
```

Put the generated value in `EMAIL_TOKEN_ENCRYPTION_KEY`. The key must remain stable across restarts because it encrypts stored Gmail refresh tokens.

On macOS/Linux, load the variables before starting the backend:

```bash
set -a
source .env
set +a
cd backend
mvn spring-boot:run
```

In IntelliJ IDEA, use the same values in **Run → Edit Configurations → Environment variables** for the Spring Boot run configuration. Keep `.env` private; it is ignored by Git.

## Start locally

1. Start PostgreSQL:

   ```bash
   docker compose up -d
   ```

2. Start the backend with the environment variables loaded (see above).

   Backend: http://localhost:8080  
   Health: http://localhost:8080/actuator/health

3. In another terminal, start the UI:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   UI: http://localhost:5173

The Vite development server proxies API, OAuth login, callback, and logout requests to Spring Boot.

## First user experience

1. Open http://localhost:5173.
2. Select **Continue with Google** and sign in. This creates your Trip Companion user profile.
3. In Integrations, select **Connect Gmail**.
4. Choose the Google account you want to connect and approve read-only Gmail access.
5. Return to the app. The connected mailbox appears under Gmail.
6. Select **Connect another Gmail account** to authorize another mailbox for the same Trip Companion user.
7. Create/select a trip and search across your connected mailboxes for travel-related messages.

Application sign-in and Gmail access are separate authorizations. Signing in does not grant Gmail access automatically. The browser never receives the OAuth Client Secret or Gmail refresh tokens.

## Multi-user data isolation

- Google OpenID Connect subject is the stable application identity; email address is profile data, not the identity key.
- Each trip is owned by one application user.
- Each email connection and encrypted refresh token is owned by one application user.
- API operations resolve the signed-in user from the server-side security context and scope trip/mailbox queries to that user.
- A user can connect multiple Gmail mailboxes. Searches run across that user's connected mailboxes only.
- The first user to sign in to an existing local prototype database claims previously unowned trips so existing local trip data is preserved. Existing legacy Gmail connections must be reconnected once because they predate user ownership.

## Environment variables

| Variable | Purpose | Local default |
|---|---|---|
| `GOOGLE_CLIENT_ID` | Google OAuth Web client ID | Not configured |
| `GOOGLE_CLIENT_SECRET` | Google OAuth Web client secret (backend only) | Not configured |
| `GOOGLE_LOGIN_REDIRECT_URI` | OIDC sign-in callback | `http://localhost:8080/login/oauth2/code/google` |
| `GOOGLE_REDIRECT_URI` | Gmail authorization callback | `http://localhost:8080/api/integrations/email/google/callback` |
| `EMAIL_TOKEN_ENCRYPTION_KEY` | Base64-encoded 32-byte key for Gmail refresh tokens | Required for Gmail connection |
| `FRONTEND_URL` | Frontend URL after OAuth callbacks | `http://localhost:5173/` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/travel_companion` |
| `DB_USERNAME` | PostgreSQL username | `travel` |
| `DB_PASSWORD` | PostgreSQL password | `travel_local_only` |

## Current endpoints

- `GET /api/auth/me` — current application sign-in status.
- `GET /api/auth/csrf` — initializes the CSRF cookie for browser requests.
- `GET /oauth2/authorization/google` — starts Google sign-in.
- `POST /logout` — signs out of the application.
- `GET /api/trips`
- `POST /api/trips` (trip name and destination required; dates optional)
- `GET /api/trips/{tripId}`
- `GET /api/integrations/email/status` — lists the current user's connected mailboxes.
- `GET /api/integrations/email/google/authorize` — starts Gmail authorization for another mailbox.
- `GET /api/integrations/email/google/callback`
- `GET /api/integrations/email/messages?tripId={tripId}` — searches the current user's connected mailboxes.
- `GET /api/trips/{tripId}/reservations`
- `POST /api/trips/{tripId}/reservations`
- `GET /api/trips/{tripId}/briefings/latest`
- `POST /api/trips/{tripId}/briefings/generate` — currently a clearly labelled placeholder briefing.
- `GET /actuator/health`

Trip dates use ISO `YYYY-MM-DD` values and are nullable. Either date may be supplied independently. When both are present, the API rejects an end date earlier than the start date.

## Email provider architecture

The provider-neutral `EmailProvider` contract and registry keep provider-specific OAuth/API details inside each adapter. Google/Gmail is the first provider and requests only `https://www.googleapis.com/auth/gmail.readonly`. Adding another provider should require a new adapter and its configuration, not changes to shared trip workflows.

Gmail refresh tokens are encrypted at rest using AES-GCM. The application encryption key is shared by the backend and must be stored in a deployment secret manager (for example AWS Secrets Manager / KMS-backed key management) in hosted environments. OAuth credentials must likewise be held server-side in a secret store.

## Production readiness notes

- Google OAuth consent screen in Testing mode is intended for development and has test-user restrictions. Public launch requires completing Google's applicable OAuth verification and publishing requirements for the Gmail scope.
- Configure production redirect URIs and frontend URL, HTTPS, secure session cookies, a persistent shared session store if running multiple backend instances, and managed secret/key storage before deployment.
- The current local prototype uses Hibernate schema update. Add versioned database migrations before production.
- Add disconnect/revoke controls, refresh-token rotation/revocation handling, background synchronization, and reservation extraction in subsequent milestones.

## Build the executable JAR

```bash
cd backend
mvn clean package
java -jar target/travel-companion-0.1.0-SNAPSHOT.jar
```

The frontend currently runs separately through Vite. Serving the compiled UI from the same JAR is a later deployment improvement.

## Not implemented yet

1. Gmail message-body parsing, reservation extraction, deduplication, and trip-date reconciliation; Gmail history/watch ingestion.
2. OpenAI Responses API agent loop and tool registry.
3. Real weather, Maps/Places/Routes, and flight-status clients.
4. Microsoft Outlook adapter.
5. Durable scheduler, push notifications, and cloud deployment.

## Backend architecture

The backend separates HTTP concerns, use-case orchestration, business behavior, and external-system/persistence details. The Trip, Reservation, and Briefing workflows follow these boundaries.

### High-level control flow

The diagram shows the runtime request path from the browser to the database and back. The solid arrows represent calls/data flow; the dashed arrows represent dependency direction (the application/domain define abstractions, while infrastructure supplies implementations).

```mermaid
flowchart TB
    subgraph CLIENT["Client"]
        UI["React + TypeScript UI"]
    end

    subgraph API["API / Presentation"]
        CTRL["REST Controllers"]
        REQ["Request models + validation"]
        RESP["Response DTOs"]
    end

    subgraph APP["Application / Use-case orchestration"]
        SVC["TripService / ReservationService / BriefingService"]
        AUTH["Current-user authorization + transaction boundary"]
    end

    subgraph DOMAIN["Domain / Business rules"]
        AGG["Trip / Reservation / Briefing aggregates"]
        VO["Value objects<br/>Destination · TripDates"]
        PORTS["Repository ports"]
    end

    subgraph INFRA["Infrastructure / Adapters"]
        ADAPTER["Persistence adapters<br/>Domain ↔ JPA mapping"]
        SPRINGDATA["Spring Data repositories"]
        ENTITY["JPA persistence entities"]
        EMAILREG["EmailProvider registry"]
        GMAIL["GoogleEmailProvider"]
    end

    subgraph EXTERNAL["External systems"]
        DB[("PostgreSQL")]
        GAPI["Gmail API"]
    end

    UI -->|"HTTP request"| CTRL
    CTRL --> REQ
    CTRL -->|"invoke use case"| SVC
    SVC --> AUTH
    SVC -->|"load / apply behavior / save"| AGG
    AGG --> VO
    SVC -->|"uses abstraction"| PORTS
    PORTS -. "implemented by" .-> ADAPTER
    ADAPTER -->|"map to persistence model"| ENTITY
    ADAPTER --> SPRINGDATA
    SPRINGDATA --> DB
    DB --> SPRINGDATA
    SPRINGDATA --> ADAPTER
    ADAPTER -->|"map to domain model"| SVC
    SVC -->|"result"| RESP
    RESP --> CTRL
    CTRL -->|"HTTP response"| UI

    SVC -->|"email search use case"| EMAILREG
    EMAILREG --> GMAIL
    GMAIL --> GAPI

    classDef api fill:#e8f1ff,stroke:#4776b8,color:#17365d
    classDef app fill:#fff2d9,stroke:#b78328,color:#5b3b08
    classDef domain fill:#e7f5eb,stroke:#43865a,color:#174b2a
    classDef infra fill:#f1eafe,stroke:#8060ad,color:#39265d
    classDef external fill:#f2f2f2,stroke:#777,color:#222
    class UI,CTRL,REQ,RESP api
    class SVC,AUTH app
    class AGG,VO,PORTS domain
    class ADAPTER,SPRINGDATA,ENTITY,EMAILREG,GMAIL infra
    class DB,GAPI external
```

### Responsibilities and boundaries

| Layer | Owns | Must not own |
|---|---|---|
| **API / Presentation** | HTTP routes, request validation, authentication entry points, response DTOs, HTTP status and serialization | Business rules, JPA entities, database queries |
| **Application** | Use-case sequencing, current-user authorization, transaction boundaries, coordination of domain objects and ports | Domain invariants or persistence mapping |
| **Domain** | Business state, invariants, lifecycle behavior, value objects, repository abstractions | Spring, Hibernate/JPA, Jackson, HTTP, SQL |
| **Infrastructure / Persistence** | JPA entities, Spring Data repositories, adapter implementations, domain/entity mapping, external provider integrations | Business policy that belongs in domain objects |

### Request lifecycle

1. The **React UI** sends an HTTP request to a controller.
2. The **controller** validates/maps the request and invokes the relevant application service. It returns a response DTO, never a JPA entity.
3. The **application service** establishes the use-case transaction and checks the signed-in user's authorization for the requested resource.
4. The service loads a domain aggregate through a **repository port** and invokes behavior on that aggregate. The aggregate and its value objects enforce business invariants.
5. When persistence is needed, the **infrastructure adapter** implements the repository port, maps the domain object to a JPA entity, and delegates database access to Spring Data.
6. The result is mapped back to a domain object. The application service returns the use-case result; the controller maps it to a response DTO and sends the HTTP response.

Email search follows the same separation principle but uses a provider abstraction: application workflows use the provider registry/contract, and the Gmail adapter owns Google-specific authorization and API calls. A future provider should be added as another adapter rather than adding provider-specific branches to shared trip workflows.

### Dependency rule

Dependencies point inward toward the domain abstractions:

- API code invokes application use cases.
- Application services depend on domain models and repository/provider contracts.
- Infrastructure depends on those contracts and implements them.
- Domain code has no knowledge of the database, web framework, or concrete provider.

This keeps business behavior testable without Spring or a database, prevents persistence details from leaking into HTTP responses, and allows infrastructure implementations to change without rewriting domain rules. Existing database table names and column mappings are retained; this architecture refactor does not require a schema migration.
