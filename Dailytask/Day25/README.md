# Day 25 - Spring Core Concepts

## Objective
Understand IoC, dependency injection, Spring beans, qualifiers, primary beans and lifecycle.

## Lab
A notification service uses Email and SMS implementations of one interface. Spring injects dependencies through the constructor.

## Run
```powershell
mvn clean package
mvn spring-boot:run
```

## Concepts
- IoC: Spring creates and manages objects.
- Constructor injection: dependencies are supplied during object creation.
- @Primary: default bean when multiple candidates exist.
- @Qualifier: selects a specific bean.
- Singleton: one bean instance per Spring container.

## Submission
- [x] Email and SMS implementations.
- [x] Constructor injection.
- [x] @Primary and @Qualifier examples.
- [ ] Capture bean lifecycle screenshots.
