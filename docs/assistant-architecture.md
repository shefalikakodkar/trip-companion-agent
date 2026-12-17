# Assistant architecture

Trip Companion is a modular monolith: one Spring Boot application with explicit boundaries. The agent orchestrates capabilities; it does not own their business logic or their data.

## Request flow

1. The presentation layer authenticates the user and validates the chat request.
2. The agentic layer builds a minimal context, selects a prompt, and runs the bounded model/tool loop.
3. The tool registry validates tool names and arguments before execution.
4. Tools call service-layer capabilities in-process.
5. Infrastructure adapters call Gmail or external REST APIs. MCP exposes selected service capabilities to external MCP clients through a separate protocol boundary.
6. The response returns through the presentation layer.

## Layer responsibilities

| Layer | Responsibility |
| --- | --- |
| Presentation | REST controllers, request/response DTOs, validation, authentication |
| Agentic | Harness, model-client port, prompts, context assembly, tool registry and execution limits |
| Service | Application use cases and capability interfaces for email, flight status, weather, places and directions |
| Domain | Trip, reservation and briefing behavior and invariants |
| Infrastructure | Gmail/API adapters, persistence adapters and MCP transport |

The agent invokes service capabilities directly inside the application. MCP is an adapter for external clients; it is not a second implementation of the business workflow. Provider-specific HTTP details stay behind service capability interfaces.

## What belongs in PostgreSQL?

PostgreSQL stores durable application-owned state, not the agent's transient working context or every result returned by an external API.

- User profiles and ownership relationships.
- Connected email-provider accounts and encrypted refresh tokens.
- Trips and reservations when they have been discovered, confirmed or edited as application records.
- Briefing history or user preferences only when the product needs those features.

Gmail messages, live flight status, weather forecasts, place search results and route responses remain in their source systems and are fetched on demand. We may add bounded caching later for latency or rate-limit reasons, but that is a separate decision with an explicit expiry policy.

## Design principle

Persist only what the application must remember across requests. Keep temporary context and tool results in the current agent turn. Every database query for user-owned data must be scoped to the authenticated application user; the internal user identifier is not sent to the language model.
