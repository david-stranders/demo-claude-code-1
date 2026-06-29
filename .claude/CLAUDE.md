# Conference Service

## Build
mvn clean verify

## Test
mvn test

## Architecture
- Spring Boot 4.1.0 with Java 25
- Layered architecture: Controller → Service → Repository
- Constructor injection only (no field injection)
- MapStruct for DTO mapping
- Flyway for database migrations 
- Use records for all DTOs — no mutable POJOs
- UUID for all entity primary keys
- Bean Validation on all request DTOs (@Valid + constraint annotations)

## Naming
- Controllers: `XxxController` in `com.example.conferences.controller`
- Services: `XxxService` in `com.example.conferences.service`
- Repositories: `XxxRepository` in `com.example.conferences.repository`
- DTOs: `XxxRequest` (inbound), `XxxResponse` (outbound)
- Entities: JPA entities in `com.example.conferences.entity`
- Mappers: `XxxMapper` in `mapper` package

## Security
- All POST, PUT, DELETE endpoints require JWT authentication
- GET endpoints are public unless specified otherwise
- Use Spring Security with @PreAuthorize where needed
- Configure SecurityFilterChain — no extends WebSecurityConfigurerAdapter
- Never expose secrets in the code or configuration files

## Observability
- Every controller method must have a @Timed annotation: `api.<entity>.<operation>`
- Example: `api.conferences.list`, `api.conferences.create`
- @Timed provides both timing and call-count metrics automatically
- Add a health indicator for external dependencies

## Error Handling
- Use @ControllerAdvice for global exception handling
- Return ProblemDetail (RFC 9457) for all error responses
- Map ConstraintViolationException to 400 with field-level errorsclaude

## Open api
- Create an OpenApi 3.2 specification yaml with name 'Xxx-api.yaml' of all the exposed endpoints
- Expose the API local with a swagger webpage on http://localhost:8080/api/swagger-ui.html`