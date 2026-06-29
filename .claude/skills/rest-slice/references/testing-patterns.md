# Testing Patterns for Conference Service

## Repository Tests (Testcontainers)
- Use `PostgreSQLContainer` with `postgres:16-alpine`
- Use `@DynamicPropertySource` for datasource config
- Apply `@Testcontainers` and `@Container` annotations
- Test CRUD operations + custom query methods
- Test unique constraints and not-null violations

## Controller Tests (@WebMvcTest)
- Import `SecurityMockMvcRequestPostProcessors.jwt()` for authenticated requests
- Test matrix:
  | Endpoint | Auth Required | Happy Path | Validation | Not Found |
  | -------- | ------------- | ---------- | ---------- | --------- |
  | GET /    | No            | 200 + list | N/A        | N/A       |
  | GET /{id}| No            | 200        | N/A        | 404       |
  | POST /   | Yes           | 201        | 400        | N/A       |
  | PUT /{id}| Yes           | 200        | 400        | 404       |
  | DELETE /{id}| Yes        | 204        | N/A        | 404       |
- Unauthenticated POST/PUT/DELETE must return 401

## Service Tests (Mockito)
- Mock repository and mapper
- Test happy path and exception cases
- Verify interactions: ensure mapper is called, repository is used
