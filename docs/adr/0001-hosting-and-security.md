# 0001 – Hosting and security: one Cloud Run service at todo.orjans.no

Status: Accepted · 2026-12-10

Follows ADR 0005 in Sluice (one container, Angular served by Spring Boot).

## Context
kotlin-todo is a Spring Boot API (Kotlin, JDK 25, PostgreSQL 18, Flyway) and an Angular 22 frontend in one repo. It should run on my own site as a live demo, and later I want to use it for my own todos. It has no login yet, so anyone who finds the address could read and change everything. It is a personal project, so it should cost close to nothing when nobody uses it.

## Decision

**One container, one service.** As in Sluice: a multi-stage Docker image builds the Angular app, puts it into the Spring Boot jar's `static/` folder, and runs the jar on a JRE 25 base image as a non-root user. Spring forwards unknown paths outside `/api/**` to `index.html`, so Angular's routing works. The image runs as one Cloud Run service. Locally, nothing changes: `ng serve` with `proxy.conf.json` against Spring Boot.

**Region and address.** The service runs in `europe-west1` (Belgium). The address is `todo.orjans.no`, set up with a Cloud Run domain mapping, which is available in `europe-west1`. Domain mappings are a preview feature that Google does not recommend for production, because of latency issues. They are free, and a load balancer costs a fixed monthly fee, so a domain mapping is good enough for a personal demo. If it causes problems, the service moves behind a global external Application Load Balancer, without code changes.

**Version 1: demo mode only, no database.** The first public version has no backend data at all:
- Angular is built with a `demo` configuration. It replaces the generated API services (`InboxControllerService`, `TodoControllerService`) with local services that have the same methods and return the same types, through Angular's dependency injection. The pages do not know the difference.
- The local services keep the data in the browser (`localStorage`), seeded with a few example items, with a button to reset them. Every visitor gets their own data, which never leaves their browser.
- The rules that the backend enforces today (an inbox item becomes a todo and leaves the inbox; a waiting todo needs a follow-up date; a blank title is rejected) are repeated in the local services. They are kept small, and the backend stays the real implementation.
- Spring Boot runs with a `demo` profile that has no data source, no Flyway, no repositories and no controllers. It only serves the Angular app. `/api/**` answers 404.

**Database (version 2).** Neon PostgreSQL in AWS Europe (Frankfurt), `aws-eu-central-1`, with PostgreSQL 18, which Neon supports and uses by default for new projects. The tests use the same major version: `postgres:18` in Testcontainers and in Docker Compose. Flyway migrates the database when the app starts, as it does locally.

**Login (version 2).** Spring Security OAuth2 Login with GitHub, in the backend-for-frontend style of Sluice's ADR 0004:
- **Only one GitHub user gets in.** After GitHub has signed someone in, a custom `OAuth2UserService` compares the GitHub user's **numeric id** with one allowed id from configuration, and rejects everyone else. The numeric id is used because a GitHub user name can be changed and then taken by someone else.
- **No registration.** There are no accounts of our own and no sign-up.
- **The session** lives in Spring Boot. The browser only gets a session cookie with `HttpOnly`, `Secure` and `SameSite=Lax`. GitHub's tokens never reach the browser. `Lax` is needed so the cookie comes along when GitHub redirects back after login.
- **CSRF** protection is on: `CookieCsrfTokenRepository` writes the token to the `XSRF-TOKEN` cookie (readable by JavaScript), and Angular's built-in XSRF support sends it back in the `X-XSRF-TOKEN` header on every change. These are the default names on both sides.
- **Everything under `/api/**` requires login.** The Angular app itself, the login endpoints and a health check are public.
- **Behind Cloud Run's HTTPS proxy**, Spring trusts the forwarded headers (`server.forward-headers-strategy=framework`), so the redirect back from GitHub uses `https://todo.orjans.no`.
- Sessions are kept in memory. With at most one instance (see cost), a new instance only means logging in again with GitHub, which takes a click.

**Secrets.** Secrets live in Google Secret Manager and reach the service as environment variables: the GitHub OAuth client secret, and the Neon database URL, user and password. The app reads them through placeholders in `application.yaml`. They are never in the repo, the image, the logs or the tests. The service runs as its own service account, which may only read those secrets. The allowed GitHub id is not a secret, but it is set the same way, so it is not in the repo either.

**Cost and cold starts.** `min-instances` is 0, so the service costs nothing when nobody uses it, and `max-instances` is 1 for a personal app. The price is a **cold start**: the first request after a quiet period waits while a new instance starts the JVM and Spring Boot. For an app this size on JDK 25 that means a few seconds before the first page shows, and longer in version 2, when Flyway and the connection to Neon also start, and Neon itself may have scaled to zero. After that, requests are fast until the instance has been idle for a while. Measures that can be added without changing the design, if it becomes annoying:
- Cloud Run's startup CPU boost, which gives the instance extra CPU while it starts.
- A JDK AOT cache (Project Leyden, JDK 24 and later), which lets the JVM start from a cache made in a training run during the image build.
- Keeping one instance warm (`min-instances` 1), which costs money every hour.

## Consequences
- Version 1 can be published right away, with no risk to real data and nothing to run but one container. Visitors try the whole GTD flow in their own browser.
- In version 1 the frontend's rules are a copy of the backend's. They can drift apart. The demo services are kept small, and they go away from the real flow in version 2.
- Domain mappings are in preview. If Google changes or removes them, the load balancer is the way out.
- With no `min-instances`, the first visitor after a pause waits a few seconds.
- In version 2, everything depends on GitHub for login. If GitHub is down, so is my access.
- Neon's free plan scales the database to zero, and deletes free projects that are inactive for 90 days. Daily use keeps it alive, but backups (`pg_dump`) are still my job.

## References
- Cloud Run: Mapping custom domains (supported regions, preview status): https://cloud.google.com/run/docs/mapping-custom-domains
- Neon: Regions: https://neon.com/docs/introduction/regions
- Neon: Postgres version support: https://neon.com/docs/postgresql/postgres-version-policy
