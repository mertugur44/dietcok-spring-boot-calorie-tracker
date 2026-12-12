# DietCok

**DietCok** is a web-based calorie and nutrition tracking application developed as part of the **Software Quality Assurance and Testing** course at Istanbul Beykent University.

The project focuses not only on application development but also on applying multiple software testing techniques to a real-world web application. As a result, **software testing, quality assurance, security, and regression validation** are core parts of the project.

## About the Project

DietCok allows users to register, define daily calorie and macronutrient targets, add foods to their meals, and review their nutritional intake for previous days.

Breakfast, lunch, dinner, and snacks are tracked separately. The application automatically calculates daily totals for calories, protein, carbohydrates, and fat.

## Key Features

- User registration and login
- Authentication with Spring Security
- Password hashing with BCrypt
- Daily calorie and macronutrient targets
- Meal-based food tracking
- Automatic calorie and macronutrient calculations
- Food search and selection
- Historical tracking through a calendar interface
- Monthly calorie and macronutrient summaries
- Profile and target management
- Food entry deletion
- User-specific access control
- Server-side form and input validation

## Technology Stack

| Area | Technologies |
| --- | --- |
| Backend | Java 17, Spring Boot 3.2, Spring MVC |
| Data Access | Spring Data JPA |
| Security | Spring Security, BCrypt |
| Frontend | Thymeleaf |
| Database | MySQL |
| Unit & Integration Testing | JUnit 5, Mockito, Spring Boot Test |
| Web & Security Testing | MockMvc, Spring Security Test |
| Test Database | H2 In-Memory Database |
| UI & E2E Testing | HtmlUnit, Selenium WebDriver |
| Code Coverage | JaCoCo |
| Continuous Integration | GitHub Actions |

## Architecture

The application follows a layered architecture based on **Controller, Service, and Repository** components.

```text
Controller -> Service -> Repository -> Database
```

The main source code is organized under:

```text
src/main/java/com/calorie/tracker/
├── config
├── controller
├── entity
├── repository
├── security
└── service
```

Tests are located under:

```text
src/test/java/com/calorie/tracker/
```

and are organized according to their respective testing responsibilities.

## Software Testing and Quality Assurance

Because DietCok was developed for a Software Quality Assurance and Testing course, testing was treated as a core part of the development process rather than as a separate final step.

The project applies multiple testing levels and techniques to verify application behavior, data access, security, and user flows.

| Testing Area | Purpose / Tools |
| --- | --- |
| Unit Testing | Tests individual components in isolation using JUnit 5 and Mockito |
| Service Testing | Verifies business logic while isolating dependencies with Mockito |
| Repository Testing | Validates persistence behavior using an H2 in-memory database |
| Controller Testing | Tests HTTP requests, responses, validation, and controller behavior with MockMvc |
| Integration Testing | Verifies interactions between multiple application layers |
| Security Testing | Tests authentication, authorization, and protected application behavior |
| UI Testing | Validates page-level behavior with HtmlUnit |
| End-to-End Testing | Verifies complete user flows in a real browser using Selenium WebDriver |
| Regression Testing | Re-runs existing test scenarios after application changes |

The testing process also includes:

- Positive and negative test scenarios
- Boundary Value Analysis
- Equivalence Partitioning
- Defect reporting
- Regression controls

## Test Results

A total of **40 automated tests** were implemented for the project.

Code coverage was measured with **JaCoCo**.

| Coverage Metric | Result |
| --- | ---: |
| Class Coverage | **93.75%** |
| Method Coverage | **73.48%** |
| Line Coverage | **70.72%** |
| Branch Coverage | **16.54%** |

Detailed testing procedures, scenarios, defect records, regression checks, and coverage results are documented in the project report.

## Continuous Integration

**GitHub Actions** is used to automatically execute tests when the repository is updated.

The CI workflow is configured to run in a **Java 17 and Maven** environment. Automated tests are triggered on push and pull request events, and JaCoCo coverage reports are generated as part of the process.

Workflow files are located under:

```text
.github/workflows/
```

## Running the Application

### Requirements

- Java 17 or later
- MySQL

Database connection settings can be provided through environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/calorietracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=<your_mysql_password>
```

### Windows CMD

```bash
set DB_PASSWORD=your_mysql_password
mvnw.cmd spring-boot:run
```

### PowerShell

```powershell
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
export DB_PASSWORD=your_mysql_password
./mvnw spring-boot:run
```

After the application starts, the login page is available at:

```text
http://localhost:8080/login
```

## Running the Tests

To run the standard automated test suite:

```bash
./mvnw test
```

On Windows:

```bash
mvnw.cmd test
```

After the tests complete, the JaCoCo coverage report is generated at:

```text
target/site/jacoco/index.html
```

## Selenium End-to-End Test

The Selenium test uses a real browser and is therefore excluded from the standard automated test run.

If Google Chrome is installed, the E2E test can be executed separately with:

```bash
./mvnw -De2e=true -Dtest=SeleniumE2ETest test
```

## Project Report

The project report provides detailed documentation of the testing process, test techniques, test scenarios, defect records, regression checks, and code coverage results.

📄 [View the DietCok Test Report](./DietCok_Test_Raporu.pdf)

## Contributors

- Mert Uğur
- Tolga Uslu
