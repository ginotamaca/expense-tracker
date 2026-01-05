# Expense Tracker API

A Spring Boot 3.x REST API for managing personal expenses with support for expense items, receipt images, and category-based organization.

## 🛠️ Tech Stack

- **Java 17** (LTS)
- **Spring Boot 3.2.1**
- **Spring Web** (REST controllers)
- **Spring Security** (JWT authentication)
- **Spring Data JPA** (Hibernate) with JpaSpecificationExecutor
- **MySQL 8.x** (local development)
- **Flyway** (database migrations)
- **Jakarta Validation** (request validation)
- **MapStruct** (DTO↔Entity mapping)
- **Lombok** (boilerplate reduction)
- **springdoc-openapi** (Swagger UI)
- **JJWT** (JSON Web Token implementation)
- **BCrypt** (password hashing)
- **JUnit 5 + H2** (testing)

## 📋 Prerequisites

Before running the application, ensure you have:

1. **Java 17** or later installed
   ```bash
   java -version
   ```

2. **Maven 3.6+** installed
   ```bash
   mvn -version
   ```

3. **MySQL 8.x** running locally (or via Docker)
   ```bash
   # Using Docker
   docker run -d --name mysql-expense-tracker \
     -e MYSQL_ROOT_PASSWORD=root \
     -e MYSQL_DATABASE=expense_tracker \
     -p 3306:3306 \
     mysql:8
   ```

## 🚀 Quick Start

### 1. Clone the repository
```bash
git clone <repository-url>
cd expense-tracker
```

### 2. Configure the database

Ensure MySQL is running and create the database:
```sql
CREATE DATABASE IF NOT EXISTS expense_tracker;
```

Or update `src/main/resources/application.yml` with your database credentials:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: root
```

### 3. Build the project
```bash
mvn clean install
```

### 4. Run the application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 5. Access Swagger UI

Open your browser and navigate to:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

## 📡 API Endpoints

### Authentication Endpoints (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Login and get JWT token |

### Expense Endpoints (Authenticated)

All expense endpoints require a valid JWT token in the `Authorization` header: `Bearer <token>`

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/expenses` | Create a new expense |
| GET | `/api/v1/expenses` | List expenses (paginated + filters) |
| GET | `/api/v1/expenses/{id}` | Get expense by ID |
| PATCH | `/api/v1/expenses/{id}` | Partially update an expense |
| DELETE | `/api/v1/expenses/{id}` | Delete an expense |

**Note:** Each user can only access their own expenses. User isolation is enforced at the repository level.

### Query Parameters for List Expenses

| Parameter | Type | Description |
|-----------|------|-------------|
| `page` | int | Page number (0-indexed) |
| `size` | int | Page size (default: 20) |
| `sort` | string | Sort field and direction (e.g., `expenseDate,desc`) |
| `from` | date | Filter expenses from date (ISO format: YYYY-MM-DD) |
| `to` | date | Filter expenses to date |
| `minAmount` | decimal | Minimum amount filter |
| `maxAmount` | decimal | Maximum amount filter |
| `category` | string | Filter by category |
| `search` | string | Search in description |

### Example Requests

**Register a New User:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe"
}
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

**Create Expense (with authentication):**
```bash
curl -X POST http://localhost:8080/api/v1/expenses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "amount": 99.99,
    "currency": "USD",
    "category": "FOOD",
    "description": "Lunch at restaurant",
    "expenseDate": "2024-01-15",
    "paymentMethod": "CREDIT_CARD",
    "items": [
      {
        "name": "Burger",
        "quantity": 2,
        "unitPrice": 15.99
      }
    ],
    "images": [
      {
        "s3Key": "receipts/2024/01/receipt-001.jpg",
        "url": "https://example.com/receipt.jpg",
        "type": "RECEIPT"
      }
    ]
  }'
```

**Get Expenses with Filters:**
```bash
curl "http://localhost:8080/api/v1/expenses?from=2024-01-01&to=2024-01-31&category=FOOD&minAmount=50"
```

**Get Single Expense:**
```bash
curl http://localhost:8080/api/v1/expenses/{expense-id}
```

