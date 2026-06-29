---
name: rest-slice
description: >
  Generate a complete REST endpoint slice for a Spring Boot entity.
  Use when asked to create a new endpoint, add CRUD operations,
  or scaffold a REST API for an entity. Includes controller, service,
  repository, DTOs, mapper, migrations, and tests.
allowed-tools: Bash(mvn *) Read Write Edit Glob Grep
---

# REST Slice Generator

## Live Project Context

### Current Flyway Migrations
!`ls src/main/resources/db/migration/ 2>/dev/null || echo "No migrations found"`

### Existing Entities (for pattern matching)
!`find src/main/java -name "*Entity.java" -o -name "*.java" -path "*/entity/*" 2>/dev/null | head -10`

### Available Dependencies
!`mvn dependency:tree -DoutputType=text 2>/dev/null | grep -E "(mapstruct|springdoc|testcontainers|flyway|spring-security)" | head -15`

## Procedure

### Step 1: Analyse
- Identify the entity name and fields from the user's request
- Read one existing entity and one existing controller to match patterns
- Note the latest migration version number from the list above
- Confirm MapStruct, Springdoc, Testcontainers, and Flyway are in the dependency tree above

### Step 2: Generate Entity & Migration
- Entity: JPA annotations, UUID primary key, `@Table` with explicit name
- Include `createdAt` and `updatedAt` timestamps with `@CreationTimestamp` and `@UpdateTimestamp`
- Flyway migration: `V{next_number}__create_{entity}_table.sql`
- Column types must match between JPA annotations and Flyway DDL exactly

### Step 3: Generate DTOs
- `XxxRequest` record with Bean Validation
- `XxxResponse` record
- Add `@Schema` annotations on both (Springdoc)
- Validation messages follow pattern: "{Field} is required", "{Field} must not exceed N characters"

### Step 4: Generate Mapper, Repository, Service
- MapStruct mapper (`componentModel = "spring"`)
- Repository extends `JpaRepository<Xxx, UUID>`
- Service with constructor injection — handle `EntityNotFoundException` for not-found cases

### Step 5: Generate Controller
- `@Timed` on every method
- GET: public. POST/PUT/DELETE: `@PreAuthorize("isAuthenticated()")`
- `@Operation` and `@ApiResponse` annotations on every endpoint
- Return `ResponseEntity` with appropriate status codes (200, 201, 204, 404)

### Step 6: Generate Tests
- Follow the patterns in [testing-patterns.md](references/testing-patterns.md)
- Repository tests with Testcontainers (PostgreSQL 16)
- Controller tests with full test matrix (see reference)
- Service tests with Mockito

### Step 7: Verify
- Run `mvn test` and fix any failures
- Verify Flyway migration applies cleanly against Testcontainers PostgreSQL
- Confirm test count: minimum 12 test cases for full CRUD

### Step 8: Open Api
- Update the OpenApi 3.2 specification in `src/main/resources/openapi.yaml`
- Add the new endpoints to the specification
