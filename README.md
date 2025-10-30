# URL Shortener Service

A clean, production-ready microservice that converts long URLs into short codes with comprehensive features including persistence, observability, and error handling.

## Features

### Core Requirements ✅
- **POST /api/urls** - Create short URLs with validation and idempotency
- **GET /r/{code}** - HTTP 302 redirect to original URL
- **GET /api/urls/{code}** - Retrieve URL metadata (creation time, hit count)
- **Collision-safe Base62 code generation** with retry mechanism
- **JPA persistence** with H2 (dev) and PostgreSQL (prod) support
- **RFC 7807 error handling** with meaningful status codes
- **Observability** via Spring Actuator + custom metrics
- **Comprehensive testing** (Unit, Integration, WebMvc)

### Bonus Features ✅
- **OpenAPI 3 + Swagger UI** documentation
- **Docker support** with Dockerfile and docker-compose
- **PostgreSQL integration** for production deployment
- **Rate limiting per IP** using Bucket4j (10 requests/minute)
- **Expiry date support** (entity field ready)

## API Endpoints

### Create Short URL
```http
POST /api/urls
Content-Type: application/json

{
  "longUrl": "https://example.com/very/long/url"
}
```

**Response:**
```json
{
  "code": "abc123",
  "shortUrl": "http://localhost:8080/r/abc123"
}
```

### Redirect
```http
GET /r/{code}
```
Returns HTTP 302 redirect to the original URL.

### Get Metadata
```http
GET /api/urls/{code}
```

**Response:**
```json
{
  "code": "abc123",
  "longUrl": "https://example.com/very/long/url",
  "createdAt": "2024-01-01T12:00:00Z",
  "hitCount": 42,
  "expiresAt": null
}
```

## Architecture

### Layered Design (SOLID Principles)
- **Controller Layer**: REST endpoints with validation
- **Service Layer**: Business logic and orchestration
- **Repository Layer**: Data access abstraction
- **Entity Layer**: JPA entities with proper indexing

### Key Components
- **CodeGenerator**: Base62 encoding with collision handling
- **UrlService**: Core business logic with metrics
- **GlobalExceptionHandler**: RFC 7807 compliant error responses
- **UrlMapping Entity**: Optimized with indexes on code field

## Running the Application

### Development (H2 Database)
```bash
mvn spring-boot:run
```

### Production (Docker + PostgreSQL)
```bash
# Build the application
mvn clean package

# Start with Docker Compose
docker-compose up --build
```

### Testing
```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

## Configuration

### Application Properties
```properties
# Database (H2 for dev)
spring.datasource.url=jdbc:h2:mem:urlshortener
spring.jpa.hibernate.ddl-auto=create-drop

# Actuator endpoints
management.endpoints.web.exposure.include=health,info,metrics

# Base URL for short links
app.base-url=http://localhost:8080

# Rate Limiting (10 requests per minute per IP)
app.rate-limit.capacity=10
app.rate-limit.refill-tokens=10
app.rate-limit.refill-duration=PT1M
```

### Docker Environment
```yaml
# docker-compose.yml configures:
# - PostgreSQL database
# - Application with production settings
# - Proper networking and volumes
```

## Observability

### Actuator Endpoints
- `/actuator/health` - Application health status
- `/actuator/metrics` - Application metrics
- `/actuator/info` - Application information

### Custom Metrics
- `shortener_redirect_total` - Counter for successful redirects

### API Documentation
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/v3/api-docs`

## Testing Strategy

### Unit Tests
- **CodeGeneratorTest**: Validates Base62 generation and collision handling
- **UrlServiceTest**: Tests business logic, idempotency, and hit counting

### Integration Tests
- **UrlControllerTest**: WebMvc tests for API endpoints
- **RedirectControllerTest**: Tests redirect functionality and error cases

### Test Coverage
- All critical paths covered
- Edge cases and error scenarios tested
- Meaningful assertions and test data

## Error Handling

### HTTP Status Codes
- `201 Created` - Short URL created successfully
- `302 Found` - Redirect to long URL
- `400 Bad Request` - Invalid URL or validation errors
- `404 Not Found` - Short code not found
- `429 Too Many Requests` - Rate limit exceeded
- `500 Internal Server Error` - Unexpected errors

### RFC 7807 Problem Details
```json
{
  "type": "https://example.com/problems/validation-error",
  "title": "Validation Error",
  "status": 400,
  "detail": "Validation failed",
  "errors": {
    "longUrl": "Invalid URL format"
  }
}
```

## Database Schema

```sql
CREATE TABLE url_mappings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(10) UNIQUE NOT NULL,
    long_url VARCHAR(2048) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP,
    hit_count BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_code ON url_mappings(code);
```

## Performance Considerations

- **Indexed lookups** on code field for O(1) retrieval
- **Connection pooling** via HikariCP
- **Collision handling** with retry mechanism (max 10 attempts)
- **Idempotent operations** to prevent duplicate entries

## Security Features

- **Input validation** with Bean Validation
- **URL format validation** to prevent malicious inputs
- **Length limits** on URLs (2048 chars max)
- **Secure random** code generation
- **Rate limiting** per IP address (10 requests/minute)

## Future Enhancements

- URL expiry functionality (database field exists)
- Custom short codes
- Analytics dashboard
- Bulk URL operations