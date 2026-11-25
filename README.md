 <a id="top"></a>
# 🔴 Redis Integration Testing Framework

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-green?logo=springboot)
![Redis](https://img.shields.io/badge/Redis-7-red?logo=redis)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue?logo=postgresql)
![TestNG](https://img.shields.io/badge/TestNG-testing-red)
![REST Assured](https://img.shields.io/badge/REST%20Assured-API%20Testing-green)
![Testcontainers](https://img.shields.io/badge/Testcontainers-integration%20testing-blue?logo=docker)
![Maven](https://img.shields.io/badge/Maven-multi--module-blue?logo=apachemaven)

> **Note 1:** This project is organized as a Maven multi-module project, with a Spring Boot backend serving as the Application Under Test (AUT) and a dedicated integration testing module.

> **Note 2:** Some reusable framework components are maintained and included as a local JAR dependency.

> **Note 3:** This project is part of my personal QA Automation portfolio.

## Table of Contents 

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Framework Features](#framework-features)
- [Framework Architecture](#framework-architecture)
- [Test Execution](#test-execution)
- [Reports and Logging](#reports-and-logging)
- [Conclusion](#conclusion)

---

## 📖 Overview

The **Redis Integration Testing Framework** is built using Java, Spring Boot, TestNG, REST Assured, Maven, Testcontainers, and Extent Reports.

The project is designed to automate integration tests for Redis caching functionality in a Spring Boot eCommerce backend application.

The backend acts as the **Application Under Test (AUT)** and uses PostgreSQL for persistent data storage and Redis as its caching layer.

The framework verifies the interaction between the REST API, PostgreSQL database, and Redis cache, focusing on cache behavior, data consistency, and cache expiration.

The following scenarios are covered:

- Cache Miss
- Cache Hit
- Cache Invalidation
- Cache Expiration

**Application Under Test:** Spring Boot eCommerce Backend

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Programming language |
| Spring Boot | Backend application and REST API |
| Spring Data JPA / Hibernate | Database access and ORM |
| PostgreSQL | Persistent data storage |
| Redis | Application caching |
| TestNG | Test execution, test organization, and assertions |
| REST Assured | REST API testing |
| Testcontainers | Managing isolated PostgreSQL and Redis containers |
| Maven | Dependency and build management |
| Maven Multi-Module | Project organization and module management |
| Extent Reports | Test execution reporting |
| Docker | Container runtime |
| Jackson | JSON serialization and deserialization |

---

## ✨ Framework Features

- **Cache Miss Testing:** Verify that products are retrieved from PostgreSQL and stored in Redis when they are not already cached.
- **Cache Hit Testing:** Verify that subsequent product retrievals use cached data without executing additional SQL queries.
- **Cache Invalidation:** Verify that cached entries are evicted after product updates and deletions.
- **Cache Expiration:** Verify that cached products have a valid TTL and that the configured expiration time is respected.
- **Database Integration:** Validate the interaction between the Redis cache and PostgreSQL database.
- **SQL Query Verification:** Use Hibernate Statistics to monitor SQL statement execution and verify cache hit behavior.
- **Isolated Test Infrastructure:** Use Testcontainers to provision dedicated PostgreSQL and Redis containers for integration testing.
- **Dynamic Backend Port:** Start the Spring Boot application on a dynamically allocated port during test execution.
- **Test Data Management:** Generate reusable test data through TestNG DataProviders.
- **Service Object Model:** Encapsulate REST API requests in reusable service classes.
- **Test Execution Control:** Execute all tests or select specific test groups through Maven parameters.
- **Test Reporting:** Generate detailed execution reports using Extent Reports.
- **Maven Multi-Module Architecture:** Separate the backend application from the integration testing framework.

---

## 🏗️ Framework Architecture

The project follows a **Maven multi-module project** structure, separating the Application Under Test from the integration testing framework.

### Project Structure

```text
Redis-Integration-Testing-Framework/
│
├── ecommerce-backend/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           └── com/dorusqa/ecommerce/
│   ├── Dockerfile
│   └── pom.xml
│
├── integration-framework/
│   ├── lib/
│   │   └── DoruSQA-Test-utilities-0.0.1-SNAPSHOT.jar
│   ├── src/
│   │   └── test/
│   │       ├── java/
│   │       │   └── com/dorusqa/
│   │       │       ├── base/
│   │       │       ├── containers/
│   │       │       ├── service/
│   │       │       ├── testdata/
│   │       │       └── tests/
│   │       └── resources/
│   │           └── testng.xml
│   └── pom.xml
│
├── docker-compose.yml
└── pom.xml
```

### Maven Modules

| Module | Purpose |
|--------|---------|
| `ecommerce-backend` | Spring Boot application used as the Application Under Test (AUT) |
| `integration-framework` | Contains the integration testing framework, test cases, test infrastructure, and reporting configuration |

### Integration Framework Components

The integration framework is organized into dedicated components, each with a specific responsibility.

| Component | Purpose |
|-----------|---------|
| Base | Provides common test setup and teardown through TestNG suite lifecycle hooks |
| Containers | Manages PostgreSQL and Redis Testcontainers, as well as the Spring Boot application lifecycle |
| Service | Encapsulates REST API requests using the Service Object Model |
| Test Data | Provides reusable test data and TestNG DataProviders |
| Tests | Contains test cases organized by cache functionality |
| TestNG Suite | Defines the test classes included in the integration testing suite |

### Test Infrastructure

Testcontainers manages the lifecycle of isolated PostgreSQL and Redis containers during test execution.

The Spring Boot backend is started programmatically within the test process and configured dynamically to connect to the containerized services.

The overall execution flow is:

```text
TestNG Test Suite
       |
       v
Test Infrastructure
       |
       +----------------------+
       |                      |
       v                      v
PostgreSQL Container     Redis Container
       |                      |
       +----------+-----------+
                  |
                  v
         Spring Boot Backend
          (Application Under Test)
                  |
                  v
          REST API Requests
                  |
                  v
         Integration Test Cases
                  |
          +-------+-------+
          |               |
          v               v
      PostgreSQL        Redis
       Database         Cache
```

---

## 🧪 Test Execution

The integration testing framework uses Maven Surefire and TestNG to execute the test suite.

All commands should be executed from the root directory of the project.

### Run All Tests

```bash
# Execute the complete integration testing suite
mvn clean test -pl integration-framework -am
```

### Run Specific Test Groups

Tests are organized into TestNG groups, allowing selective execution of individual cache testing scenarios.

```bash
# Cache Miss Tests
mvn clean test -pl integration-framework -am -Dgroups=Cache-Miss

# Cache Hit Tests
mvn clean test -pl integration-framework -am -Dgroups=Cache-Hit

# Cache Invalidation Tests
mvn clean test -pl integration-framework -am -Dgroups=Cache-Invalidation

# Cache Expiration Tests
mvn clean test -pl integration-framework -am -Dgroups=Cache-Expiration
```

### Test Execution Lifecycle

During test execution:

1. TestNG triggers the suite setup.
2. Testcontainers starts PostgreSQL and Redis containers.
3. The Spring Boot backend starts and connects to the containerized services.
4. Integration tests execute REST API requests and validate database and cache behavior.
5. Extent Reports collects and generates test execution results.
6. TestNG triggers the suite teardown, closing the application context and stopping the containers.

---

## 📊 Reports and Logging

### Reports

Test execution reports are generated using **Extent Reports**, providing an overview of test results, including passed, failed, and skipped test cases.

Reports are generated during test execution and can be accessed from the configured report output directory.

<details>
<summary>📊 <strong>Report Preview</strong></summary>

<br>

![Extent Report](docs/report-preview.jpg)

</details>

### Application Logs

The Spring Boot backend generates runtime application logs during startup and execution.

These logs provide visibility into application initialization, database connectivity, Redis integration, and runtime events.

---

## 🎯 Conclusion

The main focus of this project was to demonstrate a practical understanding of **Redis integration testing** and the interaction between an application, its database, and its caching layer.

The project demonstrates how to build a structured integration testing solution using a Maven multi-module project, TestNG, REST Assured, and Testcontainers.

It also focuses on validating cache behavior through API requests, Redis key verification, TTL checks, and Hibernate SQL query statistics.

**Author:** [DoruSQA](https://github.com/DoruSQA) | [LinkedIn](https://www.linkedin.com/in/sava-doru/)

<p align="right"><a href="#top">Back to Top</a></p>