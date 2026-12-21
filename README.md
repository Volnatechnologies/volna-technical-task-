# Customer Support Ticket Management API

**Volna Technologies | Engineering | Internal use only**  
**Task ID:** VT-ENG-JAVA-001  
**Assigned role:** Java Spring Boot Developer  
**Delivery target:** 3 working days (12–16 working hours); team lead confirms dates.

## 1. Objective

Build a locally runnable REST API that enables a support team to create, track, update and resolve customer issues. This is an initial employee development assignment, not a recruitment assessment. Demonstrate ownership, maintainable code, reliable delivery and clear communication. No frontend is required. Use fictional customer data only.

## 2. Technology stack

- Java 17 or later; Spring Boot 3.x; Maven
- Spring Web, Spring Data JPA, Bean Validation
- PostgreSQL or MySQL
- JUnit 5 and Mockito
- Git and Postman (or equivalent)

## 3. Data model

| Field | Requirement |
| --- | --- |
| id | Generated unique identifier |
| customerName | Required, nonblank |
| customerEmail | Required, valid email |
| title | Required, 5–120 characters |
| description | Required, 10–2000 characters |
| priority | Required: LOW, MEDIUM, HIGH |
| status | OPEN, IN_PROGRESS, RESOLVED, CLOSED; defaults to OPEN |
| createdAt | Automatically populated on creation |
| updatedAt | Automatically maintained on updates |

Persist all changes in the database. Store enums as strings. Do not accept client-controlled IDs or timestamps.

## 4. Business rules

- New tickets always start in OPEN.
- Allowed transitions: OPEN → IN_PROGRESS → RESOLVED → CLOSED.
- RESOLVED may also return to IN_PROGRESS. CLOSED is terminal.
- Reject invalid transitions with HTTP 409.
- Only CLOSED tickets may be deleted (sandbox rule, not a production retention policy).
- Unknown IDs return HTTP 404.
- PUT updates editable ticket details but must preserve status.
- Invalid inputs return HTTP 400 with meaningful messages.

## 5. API contract

| Method | Endpoint | Expected success |
| --- | --- | --- |
| POST | `/api/tickets` | 201 Created |
| GET | `/api/tickets` | 200 OK; optional status and priority filters |
| GET | `/api/tickets/{id}` | 200 OK |
| PUT | `/api/tickets/{id}` | 200 OK |
| PATCH | `/api/tickets/{id}/status` | 200 OK |
| DELETE | `/api/tickets/{id}` | 204 No Content |

Example create request:

```json
{
  "customerName": "Demo Customer",
  "customerEmail": "customer@example.com",
  "title": "Unable to login",
  "description": "Unable to access the customer dashboard.",
  "priority": "HIGH"
}
```

Example status update request:

```json
{"status":"IN_PROGRESS"}
```

Example filtering: `GET /api/tickets?status=OPEN&priority=HIGH`. When both filters are provided, apply both. Return an empty array when no tickets match.

Suggested error response (format may be improved consistently):

```json
{
  "status": 409,
  "message": "Invalid ticket status transition"
}
```

## 6. Architecture and engineering standards

Suggested package layout under `src/main/java/com/volna/support/`:

```text
controller/     REST endpoints
service/        Business rules and transactions
repository/     Database access
entity/         JPA entities and enums
dto/            Request and response objects
exception/      Centralized exception handling
config/         Application configuration
```

Use constructor injection, clear naming, DTOs rather than exposing persistence entities, centralized exception handling and appropriate transaction boundaries. Avoid unnecessary complexity. Keep credentials outside source control. Do not expose the application publicly; authentication is optional for this local-only task.

## 7. Local setup and documentation

The employee must complete this section with actual verified setup instructions before handover. Suggested configuration variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Provide an example configuration without secrets and document how to create the database. Do not commit local credentials, IDE artifacts or build outputs.

Expected Maven commands (after the project has been implemented):

```bash
mvn clean test
mvn clean package
mvn spring-boot:run
```

Document the Java/Maven versions, database setup, environment variables, server port, API collection location and any limitations. These commands are intended instructions, not a claim that this starter repository already contains runnable code.

## 8. Git workflow

Clone the company repository using the URL provided by the team lead. Use `develop` as the integration branch and create a feature branch:

```bash
git clone <company-repository-url>
cd customer-support-ticket-api
git checkout develop
git pull origin develop
git checkout -b feature/VT-ENG-JAVA-001
```

The team lead must create `develop` before these commands are used. Commit meaningful changes daily, push your feature branch and open a pull request targeting `develop`. Do not push directly to `main` or merge your own changes without approval. Never force-push shared branches.

Example commit messages:

```text
feat: implement ticket creation and retrieval
feat: enforce ticket lifecycle transitions
test: cover validation and invalid status transitions
docs: add local setup and API usage instructions
```

## 9. Delivery milestones

| Day | Expected progress |
| --- | --- |
| 1 | Project setup, database model, create and retrieve APIs |
| 2 | Update, lifecycle, delete and filtering APIs; validation and error handling |
| 3 | Automated tests, documentation, final verification and walkthrough |

Send a daily update to the team lead: completed work, next steps, blockers, and branch/commit or PR link. Raise blockers promptly rather than waiting until the deadline.

## 10. Testing and acceptance checklist

- [ ] Application starts locally with documented configuration.
- [ ] Valid ticket creation returns 201 and defaults to OPEN.
- [ ] List, retrieve, edit and filter operations work.
- [ ] Invalid email, missing fields and invalid lengths return 400.
- [ ] Unknown ticket IDs return 404.
- [ ] Allowed transitions succeed; invalid transitions return 409.
- [ ] RESOLVED tickets can return to IN_PROGRESS.
- [ ] Non-CLOSED deletion is rejected; CLOSED deletion returns 204.
- [ ] Ticket data persists after application restart.
- [ ] Automated tests cover key business rules and error paths; test command passes.
- [ ] Postman collection or equivalent includes sample requests.
- [ ] No credentials or real customer data are committed.
- [ ] README contains verified setup instructions.

## 11. Optional enhancements

After core requirements are complete, consider pagination and sorting, OpenAPI/Swagger documentation, Docker Compose or authentication. Optional work must not delay core delivery.

## 12. Final handover

Submit the feature branch and pull request link, complete source code, updated README, API collection and test results. Demonstrate the complete ticket lifecycle and explain design decisions, known limitations and any remaining work. The engineering team will review functionality, code structure, database design, testing, documentation and task ownership, and provide feedback and mentoring.

---
Volna Technologies — Internal engineering assignment. Do not distribute company source code or internal materials externally without authorization.
