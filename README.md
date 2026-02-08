# Currency Exchange Rates Provider Service

A Spring Boot service that provides up-to-date exchange rates for supported currencies.

## Features

- 🔄 **Automated Updates**: Hourly exchange rate updates via scheduled tasks
- 💱 **Multi-Currency Support**: Support for multiple base currencies (USD, EUR, GBP, etc.)
- 🎯 **RESTful API**: Complete CRUD operations for currency management
- 📊 **Real-time Rates**: Get current exchange rates with timestamps
- 💾 **PostgreSQL Persistence**: Reliable data storage with JPA/Hibernate
- 📚 **Interactive Documentation**: Built-in Swagger UI for API exploration
- ✅ **Production Ready**: Includes validation, exception handling, and logging
- 🧪 **Well Tested**: Integration tests with Testcontainers

## Technology Stack

- Java 21 (LTS)
- Spring Boot 3.4.3
- Spring Data JPA
- PostgreSQL 16
- Maven
- OpenAPI/Swagger 3.0 (springdoc-openapi 2.7.0)
- Testcontainers (for integration tests)

## Prerequisites

- Java 21 (JDK) or higher
- Docker & Docker Compose (for local PostgreSQL)
- Maven (or use included wrapper)

## Quick Start

### 1. Start PostgreSQL

```bash
docker-compose up -d
```

### 2. Build the project

```bash
./mvnw clean install
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

Once the application is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

The Swagger UI provides a complete interactive documentation with request/response examples and the ability to test endpoints directly.

## API Endpoints

### Currency Management

**Add Currency**
```http
POST /api/currencies
Content-Type: application/json

{
  "code": "USD",
  "name": "US Dollar"
}
```

**Get Currency by Code**
```http
GET /api/currencies/{code}
```

Response:
```json
{
  "id": 1,
  "code": "USD",
  "name": "United States Dollar",
  "enabled": true,
  "createdAt": "2026-02-08T12:00:00"
}
```

**List Enabled Currencies**
```http
GET /api/currencies
```

Response:
```json
[
  {
    "id": 1,
    "code": "USD",
    "name": "United States Dollar",
    "enabled": true,
    "createdAt": "2026-02-08T12:00:00"
  }
]
```

**Remove Currency**
```http
DELETE /api/currencies/{code}
```

### Exchange Rates

**Get Current Rates**
```http
GET /api/rates
GET /api/rates?base=USD
```

Response format:
```json
{
  "baseCurrency": "USD",
  "lastUpdated": "2026-02-08T14:30:00",
  "rates": [
    {
      "currencyCode": "EUR",
      "rate": 0.85,
      "baseCurrency": "USD",
      "lastUpdated": "2026-02-08T14:30:00"
    },
    {
      "currencyCode": "GBP",
      "rate": 0.73,
      "baseCurrency": "USD",
      "lastUpdated": "2026-02-08T14:30:00"
    }
  ]
}
```

**Manually Update Rates**
```http
POST /api/rates/update?base=USD
```

## Development

### Run Tests

```bash
# Run all tests
./mvnw test

# Run specific test
./mvnw test -Dtest=CurrencyServiceTest

# Run with verification
./mvnw clean verify
```

### Development Workflow

Follow the workflow defined in [java-development.md](java-development.md):
1. Implement code
2. Write tests
3. Run tests
4. Fix failures
5. Commit only when tests pass

## Configuration

Edit `src/main/resources/application.yml` to customize:

### Database Configuration
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/currency_exchange
    username: postgres
    password: postgres
```

### Exchange Rate Update Scheduler
```yaml
exchange:
  rates:
    update:
      cron: "0 0 * * * *"  # Every hour at minute 0
      enabled: true
```

### Logging
```yaml
logging:
  level:
    com.godeltech.currency: DEBUG
    org.hibernate.SQL: DEBUG
```

### JPA Configuration
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update  # Use 'validate' in production
    show-sql: false
```

## Project Structure

```
src/
├── main/
│   ├── java/com/godeltech/currency/
│   │   ├── CurrencyExchangeApplication.java  # Main application entry point
│   │   ├── config/                           # Configuration classes (OpenAPI)
│   │   ├── controller/                       # REST controllers
│   │   ├── service/                          # Business logic
│   │   ├── repository/                       # Data access (JPA)
│   │   ├── model/                            # Entity models
│   │   ├── dto/                              # Data Transfer Objects
│   │   ├── client/                           # External API clients
│   │   ├── scheduler/                        # Scheduled tasks
│   │   └── exception/                        # Exception handling
│   └── resources/
│       └── application.yml                   # Application configuration
└── test/
    └── java/com/godeltech/currency/          # Unit & integration tests
```

## Architecture

- **Controller Layer**: Handles HTTP requests and responses with validation
- **Service Layer**: Contains business logic and orchestrates operations
- **Repository Layer**: Manages database operations using Spring Data JPA
- **Scheduler**: Automated background tasks for rate updates
- **Client Layer**: Integration with external exchange rate APIs (currently mocked)
- **Exception Handling**: Global exception handler for consistent error responses

## Scheduled Tasks

The application includes an automated scheduler that:
- Updates exchange rates **on application startup**
- Runs **every hour** (configurable via cron expression)
- Processes all enabled currencies
- Logs update status and counts

See `ExchangeRateScheduler.java` for implementation details.

## Database Schema

### Currencies Table
```sql
CREATE TABLE currencies (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(3) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP
);
```

### Exchange Rates Table
```sql
CREATE TABLE exchange_rates (
    id BIGSERIAL PRIMARY KEY,
    base_currency VARCHAR(3) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    rate DECIMAL(20, 6) NOT NULL,
    last_updated TIMESTAMP,
    UNIQUE (base_currency, currency_code)
);
```

## Error Handling

The API returns consistent error responses:

**404 Not Found** - Currency doesn't exist
```json
{
  "timestamp": "2026-02-08T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Currency not found: XYZ",
  "path": "/api/currencies/XYZ"
}
```

**409 Conflict** - Currency already exists
```json
{
  "timestamp": "2026-02-08T14:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Currency with code USD already exists",
  "path": "/api/currencies"
}
```

**400 Bad Request** - Validation error
```json
{
  "timestamp": "2026-02-08T14:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "code": "Currency code must be 3 uppercase letters (ISO 4217)"
  }
}
```

## Troubleshooting

### Database Connection Issues
```bash
# Check if PostgreSQL is running
docker ps

# View PostgreSQL logs
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### Port Already in Use
If port 8080 is already in use, edit `application.yml`:
```yaml
server:
  port: 8081
```

### Java Version Issues
Ensure Java 21 or higher is installed and set:
```bash
# Windows (PowerShell)
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
java -version

# Linux/Mac
export JAVA_HOME=/path/to/jdk-21
java -version
```

## Contributing

1. Follow the development workflow in [java-development.md](java-development.md)
2. Write tests for new features
3. Ensure all tests pass before committing
4. Use meaningful commit messages
5. Update documentation as needed

## License

This project is for educational purposes.

## Additional Resources

- [API Examples](API_EXAMPLES.md) - Detailed API usage examples
- [Development Guide](java-development.md) - Java development workflow
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Springdoc OpenAPI](https://springdoc.org/)
