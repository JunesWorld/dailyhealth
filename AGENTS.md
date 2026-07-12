# Project Instructions

## Scope

Use these rules when modifying this Spring Boot backend project.

## Stack

- Java 21
- Spring Boot 3.x
- MySQL 8.x
- Spring Data JPA
- Flyway

## Architecture

- Keep the layer direction as `Controller -> Service -> Repository -> Entity`.
- Do not let lower layers reference higher layers.
- Do not expose entities directly from business APIs. Use immutable DTO records for request and response payloads.
- Keep common enums under `global.common.enums` unless a domain-specific enum package already exists.
- Follow the existing package, naming, and implementation style before adding new patterns.

## Java And Spring

- Use Java records for DTOs and read-only data carriers.
- Prefer Java 21 language features when they simplify the code without fighting the local style.
- Do not return `null` from new APIs. Use `Optional<T>` when absence is part of the contract.
- Use constructor injection only, preferably with Lombok `@RequiredArgsConstructor`.
- Use Lombok productively, but do not use `@Setter` or `@Data`.
- Keep comments rare. Add them only for business context or non-obvious exceptions, not for describing what the code already says.

## JPA And Transactions

- Put `@Transactional` on public Service-layer methods only.
- Mark simple read methods as `@Transactional(readOnly = true)`.
- Use `FetchType.LAZY` for relationships.
- Do not add `@OneToMany` child collections. Use unidirectional `@ManyToOne` and query children through repositories.
- Manage physical indexes and schema changes in Flyway DDL, not entity annotations.
- Do not add physical FK constraints in DB migrations unless explicitly requested. Preserve the current logical relationship style.
- Use optimistic locking with `@Version` for core mutable business entities when concurrency matters.

## Verification

- After backend changes, run `./gradlew test`.
- If the frontend contract changes, also build or run the frontend and open `http://localhost:5173/` for user testing.

## Domain Note

Ignore commerce-specific rules from older templates. This project is a workout logging service, so apply the architectural and coding conventions above to the health/workout domain.
