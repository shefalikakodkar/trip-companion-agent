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
7. The current UI still supports manual trip creation and Gmail search. The assistant chat API is being introduced as the next primary workflow; trip discovery from email is not yet implemented.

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
- `POST /api/trips` (trip name and destination required; dates optional)\n- `POST /api/assistant/chat` — authenticated chat endpoint backed by the bounded agent harness; returns 503 until an LLM provider is configured.\n- `POST /mcp` — Spring AI Streamable HTTP MCP endpoint, protected by the application security chain.\n- `POST /api/assistant/chat` — authenticated chat endpoint backed by the bounded agent harness; returns 503 until an LLM provider is configured.\n- `POST /mcp` — Spring AI Streamable HTTP MCP endpoint, protected by the application security chain.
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
2. A concrete LLM provider adapter, durable conversation history, and production context retrieval.
3. Provider-specific REST implementations for weather, Maps/Places/Routes, and flight status; capability ports and MCP tools are present, but providers are not configured.
4. Microsoft Outlook adapter.
5. Durable scheduler, push notifications, and cloud deployment.

## Architecture

The application is a **modular monolith**: one Spring Boot deployment and one PostgreSQL database, with explicit package boundaries so modules can be extracted later without rewriting their business contracts.

### Layered architecture

```mermaid
flowchart TB
    UI["Presentation · React chat and trip UI"]
    API["Presentation · REST controllers, DTOs, validation, auth"]
    AGENT["Agentic layer · AgentHarness, prompt provider, context builder, LLM port, tool registry"]
    MCP["Integration protocol · One Spring AI MCP server, Streamable HTTP"]
    SERVICE["Service layer · Email search, flight status, weather, places, directions use cases"]
    DOMAIN["Domain layer · Trip, Reservation, Briefing aggregates and value objects"]
    INFRA["Infrastructure · JPA adapters, Gmail adapter, REST provider adapters, MCP transport"]
    EXT["External systems · Gmail API, flight data API, weather API, Maps/Places API"]
    DB[("PostgreSQL")]

    UI --> API
    API --> AGENT
    AGENT --> SERVICE
    AGENT -. "tool contracts exposed via" .-> MCP
    MCP --> SERVICE
    SERVICE --> DOMAIN
    SERVICE --> INFRA
    INFRA <--> EXT
    INFRA <--> DB

    classDef presentation fill:#dbeafe,stroke:#2563eb,color:#172554
    classDef agent fill:#ede9fe,stroke:#7c3aed,color:#3b0764
    classDef protocol fill:#cffafe,stroke:#0891b2,color:#164e63
    classDef service fill:#fef3c7,stroke:#d97706,color:#451a03
    classDef domain fill:#dcfce7,stroke:#16a34a,color:#052e16
    classDef infra fill:#f1f5f9,stroke:#64748b,color:#0f172a
    class UI,API presentation
    class AGENT agent
    class MCP protocol
    class SERVICE service
    class DOMAIN domain
    class INFRA,EXT,DB infra
```

### Responsibility and dependency rules

| Layer | Package | Owns | Must not own |
|---|---|---|---|
| Presentation | `presentation/**` | HTTP endpoints, request/response DTOs, validation, HTTP status codes | Prompt construction, provider SDKs, business rules |
| Agentic | `agentic/**` | Harness loop, context assembly, prompt policy, model abstraction, tool registry and execution limits | Gmail tokens, SQL, REST provider details, domain invariants |
| Service | `service/**` | Application use cases and capability ports for email, flight status, weather, places and directions | MCP protocol details or vendor-specific API payloads |
| Domain | `domain/**` | Trip/reservation/briefing behavior, invariants and value objects | Spring, JPA, HTTP, LLMs, MCP |
| Infrastructure | `infrastructure/**` | JPA mappings, external REST clients, provider adapters and MCP protocol exposure | Travel policy that belongs in services/domain |

Dependencies point inward. The agentic layer calls service capabilities through typed tool contracts. MCP is an integration protocol adapter: it exposes the same service capabilities to MCP clients and does not become the owner of business logic. REST clients remain infrastructure adapters behind service-layer ports.

