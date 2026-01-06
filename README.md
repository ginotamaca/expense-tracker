# Expense Tracker API

A Spring Boot 3.x REST API for managing personal expenses with support for multi-user authentication, expense items, receipt images, and category-based organization.

> 📘 **For detailed technical specifications, API reference, and architecture documentation, see [TECHSPECS.md](TECHSPECS.md)**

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
- **AWS SDK v2** (S3 file storage)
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

## 📡 API Endpoints Overview

### Authentication (Public)
- `POST /api/v1/auth/register` - Register a new user
- `POST /api/v1/auth/login` - Login and receive JWT token

### Expenses (Requires Authentication)
- `POST /api/v1/expenses` - Create expense
- `GET /api/v1/expenses` - List expenses (with filters & pagination)
- `GET /api/v1/expenses/{id}` - Get expense by ID
- `PATCH /api/v1/expenses/{id}` - Update expense
- `DELETE /api/v1/expenses/{id}` - Delete expense
- `POST /api/v1/expenses/{id}/images` - Upload receipt image (multipart/form-data)

**Authentication:** All expense endpoints require `Authorization: Bearer <token>` header.

**User Isolation:** Each user can only access their own expenses.

> 📘 **For complete API documentation with request/response examples, see [TECHSPECS.md](TECHSPECS.md#-api-reference)**

## 🚀 Quick Start Examples

**1. Register a user:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","email":"john@example.com","password":"password123"}'
```

**2. Login and get token:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","password":"password123"}'
```

**3. Create an expense (use token from step 2):**
```bash
curl -X POST http://localhost:8080/api/v1/expenses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-token>" \
  -d '{
    "amount": 99.99,
    "currency": "USD",
    "category": "FOOD",
    "description": "Lunch",
    "expenseDate": "2024-01-15",
    "paymentMethod": "CREDIT_CARD"
  }'
```

**4. List your expenses:**
```bash
curl "http://localhost:8080/api/v1/expenses?category=FOOD&from=2024-01-01" \
  -H "Authorization: Bearer <your-token>"
```

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=UserIsolationIT

# Run with coverage report
mvn test jacoco:report
```

Tests use H2 in-memory database with MySQL compatibility mode.

> 📘 **For testing strategy and configuration details, see [TECHSPECS.md](TECHSPECS.md#-testing-strategy)**

## 📚 Documentation

- **[TECHSPECS.md](TECHSPECS.md)** - Complete technical specifications including:
  - Architecture overview
  - Detailed project structure
  - Database schema
  - Complete API reference with examples
  - Security architecture
  - Testing strategy
  - Configuration reference
  - Deployment considerations

## 🗂️ Available Expense Categories

`FOOD`, `TRANSPORTATION`, `GROCERIES`, `RENT`, `UTILITIES`, `ENTERTAINMENT`, `HEALTH`, `EDUCATION`, `SHOPPING`, `TRAVEL`, `PERSONAL_CARE`, `INSURANCE`, `SAVINGS`, `GIFTS`, `OTHER`

> 📘 **For category descriptions and display names, see [TECHSPECS.md](TECHSPECS.md#-expense-categories)**

## 🔮 Future Improvements (TODOs)

1. **Enhanced Security**
   - Add AWS Cognito support
   - Add refresh token mechanism
   - Implement rate limiting

2. **S3 Enhancements**
   - Add pre-signed URL generation for secure direct uploads
   - Implement multipart uploads for large files
   - Add S3 orphaned file cleanup job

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

## ✅ Run Checklist

- [ ] MySQL is running on `localhost:3306`
- [ ] Database `expense_tracker` exists
- [ ] Run `mvn clean install` (should pass all tests)
- [ ] Run `mvn spring-boot:run`
- [ ] Access Swagger UI at http://localhost:8080/swagger-ui.html
- [ ] Register a user via `/api/v1/auth/register`
- [ ] Login and get JWT token via `/api/v1/auth/login`
- [ ] Create an expense with the token
- [ ] Retrieve your expense ✅

## 📄 License

MIT License