**Update Expense:**
```bash
curl -X PATCH http://localhost:8080/api/v1/expenses/{expense-id} \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 120.00,
    "description": "Updated description"
  }'
```

**Delete Expense:**
```bash
curl -X DELETE http://localhost:8080/api/v1/expenses/{expense-id}
```

## 📁 Project Structure

```
src/main/java/com/ginotamaca/projects/expensetracker/
├── Main.java                          # Spring Boot entry point
├── config/
│   └── OpenApiConfig.java             # Swagger/OpenAPI configuration
├── controller/
│   └── ExpenseController.java         # REST controller
├── domain/
│   ├── entity/
│   │   ├── Expense.java               # Main expense entity
│   │   ├── ExpenseItem.java           # Line item entity
│   │   └── ExpenseImage.java          # Image/receipt entity
│   └── enums/
│       ├── Category.java              # Expense categories
│       └── ImageType.java             # Image types
├── dto/
│   ├── request/
│   │   ├── CreateExpenseRequest.java
│   │   ├── CreateExpenseItemRequest.java
│   │   ├── ImageRequest.java
│   │   └── UpdateExpenseRequest.java
│   └── response/
│       ├── ApiErrorResponse.java
│       ├── ExpenseResponse.java
│       ├── ExpenseItemResponse.java
│       └── ExpenseImageResponse.java
├── exception/
│   ├── EntityNotFoundException.java
│   └── GlobalExceptionHandler.java    # @ControllerAdvice
├── mapper/
│   └── ExpenseMapper.java             # MapStruct mapper
├── repository/
│   ├── ExpenseRepository.java
│   ├── ExpenseItemRepository.java
│   ├── ExpenseImageRepository.java
│   └── specification/
│       └── ExpenseSpecification.java  # JPA Specifications
└── service/
    ├── ExpenseService.java
    ├── S3Service.java                 # S3 interface
    └── impl/
        ├── ExpenseServiceImpl.java
        └── LocalS3StubService.java    # S3 stub implementation

src/main/resources/
├── application.yml                    # Main configuration
└── db/migration/
    └── V1__create_schema.sql          # Flyway migration
```

## 🗄️ Database Schema

The application uses three normalized tables:

- **expenses** - Main expense records
- **expense_items** - Line items for each expense
- **expense_images** - Receipt/image metadata

UUIDs are stored as `CHAR(36)` for portability.

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report
```

Tests use H2 in-memory database with MySQL compatibility mode.

## 📝 Categories

Available expense categories:
- `FOOD` - Food & Dining
- `TRANSPORTATION` - Transportation
- `GROCERIES` - Groceries
- `RENT` - Rent & Housing
- `UTILITIES` - Utilities
- `ENTERTAINMENT` - Entertainment
- `HEALTH` - Health & Medical
- `EDUCATION` - Education
- `SHOPPING` - Shopping
- `TRAVEL` - Travel
- `PERSONAL_CARE` - Personal Care
- `INSURANCE` - Insurance
- `SAVINGS` - Savings & Investments
- `GIFTS` - Gifts & Donations
- `OTHER` - Other

## 🔮 Future Improvements (TODOs)

1. **Enhanced Security**
   - Add AWS Cognito support
   - Add refresh token mechanism
   - Implement rate limiting

2. **S3 Integration**
   - Implement actual AWS S3 service for receipt uploads
   - Add pre-signed URL generation for secure uploads
   - Implement multipart uploads for large files

3. **Analytics & Reporting**
   - Add QueryDSL or jOOQ for complex queries
   - Implement expense analytics endpoints
   - Add monthly/yearly summary reports

4. **Additional Features**
   - Recurring expenses
   - Budget tracking
   - Export to CSV/PDF
   - Multi-currency support with exchange rates

## 📄 License

MIT License

---

## Run Checklist

- [ ] MySQL is running on localhost:3306
- [ ] Database `expense_tracker` exists
- [ ] Run `mvn clean install` (should pass)
- [ ] Run `mvn spring-boot:run`
- [ ] Access http://localhost:8080/swagger-ui.html
- [ ] POST an expense and GET it back ✅

