# Architecture Explanation

## Overview

This is an independent Spring Boot REST application for maintaining student records. It uses a layered structure so each part has one responsibility.

## Layers

- **Controller:** Receives HTTP requests, applies request validation with `@Valid`, and returns HTTP responses.
- **Service:** Contains the student management rules, including duplicate-email checks and partial updates.
- **Repository:** Uses Spring Data JPA to store and retrieve student entities.
- **Entity:** Maps the Student class to the database table.
- **DTO:** Defines request and response data without exposing the persistence entity directly.
- **Exception handler:** Uses `@RestControllerAdvice` to return consistent error responses.

## Request flow

A client sends an HTTP request to `StudentController`. The controller validates the request and calls `StudentService`. The service applies business rules and uses `StudentRepository` to access the H2 database. The service returns a response DTO, which the controller sends to the client.

## Technologies

Java 21, Spring Boot, Spring Web, Spring Data JPA, Jakarta Bean Validation, H2 Database, Springdoc OpenAPI, Maven, and JUnit 5 with Mockito.

## Database

The application uses an in-memory H2 database for simple local execution. Data is reset when the application stops. This keeps the assignment self-contained and avoids any dependency on the Online Examination Portal database or configuration.
