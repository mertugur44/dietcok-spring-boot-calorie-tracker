# DietCok – Calorie and Nutrition Tracker (Spring Boot)

**DietCok** is a web-based calorie and nutrition tracking application that allows users to set daily nutritional targets, track their meals, and monitor calorie and macronutrient intake through daily and monthly views.

The application is built with **Java, Spring Boot, and MySQL**, with a focus on software testing, quality assurance, security, and regression validation.

Users can record their food consumption across breakfast, lunch, dinner, and snacks. The application automatically calculates daily nutritional totals and compares them with personal targets.

## Screenshots

| Monthly overview | Daily view |
| --- | --- |
| ![Monthly calendar with daily calories and goal status](docs/screenshots/dashboard.png) | ![Meals, amounts and totals of one day](docs/screenshots/daily-view.png) |

| Weekly report | On a phone |
| --- | --- |
| ![Weekly calorie and macronutrient charts with goal lines](docs/screenshots/weekly-report.png) | <img src="docs/screenshots/phone-weekly.png" alt="Weekly report on a phone screen" width="300"> |

The screenshots show generated sample data.

## Key Features

- User registration and login
- Authentication with Spring Security
- BCrypt password hashing
- Personalized calorie and macronutrient targets
- Meal-based food tracking
- Food search and selection
- Automatic calorie, protein, carbohydrate, and fat calculations
- Comparison of nutritional intake against personal targets
- Historical nutrition records through a calendar interface
- Monthly calorie and macronutrient summaries
- Profile and nutrition target management
- Food entry editing and deletion, with amounts in grams
- Custom foods visible only to the user who added them
- Weekly report with calorie and macronutrient charts
- User-specific access control
- Limit on failed login attempts, shared by the login form and the API
- Layout for desktop and phone screens
- Server-side form and input validation
- REST API for searching foods and managing consumptions

## Technology Stack

| Area | Technologies |
| --- | --- |
| Backend | Java 17, Spring Boot 4.2, Spring MVC |
| Data Access | Spring Data JPA |
| Security | Spring Security, BCrypt |
| Frontend | Thymeleaf |
| Database | MySQL |
| Schema Migrations | Flyway |
| Unit and Integration Testing | JUnit, Mockito, Spring Boot Test |
| Web and Security Testing | MockMvc, Spring Security Test |
| Test Database | MySQL 8.4 with Testcontainers |
| REST API Testing | REST Assured |
| UI and E2E Testing | HtmlUnit, Selenium WebDriver |
| Code Coverage | JaCoCo |
| Load Testing | Apache JMeter |
| Build Management | Maven |
| Containers | Docker, Docker Compose |
| Continuous Integration | GitHub Actions |

## System Architecture

The application follows a layered architecture based on **Controller, Service, and Repository** components.

```text
User Interface (Thymeleaf)
             ↓
        Controller
             ↓
          Service
             ↓
        Repository
             ↓
       MySQL Database
```

Controllers handle incoming requests, services manage business logic, and repositories provide database access through Spring Data JPA.

## Software Testing and Quality Assurance

The project applies multiple testing levels and techniques to validate business logic, data access, security, user interface behavior, and complete application workflows.

| Testing Area | Purpose / Tools |
| --- | --- |
| Unit Testing | Tests individual components using JUnit and Mockito |
| Service Testing | Validates business logic while isolating dependencies with Mockito |
| Repository Testing | Verifies persistence behavior against a real MySQL database started by Testcontainers |
| Controller Testing | Validates HTTP requests, responses, and input handling with MockMvc |
| Integration Testing | Verifies interactions between application layers |
| Security Testing | Tests authentication, authorization, and protected application behavior |
| API Testing | Verifies the REST API over HTTP, including security and error responses, with REST Assured |
| UI Testing | Validates page-level behavior with HtmlUnit |
| End-to-End Testing | Verifies complete user flows in a real browser using Selenium WebDriver |
| Regression Testing | Re-executes existing test scenarios after application changes |

The testing process also incorporates:

- Positive and negative test scenarios
- Boundary Value Analysis (BVA)
- Equivalence Partitioning (EP)
- Defect reporting
- Regression validation

## Test Results

**152 automated tests** pass locally against MySQL 8.4, including 35 REST API tests and nine Selenium user flows.

Code coverage was measured with **JaCoCo**, with the Selenium tests included:

| Coverage Metric | Result |
| --- | ---: |
| Class Coverage | **97.73%** |
| Method Coverage | **96.77%** |
| Line Coverage | **86.40%** |
| Branch Coverage | **88.98%** |

### Query Optimization

The daily page used to load the same records several times and fetch every food separately (N+1). Both versions were measured with the same JMeter plan:

| Daily page with 20 entries | Before | After |
| --- | ---: | ---: |
| `SELECT` statements per page | 141 | 4 |
| Average response time | 126.8 ms | 13.5 ms |

