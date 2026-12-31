# Architecture — Online Examination & Assessment Platform

## Architectural Style
- **Modular Monolith** inside `com.janus.exam` with clear domain packages (`user`, `auth`, `question`, `test`, `attempt`, `result`, `security`, `config`, `common`).
- Designed for seamless **React SPA** integration via REST/JSON + CORS and future decomposition into `auth-service`, `exam-service`, and `attempt-service` (with port interfaces ready for OpenFeign).

## Layering Inside Each Module
1. **Controller Layer (`@RestController`)** — HTTP mapping, Bean Validation (`@Valid`), DTO conversion, Swagger annotations.
2. **Service Layer (`@Service`, `@Transactional`)** — Business rules, authorization/ownership checks, scoring & scheduling.
3. **Repository Layer (`JpaRepository`)** — Database persistence via Hibernate/JPA, returning `Optional<T>` for single-row lookups.
4. **Entity Layer (`@Entity`)** — Mapped to Flyway-managed MySQL tables; never exposed directly in API responses.

## Planned Design Patterns & Java 21 Features
- **Sealed Interface & Factory:** `Question` (`Mcq`, `MultiSelect`, `TrueFalse`) + `QuestionFactory` (Phase 4)
- **Pattern Matching:** `switch` over sealed `Question` during evaluation (Phase 10)
- **Strategy Pattern:** `ScoringStrategy` (`StandardScoringStrategy`, `NegativeMarkingStrategy`) (Phase 10)
- **Builder Pattern:** `ResultReport.Builder` for analytics reports (Phase 12)
- **Java Records:** Immutable request/response DTOs (Phases 3–19)
- **CompletableFuture & Streams/Collectors:** Bulk evaluation & analytics aggregation (Phases 10–12)
- **Email OTP & Brute-Force Guard:** `EmailVerificationServiceImpl` + `OtpAttemptRecorder` (`REQUIRES_NEW` transaction boundary), `SecureRandom` 6-digit codes hashed with BCrypt, 5-minute expiry, 60-second resend cooldown, previous-OTP invalidation, and HTML SMTP delivery via `JavaMailSender` (`EmailServiceImpl`)
