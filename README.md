# Enterprise Resource Planning System

A comprehensive Spring Boot-based backend application for enterprise resource planning, focusing on employee management, project tracking, contract administration, and financial planning.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Database](#database)
- [Docker Support](#docker-support)
- [Project Structure](#project-structure)
- [Security](#security)

## Features

- **Employee Management**: Track employee information, contracts, and work assignments
- **Project Management**: Create and manage projects with financial tracking
- **Assignment Management**: Assign employees to projects with tariff and workload management
- **Contract Management**: Handle employee contracts with expiration tracking
- **Performance Bonuses**: Calculate and manage performance-based bonuses
- **Position Management**: Define project positions and allocate resources
- **User Authentication**: JWT access/refresh tokens, logout, and password reset
- **Financial Planning**: Track total amount spent and allocated per project
- **Automated Status Updates**: Scheduled tasks for project status and contract expiration tracking
- **Input Validation**: Validate request fields that declare constraints
- **CORS Support**: Cross-origin resource sharing configuration
- **Swagger UI**: Interactive API documentation

## Tech Stack

- **Java 21**
- **Spring Boot 3.3.5**
- **Spring Data JPA**
- **Spring Security with JWT**
- **Jakarta Persistence API**
- **Lombok**
- **Flyway** - Database migrations
- **PostgreSQL**
- **Docker & Docker Compose**
- **Maven**
- **Swagger/OpenAPI** - API documentation

## Prerequisites

- Java 21
- PostgreSQL (the Docker Compose setup uses PostgreSQL 17)
- Docker & Docker Compose (optional, for containerized deployment)
- The included Maven Wrapper (no separate Maven installation required)

## Installation

### 1. Clone the Repository

```bash
git clone https://github.com/Dan21198/ERPSystemBackend.git RPR1BE
cd RPR1BE
```

### 2. Configure Environment Variables

Copy the example environment file:

```bash
cp .env.example .env
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Edit `.env` with your database credentials, mail settings, and a valid JWT signing key. Generate a Base64-encoded 32-byte key, for example with `openssl rand -base64 32`. Do not use a fixed example key in production.

Docker Compose reads `.env` for variable substitution and connects the backend to PostgreSQL using the `postgres` service name. For running the application directly on your host, set the same variables in your shell or IDE run configuration and set `DB_HOST=localhost`. Spring/Maven does not load a `.env` file automatically.

### 3. Build the Project

```bash
./mvnw clean package
```

On Windows:
```bash
mvnw.cmd clean package
```

To run tests without packaging:

```bash
./mvnw test
```

On Windows, use `mvnw.cmd test`.

The PostgreSQL Testcontainers test requires Docker; it is skipped when Docker is unavailable.

### 4. Database Setup (Manual Setup)

Create a PostgreSQL database:

```sql
CREATE ROLE rpr1_user LOGIN PASSWORD 'your_password';
CREATE DATABASE rpr1_db OWNER rpr1_user;
\connect rpr1_db
GRANT USAGE, CREATE ON SCHEMA public TO rpr1_user;
```

## Configuration

`src/main/resources/application.properties` reads the following environment variables:

| Variable | Purpose |
|---|---|
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | PostgreSQL database and credentials |
| `DB_HOST`, `DB_PORT` | Database address (`postgres` in Compose, typically `localhost` for a host run) |
| `JWT_SECRET` | Base64-encoded signing key containing at least 32 bytes |
| `JWT_EXPIRATION`, `JWT_REFRESH_EXPIRATION` | Access- and refresh-token lifetimes in milliseconds |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP connection settings |

These variables are required for application startup. The API controllers already include the `/api/v1` prefix; do not add a servlet context path that duplicates it.

## Running the Application

### Using Maven

```bash
./mvnw spring-boot:run
```

### Using Java

```bash
java -jar target/RPR1-0.0.1-SNAPSHOT.jar
```

### Using Docker Compose

```bash
docker compose up -d --build
```

The application will be available at `http://localhost:8080`. To include source changes in a running Compose service, rebuild the backend image; restarting the container alone does not rebuild it.

## API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### Main Endpoints

All paths below are relative to `http://localhost:8080/api/v1`. Resource endpoints require a bearer access token; `/auth/signup`, `/auth/login`, and `/auth/refresh` are public.

#### Authentication
- `POST /auth/signup` - Register a user
- `POST /auth/login` - Authenticate; returns access and refresh tokens
- `POST /auth/refresh` - Exchange a valid refresh token
- `POST /auth/logout` - Revoke the bearer token; requires `Authorization`
- `POST /auth/reset-password` - Change the authenticated user's password

#### Employees
- `GET /employees` - List all employees
- `POST /employees` - Create new employee
- `GET /employees/{id}` - Get employee details
- `PUT /employees/{id}` - Update employee
- `DELETE /employees/{id}` - Delete employee
- `GET /employees/name-search?firstName=...&lastName=...` - Search by either name (at least one is required)
- `GET /employees/by-salary?order=asc|desc` - Sort by gross salary; defaults to `asc`

#### Projects
- `GET /projects` - List all projects
- `POST /projects` - Create new project
- `GET /projects/{id}` - Get project details
- `PUT /projects/{id}` - Update project
- `DELETE /projects/{id}` - Delete project
- `GET /projects/search/code/{projectCode}` - Search by project code
- `GET /projects/search/name/{projectName}` - Case-insensitive project-name search; URL-encode spaces
- `GET /projects/search/status/{status}` - Filter by status (`NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`, `SUSTAINABILITY`)
- `GET /projects/sort/start-date/asc|desc` - Sort by start date
- `GET /projects/sort/end-date/asc|desc` - Sort by end date

#### Assignments
- `GET /assignments` - List all assignments
- `POST /assignments` - Create new assignment
- `GET /assignments/{id}` - Get assignment details
- `PUT /assignments/{id}` - Update assignment
- `DELETE /assignments/{id}` - Delete assignment
- `POST /assignments/assign-tariff-and-employee` - Assign an employee and tariff
- `PUT /assignments/{id}/deactivate` - Deactivate an assignment

#### Contracts
- `GET /contracts` - List all contracts
- `POST /contracts` - Create new contract
- `GET /contracts/{id}` - Get contract details
- `PUT /contracts/{id}` - Update contract
- `DELETE /contracts/{id}` - Delete a contract

#### Positions
- `GET /positions` - List all positions
- `POST /positions` - Create new position
- `GET /positions/{id}` - Get position details
- `PUT /positions/{id}` - Update position
- `DELETE /positions/{id}` - Delete a position
- `GET /positions/{id}/employees` - List employees assigned to a position

#### Performance Bonuses
- `POST /assignments/{assignmentId}/bonuses` - Add a bonus
- `PUT /assignments/{assignmentId}/bonuses/{bonusId}` - Update a bonus
- `DELETE /assignments/{assignmentId}/bonuses/{bonusId}` - Remove a bonus
- `PUT /assignments/{assignmentId}/bonuses/{bonusId}/activate` - Activate a bonus
- `PUT /assignments/{assignmentId}/bonuses/{bonusId}/deactivate` - Deactivate a bonus

#### Tariffs
- `GET /tariffs` - List all tariffs
- `POST /tariffs` - Create a new tariff
- `GET /tariffs/{id}` - Get tariff details
- `PUT /tariffs/{id}` - Update a tariff
- `DELETE /tariffs/{id}` - Delete a tariff

### Example Request

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "userDefinedId": "EMP001",
    "firstName": "John",
    "lastName": "Doe",
    "titleBeforeName": "Mr.",
    "titleAfterName": "PhD",
    "contractStart": "2026-01-01",
    "contractEnd": "2027-12-31",
    "workloadPercentage": 100.0
  }'
```

## Database

### Migrations

Database migrations are managed using Flyway. Migration files are located in:
- `src/main/resources/db/migration/`

For a direct Spring Boot run, Flyway applies migrations on startup. Docker Compose runs a separate Flyway container before starting the backend and disables Spring Boot's Flyway runner in the backend container.

### Database Schema

Key entities:
- `app_user` - User accounts with authentication
- `employee` - Employee information with contract details
- `project` - Project definitions with financial tracking
- `position` - Project positions and resource allocation
- `assignment` - Employee assignments to positions
- `contract` - Employment contracts
- `tariff` - Salary tariff information
- `performance_bonus` - Performance-based bonuses
- `jwt_blacklist` - Token blacklist for logout

## Docker Support

### Running with Docker Compose

```bash
docker compose up -d --build
```

This will start:
- PostgreSQL 17 database (port 5432)
- Flyway migration job
- Spring Boot application (port 8080)

The backend waits for PostgreSQL to become healthy and for the Flyway migration job to finish. After source changes, use `docker compose up -d --build backend`; restarting a container alone does not rebuild its image.

### Building Docker Image

```bash
docker build -t rpr1be:latest .
```

The Dockerfile builds the application with tests skipped; run the Maven test command separately before building.

### Running as Container

```bash
docker run -p 8080:8080 --env-file .env -e DB_HOST=host.docker.internal rpr1be:latest
```

This example assumes Docker Desktop and a PostgreSQL server running on the host. For other setups, set `DB_HOST` to a hostname reachable from the container. The `.env.example` value `DB_HOST=postgres` resolves only on a network that includes the Compose PostgreSQL service. The database must already be running; Docker Compose is the recommended setup.

## Project Structure

```
RPR1BE/
├── src/main/java/osu/
│   ├── Rpr1Application.java           # Main application class
│   ├── assignment/                    # Assignment management
│   │   ├── component/                 # Scheduled tasks
│   │   ├── controller/                # REST endpoints
│   │   ├── mapper/                    # DTO mapping
│   │   ├── model/                     # Entity and DTO classes
│   │   ├── repository/                # Database access
│   │   └── service/                   # Business logic
│   ├── auth/                          # Authentication & JWT
│   │   ├── controller/
│   │   ├── model/
│   │   ├── repository/
│   │   └── service/
│   ├── config/                        # Spring configuration
│   ├── contract/                      # Contract management
│   ├── employee/                      # Employee management
│   ├── exception/                     # Global exception handling
│   ├── performanceBonus/              # Performance bonus management
│   ├── position/                      # Position management
│   ├── project/                       # Project management
│   ├── tariff/                        # Tariff management
│   └── user/                          # User management
├── src/main/resources/
│   ├── application.properties         # Spring configuration
│   └── db/migration/                  # Flyway SQL migrations
│       ├── V1__baseline.sql
│       ├── V2__.sql
│       ├── V3__Insert_reference_data_with_user6.sql
│       ├── V4__.sql
│       ├── V5__.sql
│       └── V6__financial_columns_to_numeric.sql
├── src/test/
│   └── java/osu/                      # Unit and integration tests
├── .env.example                       # Environment variables template
├── .gitignore                         # Git ignore rules
├── pom.xml                            # Maven configuration
├── Dockerfile                         # Docker image configuration
├── docker-compose.yml                 # Docker Compose configuration
├── mvnw & mvnw.cmd                    # Maven wrapper
└── README.md                          # This file
```

## Security

- JWT tokens are used for authentication
- Passwords are hashed before storage
- CORS is configured for local development origins; update allowed origins before deployment
- DTO input fields with validation constraints are validated
- SQL injection is prevented using parameterized queries (JPA)

### Important Security Notes

- Change JWT_SECRET in production
- Use HTTPS in production
- Keep dependencies updated
- Enable database connection encryption
- Use strong passwords for database users