Measured on one development machine with MySQL 8.4 in Docker and 10 concurrent users, before the upgrade to Spring Boot 4.2. An integration test keeps the number of statements independent of the number of entries.

## Continuous Integration

**GitHub Actions** automatically validates application changes in a Java 17 and Maven environment.

The CI workflow includes:

- Maven build execution
- Automated test execution
- Selenium end-to-end tests in headless Chrome
- JaCoCo code coverage reporting
- Validation on push and pull request events

Workflow configurations are located under `.github/workflows/`.

## Running the Application

### Requirements

- Java 17 or later
- MySQL
- Docker (for running the tests, or the application with Docker Compose)
- Git

Clone the repository:

```bash
git clone https://github.com/mertugur44/dietcok-spring-boot-calorie-tracker.git
cd dietcok-spring-boot-calorie-tracker
```

### Docker Compose

Starts the application together with its own MySQL database, without installing Java or MySQL:

```bash
docker compose up --build
```

### Local MySQL

Database connection settings can be configured through environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/calorietracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=<your_mysql_password>
```

#### Windows CMD

```cmd
set DB_PASSWORD=your_mysql_password
mvnw.cmd spring-boot:run
```

#### PowerShell

```powershell
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

#### macOS / Linux

```bash
export DB_PASSWORD=your_mysql_password
./mvnw spring-boot:run
```

After startup, the application is available at:

```text
http://localhost:8080/login
```

### Database Schema

Flyway creates and updates the schema on startup from `src/main/resources/db/migration`. A database created by an earlier version of DietCok is treated as schema version 1, and only newer migrations are applied to it. Back up existing data before upgrading.

### Deployment

The `Dockerfile` builds an image that runs as a non-root user. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `SPRING_PROFILES_ACTIVE=prod`; the port can be changed with `PORT`. The `prod` profile expects an HTTPS reverse proxy: it marks the session cookie as secure and reads the client address from the proxy headers. Failed logins are counted in memory, so the limit applies to each running instance separately.

## REST API

The API uses the same accounts as the web application, with HTTP Basic authentication on every request. Use HTTPS outside local development, because HTTP Basic does not encrypt the password.

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| `GET` | `/api/foods?name=çorba` | Lists foods, including your own, optionally filtered by name; values are per 100 g | `200` |
| `GET` | `/api/days/{yyyy-MM-dd}` | Daily totals, goal status and entries per meal | `200` |
| `POST` | `/api/consumptions` | Adds a food entry | `201` |
| `DELETE` | `/api/consumptions/{id}` | Deletes one of your own entries | `204` |

```bash
curl -u username:password -H "Content-Type: application/json" \
  -d '{"foodId": 1, "date": "2026-01-15", "mealType": "LUNCH", "grams": 150}' \
  http://localhost:8080/api/consumptions
```

`mealType` is `BREAKFAST`, `LUNCH`, `DINNER` or `SNACK`. Validation, permission and not-found errors are returned as `application/problem+json` (RFC 9457); missing or wrong credentials return `401`, and `429` after ten failed logins from the same address within 15 minutes.

## Running Tests

Docker must be running: the tests start a disposable MySQL container and do not use your own database.

Run the standard automated test suite on Windows:

```powershell
.\mvnw.cmd test
```

On macOS or Linux:

```bash
./mvnw test
```

The JaCoCo coverage report is generated at:

```text
target/site/jacoco/index.html
```

### Selenium End-to-End Testing

The end-to-end tests use the **Page Object Model** and drive headless Chrome through nine user flows: registration and login, rejected login, logout, adding, editing and deleting a food entry, recording a custom food, opening a day from the weekly chart, and changing the calorie goal.

They need Google Chrome, Docker, and internet access, and are skipped unless enabled:

```bash
./mvnw test -De2e=true "-Dtest=*E2ETest"
```

A screenshot of every failed flow is saved to `target/e2e-screenshots/`. In GitHub Actions these tests run in a separate `e2e` job.

## Repository Structure

```text
.
├── src/
│   ├── main/
│   │   └── java/com/calorie/tracker/
│   │       ├── api/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── entity/
│   │       ├── exception/
│   │       ├── repository/
│   │       ├── security/
│   │       └── service/
│   └── test/
│       └── java/com/calorie/tracker/
├── .github/workflows/
├── docs/screenshots/
├── performance/
├── compose.yaml
├── Dockerfile
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## Project Report

The project report describes the original version of the project, so its test counts and coverage differ from the results above. It contains detailed documentation of the testing methodology, test scenarios, defect records, regression checks, and code coverage results.

[View the DietCok Test Report (PDF)](./DietCok_Test_Raporu.pdf)

## Related Project

DietCok also has a C# and ASP.NET Core implementation using Entity Framework Core, SQLite, and REST APIs.

[DietCok – ASP.NET Core Calorie Tracker](https://github.com/mertugur44/dietcok-aspnet-core-calorie-tracker)

## Contributors

- Mert Uğur
- Tolga Uslu