Existing trip/reservation/briefing feature packages are preserved in this first architectural increment to avoid a risky all-at-once package migration. Their existing domain and persistence boundaries remain intact; new assistant and integration code uses the explicit layer packages above. The remaining feature packages can be moved in focused follow-up changes with their tests and imports.

### Agentic request lifecycle

```mermaid
sequenceDiagram
    actor User
    participant UI as React
    participant API as AssistantController
    participant Harness as AgentHarness
    participant Context as ContextBuilder
    participant Model as AgentModelClient
    participant Tools as ToolRegistry
    participant Service as Service capability
    User->>UI: "Tell me about my upcoming trip"
    UI->>API: POST /api/assistant/chat
    API->>API: Resolve authenticated user
    API->>Harness: respond(userId, message)
    Harness->>Context: Build authorized request context
    Context-->>Harness: Minimal user-scoped context
    Harness->>Model: Prompt + context + tool definitions
    Model-->>Harness: Text or tool call
    opt Tool call requested
        Harness->>Tools: Validate and execute registered tool
        Tools->>Service: Invoke application capability
        Service-->>Tools: Structured result
        Tools-->>Harness: Tool result
        Harness->>Model: Continue with tool result
        Model-->>Harness: Final response
    end
    Harness-->>API: Assistant reply
    API-->>UI: JSON response
```

The harness enforces a bounded model/tool loop (currently five model turns), resolves tools only through a registry, and carries the authenticated user ID in server-created execution context. Model-generated arguments cannot select another user's identity. Prompt instructions explicitly treat email/API content as untrusted data and require uncertainty to be surfaced.

### MCP integration strategy

We start with **one MCP server** named `travel-companion-integrations`, served over Streamable HTTP at `/mcp`. It groups tools by capability rather than creating a separate deployment for every vendor:

| MCP tool | Service capability | Eventual REST-backed provider |
|---|---|---|
| `search_travel_emails` | `EmailSearchCapability` | Existing provider-neutral Gmail integration; Outlook can be added later |
| `get_flight_status` | `FlightStatusCapability` | Flight-status provider |
| `get_weather_forecast` | `WeatherCapability` | Weather provider |
| `search_nearby_places` | `PlacesCapability` | Maps/Places provider |
| `get_directions` | `DirectionsCapability` | Maps/Routes provider |

Each capability is a service-layer interface. A vendor-specific REST adapter implements it and owns API authentication, request/response mapping, timeouts, retries and rate-limit handling. This lets us swap providers without changing prompts, the harness, or domain models.

The MCP endpoint is protected by the application's Spring Security chain; it is not an anonymous public tool endpoint. Do not add user IDs or credentials to tool arguments. Capability implementations must derive identity from trusted server-side authentication context and enforce ownership before accessing private data.

### What this increment establishes

- A dedicated `presentation/assistant` REST endpoint at `POST /api/assistant/chat`.
- Provider-neutral agent model, context-builder and prompt-provider contracts.
- A bounded harness and typed tool registry.
- One MCP server exposing the email, flight, weather, places and directions capability contracts.
- Service-layer ports for each integration, ready for provider-specific REST adapters.
- Spring AI 2.1.0 MCP server starter aligned with Spring Boot 4.2.

### Explicitly not wired yet

This is the architectural foundation, not a claim that every integration is already live. No LLM vendor has been selected, so the default model adapter returns HTTP 503 with a clear configuration message. The flight, weather, places and directions provider implementations are not yet configured; the MCP tools report that honestly rather than fabricating results. The email capability still needs an adapter to the existing Gmail search use case. The next implementation increment should wire the model provider and the first real capability (Gmail), then add REST providers one at a time with contract tests.

### Local MCP endpoint

The MCP server uses Spring AI's Streamable HTTP transport. It shares the backend deployment and authentication boundary; it is not a separate microservice. The endpoint is `http://localhost:8080/mcp` when the backend is running. Keep it behind authentication and CSRF protection, and do not expose it directly to the public internet without a deliberate MCP client authentication design.

### Existing backend boundaries

The Trip, Reservation and Briefing aggregates remain framework-independent under `domain/`. Their repository ports are implemented by persistence adapters under `infrastructure/persistence/`. The existing email provider abstraction continues to isolate Gmail-specific OAuth/API behavior. New integration capabilities follow the same ports-and-adapters principle.
