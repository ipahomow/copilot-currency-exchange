# Currency Exchange Service - AI Agent Instructions

## Project Overview
Spring Boot REST API for managing currencies and fetching exchange rates with automated hourly updates. Uses PostgreSQL for persistence, mocked external rate provider (ready for real API integration), and comprehensive OpenAPI documentation.

## Architecture Pattern

**Layered Architecture:**
- **Controllers** (`controller/`) - REST endpoints with OpenAPI annotations
- **Services** (`service/`) - Business logic, orchestrates repository + client calls
- **Repositories** (`repository/`) - Spring Data JPA interfaces for data access
- **DTOs** (`dto/`) - API contracts with `@Schema` annotations for Swagger
- **Models** (`model/`) - JPA entities with Hibernate mappings
- **Clients** (`client/`) - External API integration (currently mocked)
- **Scheduler** (`scheduler/`) - Automated rate updates on startup + hourly

**Key Flow:** Controller → Service → Repository/Client → Database/External API

## Critical Patterns

### 1. Exception Handling
Global handler in `GlobalExceptionHandler` returns consistent error responses:
```java
@RestControllerAdvice(basePackages = "com.godeltech.currency.controller")
```
- Custom exceptions: `CurrencyNotFoundException`, `CurrencyAlreadyExistsException`
- Returns structured `ErrorResponse` with status, message, timestamp
- Validation errors return `ValidationErrorResponse` with field-level details

### 2. DTOs vs Entities
**Always use DTOs for API layer**, never expose entities directly:
- DTOs have `@Schema` annotations for OpenAPI documentation
- DTOs include validation annotations (`@NotBlank`, `@Pattern`)
- Entities have JPA annotations (`@Entity`, `@Table`, `@Column`)

### 3. Swagger/OpenAPI Documentation
Every DTO field needs `@Schema` with description + example:
```java
@Schema(description = "ISO 4217 currency code", example = "USD", requiredMode = Schema.RequiredMode.REQUIRED)
private String code;
```
Controllers use `@Operation`, `@ApiResponses`, `@Parameter`, `@Tag` for comprehensive docs.

### 4. Scheduled Tasks
`ExchangeRateScheduler` updates rates:
- **On startup**: `@EventListener(ApplicationReadyEvent.class)`
- **Hourly**: `@Scheduled(cron = "${exchange.rates.update.cron:0 0 * * * *}")`
Both call `exchangeRateService.updateAllRates()` with proper error logging.

### 5. Testing with Testcontainers
Integration tests use real PostgreSQL via Testcontainers:
```java
@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
```
Test profile in `src/test/resources/application-test.yml` configures test database.

## Development Workflow (MANDATORY)

**From `java-development.md` - NEVER commit without passing tests:**

1. **Implement** code following existing patterns
2. **Write tests** (unit + integration as needed)
3. **Run tests**: `./mvnw test -Dtest=TestClassName` or `./mvnw verify`
4. **If tests fail**: Fix code/test, return to step 3
5. **Commit only when all tests pass**

### Build Commands (Windows PowerShell)
```powershell
# Set Java 21
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'

# Compile
./mvnw clean compile

# Run tests
./mvnw test

# Package (skip tests if needed)
./mvnw package -DskipTests

# Run application
./mvnw spring-boot:run
```

### Docker Database
```bash
docker-compose up -d      # Start PostgreSQL
docker-compose logs       # View logs
docker-compose down       # Stop
```

## Configuration Patterns

**Key `application.yml` settings:**
- Database: `spring.datasource.url/username/password`
- JPA: `hibernate.ddl-auto: update` (use `validate` in production)
- Scheduler cron: `exchange.rates.update.cron: "0 0 * * * *"`
- Logging: `com.godeltech.currency: DEBUG` for detailed logs

## External Integration Point

**ExchangeRateClient Interface** (`client/ExchangeRateClient.java`):
- Currently implemented by `MockedFixerIoClient` (returns randomized rates)
- Replace with real API client (e.g., Fixer.io, ExchangeRate-API) for production
- Methods: `fetchRates(String baseCurrency)`, `supportsBaseCurrency(String code)`

## API Response Structure

**GET `/api/rates?base=USD`** returns `ExchangeRatesResponse`:
```json
{
  "baseCurrency": "USD",
  "lastUpdated": "2026-02-08T14:30:00",
  "rates": [
    {"currencyCode": "EUR", "rate": 0.85, "baseCurrency": "USD", "lastUpdated": "..."}
  ]
}
```

**NOT** an array - it's a wrapper object with base currency + list of rates.

## Quick Reference

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html (when running)
- **API Examples**: See `API_EXAMPLES.md` for PowerShell request examples
- **Entity Relationships**: `Currency` (1) ←→ (many) `ExchangeRate` via `baseCurrency`
- **Unique Constraint**: `exchange_rates` table has unique index on `(base_currency, currency_code)`
- **Java Version**: 21 (LTS) - see `pom.xml` properties
- **Port**: 8080 (configurable via `server.port` in application.yml)

## Common Gotchas

1. **Don't use deprecated `@Schema(required = true)`** - use `requiredMode = Schema.RequiredMode.REQUIRED`
2. **GlobalExceptionHandler scoped to controllers** - doesn't interfere with Swagger/Actuator endpoints
3. **Scheduler runs on startup** - may see "Updating exchange rates for 0 base currencies" if DB is empty
4. **Currency code validation**: Must be 3 uppercase letters (ISO 4217) via `@Pattern` regex
5. **Test database**: Uses Testcontainers, not the dev PostgreSQL instance
