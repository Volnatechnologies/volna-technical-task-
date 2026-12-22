# Customer Support Ticket Management API

**Volna Technologies | Engineering | Internal use only**  
**Task ID:** VT-ENG-JAVA-001  
**Role:** Java Spring Boot Developer

## 1. Project Overview

The Customer Support Ticket Management API is a locally runnable REST API built with Spring Boot. It enables a support team to create, retrieve, update, filter, track, and resolve customer support tickets.

The application uses MySQL for persistent storage and follows a layered architecture to separate API handling, business logic, database access, and data validation.

No frontend is included.

## 2. Technology Stack

| Technology | Version / Usage |
|---|---|
| Java | 24.0.1 (Java 17+ compatible) |
| Spring Boot | 3.5.16 |
| Maven | 3.9.6 |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| MySQL | 8.0.42 |
| Bean Validation | Request validation |
| JUnit 5 | Automated testing |
| Mockito | Service-layer unit testing |
| Postman | API testing |

## 3. Features

- Create support tickets with automatic ID and timestamps.
- Retrieve all tickets or retrieve an individual ticket.
- Filter tickets by status and priority.
- Update customer details, title, description, and priority.
- Enforce valid ticket lifecycle transitions.
- Restrict deletion to CLOSED tickets.
- Validate incoming requests.
- Return centralized, consistent error responses.
- Persist ticket data in MySQL.

### Ticket lifecycle

Allowed transitions:

`OPEN → IN_PROGRESS → RESOLVED → CLOSED`

Additional allowed transition:

`RESOLVED → IN_PROGRESS`

CLOSED is a terminal state.

## 4. Project Architecture

The application follows a layered Spring Boot architecture.

```text
src/
├── main/
│   ├── java/com/volna/support/
│   │   ├── config/
│   │   ├── controller/
│   │   │   └── TicketController.java
│   │   ├── dto/
│   │   │   ├── CreateTicketRequest.java
│   │   │   ├── UpdateTicketRequest.java
│   │   │   ├── UpdateTicketStatusRequest.java
│   │   │   └── TicketResponse.java
│   │   ├── entity/
│   │   │   ├── Ticket.java
│   │   │   ├── Priority.java
│   │   │   └── TicketStatus.java
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── ResourceNotFoundException.java
│   │   │   ├── InvalidTicketStateException.java
│   │   │   └── TicketDeletionNotAllowedException.java
│   │   ├── repository/
│   │   │   └── TicketRepository.java
│   │   ├── service/
│   │   │   └── TicketService.java
│   │   └── TicketManagementApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/volna/support/
        ├── TicketManagementApplicationTests.java
        ├── TicketRepositoryIntegrationTest.java
        └── service/
            └── TicketServiceTest.java
```

### Layer responsibilities

- **Controller:** Handles HTTP requests and responses.
- **Service:** Implements ticket business rules and transaction management.
- **Repository:** Performs database operations using Spring Data JPA.
- **Entity:** Defines the ticket database model and enums.
- **DTO:** Controls request validation and response structure.
- **Exception:** Centralizes API exception handling.

Constructor injection is used for dependencies.

## 5. Ticket Data Model

| Field | Description |
|---|---|
| id | Auto-generated unique identifier |
| customerName | Required customer name |
| customerEmail | Required valid email |
| title | Required, 5–120 characters |
| description | Required, 10–2000 characters |
| priority | LOW, MEDIUM, HIGH |
| status | OPEN, IN_PROGRESS, RESOLVED, CLOSED |
| createdAt | Automatically populated |
| updatedAt | Automatically maintained |

New tickets always start with OPEN status. IDs and timestamps are not accepted from clients.

## 6. Prerequisites

Install the following:

- JDK 17 or later
- Apache Maven 3.9+
- MySQL Server 8.0+
- Git
- Postman or an equivalent REST client

The implementation was developed and verified using Java 24.0.1, Maven 3.9.6, and MySQL 8.0.42.

## 7. Database Setup

Start your local MySQL server and create the database:

```sql
CREATE DATABASE ticket_management;
```

The application uses Hibernate schema generation with `ddl-auto=update` for local development.

## 8. Environment Configuration

Database credentials are supplied through environment variables.

The application reads:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

### Windows PowerShell

Set the variables in the terminal where you will run Maven:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/ticket_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="YOUR_MYSQL_PASSWORD"
```

Replace the password placeholder with your local MySQL password.

Do not commit actual credentials or local environment files.

### Application configuration

`src/main/resources/application.properties`:

```properties
spring.application.name=ticket-management

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.open-in-view=false
```

## 9. Running the Application

Clone the repository and navigate to the project directory.

Run the automated tests:

```bash
mvn clean test
```

Build the application:

```bash
mvn clean package
```

Start the application:

```bash
mvn spring-boot:run
```

The API runs locally at:

`http://localhost:8080`

