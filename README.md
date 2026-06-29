# Conference Service

Spring Boot 4.1.0 REST API for managing conferences and speakers.

## Prerequisites

- Java 21
- Maven 3.9+
- Docker (for running tests with Testcontainers)

## Configuration

### Required Environment Variables

The application requires a JWT secret for authentication. This **must** be set as an environment variable:

```bash
JWT_SECRET=your-base64-encoded-secret-minimum-256-bits
```

### Local Development Setup

1. Copy the example environment file:
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` and set your JWT secret:
   ```bash
   # Generate a secure secret:
   openssl rand -base64 64
   
   # Add to .env:
   JWT_SECRET=<generated-secret>
   ```

3. Load environment variables (option A - manual):
   ```bash
   export $(cat .env | xargs)
   ```
   
   Or (option B - IDE):
   - IntelliJ IDEA: Run → Edit Configurations → Environment Variables
   - VS Code: Add to `.vscode/launch.json` env section

### Production Deployment

Set `JWT_SECRET` as an environment variable in your deployment environment:

```bash
# Docker
docker run -e JWT_SECRET=<secret> ...

# Kubernetes
# Add to your deployment.yaml as a Secret

# Cloud Platform
# Use platform-specific secret management (AWS Secrets Manager, Azure Key Vault, etc.)
```

⚠️ **Security**: Never commit `.env` files or hardcode secrets in configuration files!

## Build & Run

### Build
```bash
mvn clean verify
```

### Run Tests
```bash
# All tests
mvn test

# Repository tests only (requires Docker)
mvn test -Dtest=*RepositoryTest
```

### Run Application
```bash
# Ensure JWT_SECRET is set
export JWT_SECRET=$(openssl rand -base64 64)

# Start the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Documentation

Swagger UI: http://localhost:8080/api/swagger-ui.html

OpenAPI Spec: http://localhost:8080/api/api-docs

## Architecture

- **Spring Boot 4.1.0** with Java 21
- **Layered architecture**: Controller → Service → Repository
- **PostgreSQL** for persistence (H2 in-memory for local dev)
- **JWT authentication** for protected endpoints
- **Testcontainers** for integration tests

### Security

- GET endpoints are public
- POST, PUT, DELETE require JWT authentication
- JWT tokens must be included in `Authorization: Bearer <token>` header

## Testing

Tests use different profiles:

- **Repository tests**: `@DataJpaTest` with Testcontainers + PostgreSQL
- **Controller tests**: `@WebMvcTest` with mocked services
- **Integration tests**: Full Spring context with test database

See `testing-patterns.md` for detailed testing guidelines.