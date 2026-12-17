# Day 26 - Spring Boot Fundamentals

## Objective
Create a Spring Boot application with web and actuator starters, external configuration and dev/prod profiles.

## Run
```powershell
mvn clean package
mvn spring-boot:run
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Check /api/status and /actuator/health at localhost:8080.

## Concepts
Auto-configuration, starters, layered packages, application.properties, @ConfigurationProperties, profiles and Actuator.

## Submission
- [x] Spring Boot skeleton.
- [x] Externalised settings.
- [x] Development and production profiles.
- [ ] Capture startup and health screenshots.