Base endpoint:

`http://localhost:8080/api/tickets`

## 10. REST API Endpoints

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/api/tickets` | Create a ticket | 201 |
| GET | `/api/tickets` | Retrieve all tickets | 200 |
| GET | `/api/tickets/{id}` | Retrieve a ticket by ID | 200 |
| PUT | `/api/tickets/{id}` | Update ticket details | 200 |
| PATCH | `/api/tickets/{id}/status` | Update ticket status | 200 |
| DELETE | `/api/tickets/{id}` | Delete a CLOSED ticket | 204 |

### Create a ticket

`POST /api/tickets`

Request:

```json
{
  "customerName": "Demo Customer",
  "customerEmail": "customer@example.com",
  "title": "Unable to login",
  "description": "Unable to access the customer dashboard.",
  "priority": "HIGH"
}
```

A newly created ticket receives OPEN status automatically.

### Retrieve tickets

`GET /api/tickets`

Retrieve an individual ticket:

`GET /api/tickets/1`

### Filter tickets

Filter by status:

`GET /api/tickets?status=OPEN`

Filter by priority:

`GET /api/tickets?priority=HIGH`

Apply both filters:

`GET /api/tickets?status=OPEN&priority=HIGH`

When no tickets match, the API returns an empty array.

### Update ticket details

`PUT /api/tickets/1`

Request:

```json
{
  "customerName": "Demo Customer",
  "customerEmail": "updated@example.com",
  "title": "Account login issue",
  "description": "Customer is unable to access the account.",
  "priority": "MEDIUM"
}
```

The existing ticket status is preserved.

### Update ticket status

`PATCH /api/tickets/1/status`

Request:

```json
{
  "status": "IN_PROGRESS"
}
```

Only permitted lifecycle transitions are accepted.

### Delete a ticket

`DELETE /api/tickets/1`

Only tickets with CLOSED status can be deleted.

## 11. Error Handling

The application uses centralized exception handling.

| HTTP status | Scenario |
|---|---|
| 400 Bad Request | Invalid input, validation failure, or invalid enum value |
| 404 Not Found | Ticket ID does not exist |
| 409 Conflict | Invalid status transition or deletion of a non-CLOSED ticket |

Example validation response:

```json
{
  "customerEmail": "Please provide a valid email address"
}
```

Example invalid transition response:

```json
{
  "error": "Invalid ticket status transition from IN_PROGRESS to CLOSED"
}
```

## 12. Automated Testing

The project includes:

- JUnit 5 tests.
- Mockito-based service-layer unit tests.
- A Spring Boot application context test.
- A MySQL-backed repository integration test.

Run all tests:

```bash
mvn clean test
```

### Verified test results

**Latest recorded result: 10 tests passed, 0 failures, 0 errors.**

Coverage includes:

- Ticket creation and default status.
- Ticket retrieval and missing ticket handling.
- Ticket updates while preserving status.
- Valid and invalid status transitions.
- Closed-ticket deletion.
- Rejection of deletion for non-CLOSED tickets.
- Database persistence and retrieval through MySQL.

## 13. API Testing Collection

API requests were manually tested using Postman.

The Postman collection will be maintained in the project repository for repeatable API verification.

## 14. Git Workflow

Development is performed on:

`feature/VT-ENG-JAVA-001`

The intended integration branch is:

`develop`

Push the feature branch and open a pull request targeting `develop`. Do not push directly to `main` or merge the pull request without approval.

Use meaningful commit messages, for example:

```text
feat: implement ticket creation and retrieval
feat: enforce ticket lifecycle transitions
test: add service and database integration tests
docs: document setup and API usage
```

## 15. Known Limitations

- The application is intended for local development and demonstration.
- Authentication and authorization are not implemented.
- Pagination and sorting are not implemented.
- Hibernate schema auto-update is configured for local development, not production database migrations.
- The application is not intended to be publicly exposed.

## 16. Final Handover

The handover includes:

- Spring Boot application source code.
- MySQL database integration.
- REST API endpoints.
- Centralized exception handling.
- Automated unit and integration tests.
- Setup and API documentation.
- Postman collection.
- Feature branch and pull request for review.

**Volna Technologies — Internal engineering assignment. Do not distribute company source code or internal materials externally without authorization.**