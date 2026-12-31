
# DietCok — Calorie & Nutrition Tracker (Spring Boot)

DietCok is a full-stack web application designed to track daily calorie and macronutrient intake, manage personalized nutrition goals and monitor nutritional progress through daily, weekly and monthly reports.

Built with Java 17, Spring Boot and MySQL, the project focuses on software testing, quality assurance, secure application development and measurable performance improvements.

Originally developed as an academic software testing project, DietCok was subsequently enhanced with REST APIs, automated browser testing, database migrations, query optimization and containerized execution.

## Application Preview

### Monthly Nutrition Dashboard

![Monthly Nutrition Dashboard](docs/screenshots/dashboard.png)

### Daily Nutrition & Meal Tracking

![Daily Nutrition and Meal Tracking](docs/screenshots/daily-view.png)

### Weekly Reports & Responsive Design

| Weekly Nutrition Report | Mobile View |
| :---: | :---: |
| [![Weekly Nutrition Report](docs/screenshots/weekly-report.png)](docs/screenshots/weekly-report.png) | <img src="docs/screenshots/phone-weekly.png" alt="Mobile Weekly Report" width="220"> |

### Authentication

![Login Screen](docs/screenshots/login.png)

The application previews use sample nutrition data. The login screen is shared with the ASP.NET Core implementation of DietCok.

## Key Features

| Feature | Description |
| --- | --- |
| Monthly Dashboard | Calendar-based nutrition tracking with color-coded calorie goal indicators |
| Daily Nutrition Tracking | Automatic calorie, protein, carbohydrate and fat calculations |
| Meal Management | Food consumption tracking, editing and deletion across four meal categories |
| Weekly Reports | Calorie and macronutrient charts with personalized goal indicators |
| Custom Foods | User-specific food creation and management |
| Personalized Goals | Configurable daily calorie and macronutrient targets |
| User Management | Registration, authentication, logout and user-specific nutrition records |
| REST API | Authenticated food search and consumption management |
| Responsive Design | Desktop and mobile layouts |
| Security | Spring Security, BCrypt, input validation and failed-login protection |
| Quality Assurance | Automated unit, integration, API, UI, E2E and regression testing |

## Technology Stack

| Layer | Technologies |
| --- | --- |
| Backend | Java 17, Spring Boot 4.2, Spring MVC |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Architecture | Layered Architecture, Dependency Injection, MVC |
| Data Access | Spring Data JPA, Hibernate |
| Database | MySQL 8.4, Flyway |
| Security | Spring Security, BCrypt, HTTP Basic Authentication, CSRF Protection |
| Unit & Integration Testing | JUnit, Mockito, Spring Boot Test |
| Web & Security Testing | MockMvc, Spring Security Test |
| API Testing | REST Assured |
| UI & E2E Testing | HtmlUnit, Selenium WebDriver, Page Object Model |
| Database Testing | Testcontainers |
| Code Coverage | JaCoCo |
| Performance Testing | Apache JMeter |
| Build & Infrastructure | Maven, Docker, Docker Compose |
| Continuous Integration | GitHub Actions |

## System Architecture

```mermaid
flowchart TD
    Web["Thymeleaf Web Interface"] --> Security["Spring Security"]
    API["REST API Clients"] --> Security

    Security --> MVC["MVC Controllers"]
    Security --> REST["REST Controllers"]

    MVC --> Service["Service Layer"]
    REST --> Service

    Service --> Repository["Spring Data JPA Repositories"]
    Repository --> DB[("MySQL 8.4")]

    Flyway["Flyway Migrations"] --> DB
```

The application follows a layered architecture that separates HTTP request handling, business logic and database access.

Controllers manage incoming requests, services handle nutrition calculations and application rules, and repositories provide persistence through Spring Data JPA.

Flyway manages database schema changes through versioned migrations.

## Software Testing & Quality Assurance

Implemented a multi-layer testing strategy covering business logic, database behavior, HTTP contracts, security and complete user workflows.

