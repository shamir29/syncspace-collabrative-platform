# SyncSpace

SyncSpace is a real-time collaborative productivity application using React, TypeScript, Spring Boot, MySQL, STOMP/WebSocket and Gemini.

## Monorepo

- `frontend/` - React, Vite, Tailwind CSS, Zustand
- `backend/` - Java 21, Spring Boot, Spring Security, JPA, Flyway
- `docs/` - API and deployment documentation

## Implemented functionality

- Account registration/login with JWT authentication and workspace membership checks.
- Workspace management, member invitations and roles, and a task board with status, priority, assignee, due date, comments, and attachments.
- Real-time collaboration with workspace events, chat (including replies, edits, and read receipts), typing indicators, notifications, and activity history.
- Workspace search, dashboard metrics, and an AI Assistant for summaries, action items, discussion prompts, and task suggestions.
- Loading/error/retry states, debounced search, reconnect refreshes, and paginated chat to improve reliability and responsiveness.
- Local attachment upload/download with a 10 MB limit and MIME-type allowlist.

## Local setup

### Prerequisites

- Java 21
- Node.js 20+
- MySQL 8

The backend uses MySQL by default. Create a database and a dedicated local application user (or use an existing MySQL account with access to the database):

```sql
CREATE DATABASE syncspace CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'syncspace_app'@'localhost' IDENTIFIED BY 'choose-a-strong-password';
GRANT ALL PRIVILEGES ON syncspace.* TO 'syncspace_app'@'localhost';
```

In PowerShell, set the connection settings in the same terminal you use to start the backend. Keep passwords and API keys out of source control:

```powershell
$env:DATABASE_URL = "jdbc:mysql://127.0.0.1:3306/syncspace?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "syncspace_app"
$env:DB_PASSWORD = "choose-a-strong-password"
$env:JWT_SECRET = "replace-with-a-random-secret-of-at-least-32-characters"
$env:FRONTEND_ORIGIN = "http://127.0.0.1:5173"
# Optional: enable Gemini-powered AI features
$env:GEMINI_API_KEY = "your-gemini-api-key"
```

Run the backend:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Run the frontend:

```powershell
cd frontend
npm install
copy .env.example .env
npm run dev
```

Open `http://127.0.0.1:5173` to match the default allowed frontend origin.

Flyway applies pending schema migrations when the backend starts. Back up an existing database before connecting the application. Changing the datasource from local H2 to MySQL does not copy H2 data; import that data separately if it needs to be retained.

The MySQL service is environment-specific: the backend needs a MySQL account with access to `syncspace`. This development setup has connected to MySQL and applied migrations through version 5. Restart the backend after changing the database environment variables.

## Verification completed

- Backend regression suite: 14 tests passed, including consecutive CSRF-protected writes, dashboard activity loading, local AI response labeling, revoked-member authorization, and WebSocket subscription/revocation checks.
- Frontend tests: 2 tests passed.
- Frontend production build and backend JAR packaging succeeded.
- Health/registration smoke checks and a manual two-user collaboration flow were exercised, including invitations, task updates, chat, typing, notifications, and read receipts.
- Gemini API access was verified with a generation request. The manual two-user flow is not yet automated as an end-to-end test.

## Production configuration

Run the backend with `SPRING_PROFILES_ACTIVE=prod` and provide:

- `DATABASE_URL` - externally accessible MySQL JDBC URL
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` - at least 64 characters for production
- `FRONTEND_ORIGIN` - exact HTTPS frontend origin
- `AUTH_COOKIE_SECURE` - defaults to `true` in production
- `AUTH_COOKIE_SAME_SITE` - defaults to `None` in production; use `Lax` when frontend and API are same-site
- `GEMINI_API_KEY` - optional; without it, the AI Assistant uses deterministic local workspace analysis

The production profile requires explicit database, JWT, and frontend settings. The frontend should be built with `VITE_API_BASE_URL` set to the public `/api/v1` URL or deployed behind the same reverse proxy.

Attachments are stored through `app.attachments-dir` (default `./storage/attachments`) and metadata is persisted in MySQL. The directory must be backed by durable shared volume/object storage and included in every backend instance. Uploads are limited to 10 MB and an allowlist of common image, document, text, and archive types.

## Authentication security

JWTs are issued in an `HttpOnly` `SYNCSPACE_TOKEN` cookie and are not returned in the authentication response body or exposed to frontend JavaScript. Mutating API requests use Spring Security CSRF protection with a separate CSRF token. The frontend sends credentials and the CSRF header automatically. Production cookie defaults are `Secure` and `SameSite=None` for cross-origin deployments; configure `AUTH_COOKIE_SAME_SITE=Lax` when the frontend and API are same-site. The WebSocket handshake authenticates with the cookie, subscriptions are limited to authorized workspace topics and notifications, and workspace events are filtered against current membership before delivery.

## Gemini

Set `GEMINI_API_KEY` only in the backend environment. With a key, the backend uses Gemini 3.5 Flash Lite; without one, the AI Assistant provides deterministic local workspace analysis and identifies it as local rather than provider-generated. AI requests send workspace tasks and recent chat content to Google. Workspace content is treated as untrusted input.

## Deployment considerations

- Local attachments use filesystem storage. Multi-instance deployments need durable shared object storage.
- Presence and the WebSocket message broker are in-memory; horizontal scaling needs shared presence and broker infrastructure.
- MySQL access, Gemini access, and durable shared attachment storage require deployment-specific credentials and configuration.
- Production cookie settings must match the deployment topology; cross-site cookies require HTTPS and `SameSite=None`.

## WebSocket

The STOMP endpoint is a native WebSocket at `/ws` (no SockJS transport). The frontend authenticates through the `HttpOnly` cookie and subscribes to `/topic/workspaces/{workspaceId}`. Workspace membership is checked on subscriptions, and inbound client sends are restricted to authenticated `/app/**` destinations. Workspace events are published to the board, chat, and activity topic paths for other STOMP clients.
