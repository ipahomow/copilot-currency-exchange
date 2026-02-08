# Currency Exchange API - Usage Examples

## Base URL
```
http://localhost:8080
```

## Swagger UI Documentation
Interactive API documentation is available at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **OpenAPI YAML**: http://localhost:8080/v3/api-docs.yaml

The Swagger UI provides an interactive interface to test all API endpoints directly from your browser.

## Available Endpoints

### 1. Currency Management

#### Add a New Currency
```http
POST /api/currencies
Content-Type: application/json

{
  "code": "USD",
  "name": "United States Dollar"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "code": "USD",
  "name": "United States Dollar",
  "enabled": true,
  "createdAt": "2026-02-08T12:00:00"
}
```

**PowerShell Example:**
```powershell
$body = @{
    code = "USD"
    name = "United States Dollar"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/currencies" `
    -Method POST `
    -Body $body `
    -ContentType "application/json"
```

#### Get All Enabled Currencies
```http
GET /api/currencies
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "code": "USD",
    "name": "United States Dollar",
    "enabled": true,
    "createdAt": "2026-02-08T12:00:00"
  },
  {
    "id": 2,
    "code": "EUR",
    "name": "Euro",
    "enabled": true,
    "createdAt": "2026-02-08T12:01:00"
  }
]
```

**PowerShell Example:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/currencies" -Method GET
```

#### Get Currency by Code
```http
GET /api/currencies/{code}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "code": "USD",
  "name": "United States Dollar",
  "enabled": true,
  "createdAt": "2026-02-08T12:00:00"
}
```

**PowerShell Example:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/currencies/USD" -Method GET
```

#### Delete a Currency
```http
DELETE /api/currencies/{code}
```

**Response (204 No Content)**

**PowerShell Example:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/currencies/USD" -Method DELETE
```

### 2. Exchange Rates

#### Get Exchange Rates for Base Currency
```http
GET /api/rates?base=USD
```

**Response (200 OK):**
```json
{
  "baseCurrency": "USD",
  "lastUpdated": "2026-02-08T12:00:00",
  "rates": [
    {
      "currencyCode": "USD",
      "rate": 1.000000,
      "baseCurrency": "USD",
      "lastUpdated": "2026-02-08T12:00:00"
    },
    {
      "currencyCode": "EUR",
      "rate": 0.850000,
      "baseCurrency": "USD",
      "lastUpdated": "2026-02-08T12:00:00"
    },
    {
      "currencyCode": "GBP",
      "rate": 0.750000,
      "baseCurrency": "USD",
      "lastUpdated": "2026-02-08T12:00:00"
    }
  ]
}
```

**PowerShell Example:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/rates?base=USD" -Method GET
```

**Default Base Currency (USD):**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/rates" -Method GET
```

#### Manually Trigger Rate Update
```http
POST /api/rates/update?base=USD
```

**Response (204 No Content)**

**PowerShell Example:**
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/rates/update?base=USD" -Method POST
```

## Complete Workflow Example

### 1. Add Base Currencies
```powershell
# Add USD
$usd = @{ code = "USD"; name = "United States Dollar" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/currencies" -Method POST -Body $usd -ContentType "application/json"

# Add EUR  
$eur = @{ code = "EUR"; name = "Euro" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/currencies" -Method POST -Body $eur -ContentType "application/json"

# Add GBP
$gbp = @{ code = "GBP"; name = "British Pound" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/currencies" -Method POST -Body $gbp -ContentType "application/json"
```

### 2. Manually Trigger Rate Updates
```powershell
# Update rates for USD
Invoke-WebRequest -Uri "http://localhost:8080/api/rates/update?base=USD" -Method POST

# Update rates for EUR
Invoke-WebRequest -Uri "http://localhost:8080/api/rates/update?base=EUR" -Method POST

# Update rates for GBP
Invoke-WebRequest -Uri "http://localhost:8080/api/rates/update?base=GBP" -Method POST
```

### 3. Fetch Exchange Rates
```powershell
# Get USD rates
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/rates?base=USD" -Method GET
$response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 10

# Get EUR rates
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/rates?base=EUR" -Method GET
$response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 10
```

### 4. List All Currencies
```powershell
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/currencies" -Method GET
$response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 10
```

## Error Responses

### Currency Already Exists (409 Conflict)
```json
{
  "status": 409,
  "message": "Currency with code USD already exists",
  "timestamp": "2026-02-08T12:00:00"
}
```

### Currency Not Found (404 Not Found)
```json
{
  "status": 404,
  "message": "Currency with code XXX not found",
  "timestamp": "2026-02-08T12:00:00"
}
```

### Validation Error (400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-02-08T12:00:00",
  "errors": {
    "code": "Currency code must be 3 uppercase letters (ISO 4217)"
  }
}
```

### Unsupported Base Currency (400 Bad Request)
```json
{
  "status": 400,
  "message": "Base currency XXX is not supported",
  "timestamp": "2026-02-08T12:00:00"
}
```

## Supported Base Currencies (Mocked Client)

The mocked exchange rate client supports the following base currencies:
- USD (United States Dollar)
- EUR (Euro)
- GBP (British Pound)
- JPY (Japanese Yen)
- CHF (Swiss Franc)
- CAD (Canadian Dollar)
- AUD (Australian Dollar)

## Automatic Updates

The system automatically updates exchange rates:
1. **On Startup**: When the application starts
2. **Hourly Schedule**: Every hour on the hour (configurable via `exchange.rates.update.cron`)

Rates are updated for all enabled currencies that are supported by the exchange rate client.