| Testing Level | Tools | Verification |
| --- | --- | --- |
| Unit Testing | JUnit, Mockito | Business rules, nutrition calculations and isolated components |
| Repository Testing | Spring Data JPA, Testcontainers | Database queries and persistence against real MySQL |
| Controller Testing | MockMvc | HTTP responses, input validation and request handling |
| Integration Testing | Spring Boot Test | Interactions between application layers |
| Security Testing | Spring Security Test | Authentication, authorization and user isolation |
| API Testing | REST Assured | HTTP contracts, response validation and error handling |
| UI Testing | HtmlUnit | Page rendering and form behavior |
| End-to-End Testing | Selenium WebDriver | Complete browser-based user workflows |
| Regression Testing | Automated Test Suite | Verification of existing functionality after changes |
| Performance Testing | Apache JMeter | Concurrent request behavior and response times |

### Testing Methodology

- Applied positive and negative test scenarios.
- Used Boundary Value Analysis (BVA) and Equivalence Partitioning (EP).
- Documented defects, expected results and actual behavior.
- Performed regression testing following defect fixes and application changes.
- Used isolated MySQL containers to ensure reproducible integration tests.

## End-to-End Testing

Implemented Selenium WebDriver tests using the Page Object Model to separate page interactions from test scenarios.

The automated browser suite covers nine user workflows:

1. User registration and successful login.
2. Rejected login with invalid credentials.
3. User logout.
4. Adding a food consumption entry.
5. Editing an existing consumption entry.
6. Deleting a consumption entry.
7. Recording a custom food.
8. Navigating from the weekly report to a daily record.
9. Updating the daily calorie goal.

Tests run in headless Chrome and capture screenshots when failures occur.

## Test Results & Code Coverage

The complete automated test suite was verified locally against MySQL 8.4, including REST API and Selenium browser tests.

| Verification | Result |
| --- | ---: |
| Automated Tests | **152/152 passed** |
| REST Assured API Tests | 35 passed |
| Selenium E2E Workflows | 9 passed |
| Repeated Selenium Executions | **72/72 passed** |

### JaCoCo Coverage

| Coverage Metric | Result |
| --- | ---: |
| Class Coverage | 97.73% |
| Method Coverage | 96.77% |
| Line Coverage | **86.40%** |
| Branch Coverage | **88.98%** |

Coverage was measured with the Selenium tests included.

## Performance & Query Optimization

Identified and resolved redundant database queries and the N+1 query problem in the daily nutrition dashboard.

The optimized implementation avoids repeatedly loading the same consumption records and fetching individual food entities separately.

### Apache JMeter Benchmark

Both implementations were evaluated using the same JMeter test plan, with 20 consumption entries per daily page and 10 concurrent users.

| Performance Metric | Before | After | Reduction |
| --- | ---: | ---: | ---: |
| SQL SELECT Statements per Page | 141 | 4 | **97.16%** |
| Average Response Time | 126.8 ms | 13.5 ms | **89.35%** |

The benchmark was performed on a development machine using MySQL 8.4 in Docker, before the upgrade to Spring Boot 4.2.

An automated integration test guards against query-count regressions by verifying that the number of SQL statements remains independent of the number of consumption entries.

[JMeter Performance Resources](performance/)

## REST API

The REST API provides authenticated access to food data and user-specific consumption records.

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/foods?name=chicken` | Search available and user-specific foods |
| GET | `/api/days/{yyyy-MM-dd}` | Retrieve daily nutrition totals, goals and meal entries |
| POST | `/api/consumptions` | Create a food consumption entry |
| DELETE | `/api/consumptions/{id}` | Delete an owned consumption entry |

API requests use HTTP Basic authentication with existing application accounts.

Validation, authorization and not-found errors follow the RFC 9457 Problem Details standard.

### Example Request

```bash
curl -u username:password \
  -H "Content-Type: application/json" \
  -d '{"foodId":1,"date":"2026-01-15","mealType":"LUNCH","grams":150}' \
  http://localhost:8080/api/consumptions
