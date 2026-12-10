# TicketFlow

Ticket sales platform for tech events: a learning project (see CLAUDE.md).

## Requirements
- JDK 27
- Docker (Postgres and Keycloak run in containers)

## First run
1. Create your local secrets file: `cp .env.example .env`, then set your own values.
   `.env` is git-ignored: never commit it.
2. Start the app: `./mvnw spring-boot:run`. Spring Boot starts Postgres and Keycloak through
   Docker Compose, using the `local` profile (sample data included).
3. Get tokens with `http/auth.http`. Test users (dev fixtures, not secrets):
   `ana`/`ana` and `bruno`/`bruno` (buyers), `olga`/`olga` and `oscar`/`oscar` (organizers),
   `admin`/`admin`. The realm file is for development only: never import it elsewhere.

## Useful commands
- Reset the database: `docker compose down -v` (also needed after changing the Postgres credentials)
- Re-import the Keycloak realm: `docker compose rm -sf keycloak`

## Production
Start with `SPRING_PROFILES_ACTIVE=prod` and these environment variables (no defaults:
the app refuses to start if any is missing):
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `OIDC_ISSUER_URI`, `CORS_ALLOWED_ORIGINS`.