# Assignment 10 — SOLID and Design Patterns

## 1. Single Responsibility refactor
The original `StudentManager` did three jobs: validate student data, persist it, and send email. It had multiple reasons to change. The refactor separates `StudentValidator`, `StudentRepository`, and `NotificationSender`; `StudentRegistrationService` coordinates them.

## 2. Strategy
`DiscountStrategy` is an abstraction with `NoDiscountStrategy` and `StudentDiscountStrategy` implementations. `CheckoutService` receives the strategy through constructor injection, so algorithms can be changed without editing the service.

## 3. Pattern use cases
- Factory: choose and create a notification sender based on a configured channel.
- Adapter: wrap a third-party SMS/email provider behind the application's interface.
- Repository: isolate persistence operations from business logic.
- Builder: construct a complex immutable report/request with optional fields.

## 4. Why not add patterns unnecessarily?
A pattern adds types, indirection, and maintenance cost. Use one when it solves a real changeability, testing, or complexity problem; otherwise straightforward code is easier to understand.

## Class sketch
```mermaid
classDiagram
  class StudentRegistrationService
  class StudentValidator
  class StudentRepository
  class NotificationSender
  class DiscountStrategy
  class NoDiscountStrategy
  class StudentDiscountStrategy
  class CheckoutService
  StudentRegistrationService --> StudentValidator
  StudentRegistrationService --> StudentRepository
  StudentRegistrationService --> NotificationSender
  CheckoutService --> DiscountStrategy
  DiscountStrategy <|.. NoDiscountStrategy
  DiscountStrategy <|.. StudentDiscountStrategy
```

## Run
`mvn test` (Java 21, Maven).