```

The API supports `BREAKFAST`, `LUNCH`, `DINNER` and `SNACK` meal types.

HTTPS is required when using HTTP Basic authentication outside local development.

## Security & Access Control

| Security Mechanism | Implementation |
| --- | --- |
| Web Authentication | Spring Security session-based authentication |
| API Authentication | HTTP Basic authentication |
| Password Security | BCrypt password hashing |
| CSRF Protection | Spring Security CSRF protection for web forms |
| Authorization | User-specific access to consumption records and custom foods |
| Failed-Login Protection | Shared login attempt limit across web and API authentication |
| Input Validation | Server-side form and API validation |
| Error Handling | Standardized RFC 9457 Problem Details responses |
| Production Configuration | Secure session cookies and HTTPS reverse proxy support |

The application limits failed authentication attempts to ten within a 15-minute window per client address. Further attempts return HTTP 429.

The rate limiter operates in memory and applies separately to each running application instance.

## Continuous Integration

GitHub Actions automatically validates application changes in a Java 17 and Maven environment.

The CI workflow includes:

- Maven build and automated test execution.
- MySQL integration testing through Testcontainers.
- Selenium end-to-end testing in headless Chrome.
- JaCoCo code coverage reporting.
- Validation on pushes and pull requests.

[GitHub Actions Workflows](.github/workflows/)

## Getting Started

### Prerequisites

For Docker-based execution:

- Docker Desktop or Docker Engine
- Docker Compose
- Git

For local execution:

- Java 17 or later
- MySQL
- Git

Maven Wrapper is included in the repository.

### 1. Clone the Repository

```bash
git clone https://github.com/mertugur44/dietcok-spring-boot-calorie-tracker.git
cd dietcok-spring-boot-calorie-tracker
```

### 2. Run with Docker Compose

```bash
docker compose up --build
```

Docker Compose starts the application together with its MySQL database, without requiring a separate local Java or MySQL installation.

Open the application:

[http://localhost:8080/login](http://localhost:8080/login)

### Alternative — Run with Local MySQL

Configure database access through environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/calorietracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=<your_mysql_password>
```

**Windows PowerShell**

```powershell
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**

```bash
export DB_PASSWORD=your_mysql_password
./mvnw spring-boot:run
```

Flyway automatically creates and updates the database schema using versioned migrations under `src/main/resources/db/migration`.

Back up existing database records before upgrading an older installation.

### Run Automated Tests

Docker must be running. Integration tests provision an isolated MySQL container rather than using the application's local database.

**Windows**

```powershell
.\mvnw.cmd test
```

**macOS / Linux**

```bash
./mvnw test
```

### Run Selenium End-to-End Tests

Selenium tests require Google Chrome, Docker and internet access. They are disabled by default and must be explicitly enabled.

**Windows**

```powershell
.\mvnw.cmd test "-De2e=true" "-Dtest=*E2ETest"
```

**macOS / Linux**

```bash
./mvnw test -De2e=true "-Dtest=*E2ETest"
```

### Test Reports

| Report | Location |
| --- | --- |
| Maven Test Results | `target/surefire-reports/` |
| JaCoCo Coverage | `target/site/jacoco/index.html` |
| Selenium Failure Screenshots | `target/e2e-screenshots/` |

### Stop the Application

```bash
docker compose down
```

For local Maven execution, press `Ctrl+C` in the running terminal.

## Deployment Configuration

The Dockerfile builds an application image that runs as a non-root user.

For deployment, configure the following environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `SPRING_PROFILES_ACTIVE=prod`
- `PORT` — optional application port override

The production profile expects an HTTPS reverse proxy and enables secure session cookies.

## Project Report

The original academic project report documents the software testing methodology, test scenarios, defect records, regression checks and code coverage analysis.

Its historical test counts and coverage measurements differ from the current application results presented above.

[View the Original DietCok Software Testing Report (PDF)](DietCok_Test_Raporu.pdf)

## Related Project

DietCok also has a C# and ASP.NET Core implementation of the same nutrition tracking application.

While the Spring Boot implementation emphasizes software testing, quality assurance and application performance, the ASP.NET Core implementation focuses on SQL Server performance optimization, database engineering and SSIS-based ETL processes.

[DietCok — ASP.NET Core Calorie Tracker](https://github.com/mertugur44/dietcok-aspnet-core-calorie-tracker)

## Contributors

- [Mert Uğur](https://github.com/mertugur44)
- Tolga Uslu
