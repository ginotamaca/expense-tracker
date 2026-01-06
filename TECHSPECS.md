# Technical Specifications

> **Note:** For project overview and setup instructions, see [README.md](README.md)

## 🏗️ Architecture Overview

This is a Spring Boot 3.x REST API following a layered architecture:
- **Controller Layer**: REST endpoints with validation
- **Service Layer**: Business logic and orchestration
- **Repository Layer**: Data access with JPA specifications
- **Security Layer**: JWT-based authentication with user isolation

## 📁 Project Structure

```
src/main/java/com/ginotamaca/projects/expensetracker/
├── Main.java                          # Spring Boot entry point
├── config/
│   ├── OpenApiConfig.java             # Swagger/OpenAPI configuration
│   └── DevDataLoader.java             # Dev profile data seeding
├── controller/
│   ├── AuthController.java            # Authentication endpoints
│   └── ExpenseController.java         # Expense CRUD endpoints
├── domain/
│   ├── entity/
│   │   ├── User.java                  # User entity
│   │   ├── Expense.java               # Main expense entity
│   │   ├── ExpenseItem.java           # Line item entity
│   │   └── ExpenseImage.java          # Image/receipt entity
│   └── enums/
│       ├── Category.java              # Expense categories
│       └── ImageType.java             # Image types
├── dto/
│   ├── request/
│   │   ├── RegisterRequest.java       # User registration
│   │   ├── LoginRequest.java          # User login
│   │   ├── CreateExpenseRequest.java
│   │   ├── CreateExpenseItemRequest.java
│   │   ├── ImageRequest.java
│   │   └── UpdateExpenseRequest.java
│   └── response/
│       ├── AuthResponse.java          # JWT token response
│       ├── ApiErrorResponse.java
│       ├── ExpenseResponse.java
│       ├── ExpenseItemResponse.java
│       └── ExpenseImageResponse.java
├── exception/
│   ├── BadRequestException.java
│   ├── EntityNotFoundException.java
│   └── GlobalExceptionHandler.java    # @ControllerAdvice
├── mapper/
│   ├── ExpenseMapper.java             # MapStruct mapper for expenses
│   └── ExpenseImageMapper.java        # MapStruct mapper for expense images
├── repository/
│   ├── UserRepository.java
│   ├── ExpenseRepository.java
│   ├── ExpenseItemRepository.java
│   ├── ExpenseImageRepository.java
│   └── specification/
│       └── ExpenseSpecification.java  # JPA Specifications for dynamic queries
├── security/
│   ├── JwtService.java                # JWT token generation/validation
│   ├── JwtAuthenticationFilter.java   # JWT filter for requests
│   └── SecurityConfig.java            # Spring Security configuration
├── user/
│   ├── AuthenticatedUser.java         # UserDetails implementation
│   ├── UserContextHolder.java         # Request-scoped user context
│   └── UserExtractor.java             # Extract user from SecurityContext
└── service/
    ├── AuthService.java               # Authentication interface
    ├── ExpenseService.java            # Expense business logic interface
    ├── S3Service.java                 # S3 interface
    └── impl/
        ├── AuthServiceImpl.java       # Auth implementation
        ├── ExpenseServiceImpl.java    # Expense implementation
        ├── AwsS3Service.java          # AWS S3 SDK v2 implementation
        └── LocalS3StubService.java    # S3 stub for testing

src/main/resources/
├── application.yml                    # Main configuration
└── db/migration/
    └── V1__create_schema.sql          # Flyway migration

src/test/java/
├── UserIsolationIT.java               # Integration test for user isolation
├── controller/
│   └── ExpenseControllerTest.java
├── repository/
│   └── ExpenseRepositoryIntegrationTest.java
├── security/
│   └── JwtServiceTest.java
├── service/
│   ├── AuthServiceTest.java
│   └── ExpenseServiceTest.java
└── user/
    └── UserContextHolderTest.java
```

## 🗄️ Database Schema

The application uses four normalized tables with UUID primary keys:

### Users Table
```sql
CREATE TABLE users (
    id CHAR(36) NOT NULL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_email (email)
);
```

### Expenses Table
```sql
CREATE TABLE expenses (
    id CHAR(36) NOT NULL PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    currency CHAR(3) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    expense_date DATE NOT NULL,
    payment_method VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_expenses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_expenses_user_id (user_id),
    INDEX idx_expenses_expense_date (expense_date),
    INDEX idx_expenses_category (category),
    INDEX idx_expenses_amount (amount)
);
```

### Expense Items Table
```sql
CREATE TABLE expense_items (
    id CHAR(36) NOT NULL PRIMARY KEY,
    expense_id CHAR(36) NOT NULL,
    name VARCHAR(255) NOT NULL,
    quantity INT DEFAULT 1,
    unit_price DECIMAL(19,4) NOT NULL,
    total_price DECIMAL(19,4) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (expense_id) REFERENCES expenses(id) ON DELETE CASCADE,
    INDEX idx_expense_items_expense_id (expense_id)
);
```

### Expense Images Table
```sql
CREATE TABLE expense_images (
    id CHAR(36) NOT NULL PRIMARY KEY,
    expense_id CHAR(36) NOT NULL,
    s3_key VARCHAR(512),
    url VARCHAR(1024),
    content_type VARCHAR(100) COMMENT 'MIME type of the image',
    size_bytes BIGINT COMMENT 'File size in bytes',
    image_type VARCHAR(20) DEFAULT 'RECEIPT' COMMENT 'RECEIPT, OTHER',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (expense_id) REFERENCES expenses(id) ON DELETE CASCADE,
    INDEX idx_expense_images_expense_id (expense_id)
);
```

**Design Notes:**
- UUIDs stored as `CHAR(36)` for portability across different databases
- All timestamps in UTC
- Cascade delete ensures orphaned records are cleaned up
- Indexes on foreign keys and frequently queried columns

## 📡 API Reference

### Authentication Endpoints (Public)

#### POST /api/v1/auth/register
Register a new user account.

**Request Body:**
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}
```

**Response (201 Created):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe"
}
```

**Validation Rules:**
- `username`: 3-50 characters, unique
- `email`: valid email format, unique
- `password`: 8-100 characters, BCrypt hashed

#### POST /api/v1/auth/login
Authenticate and receive a JWT token.

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe"
}
```

**Error Response (400 Bad Request):**
```json
{
  "status": 400,
  "message": "Invalid username or password",
  "timestamp": "2026-01-06T10:30:00Z"
}
```

### Expense Endpoints (Authenticated)

All endpoints require: `Authorization: Bearer <jwt-token>`

**User Isolation:** Each user can only access their own expenses. Attempting to access another user's expense returns 404.

#### POST /api/v1/expenses
Create a new expense.

**Request Body:**
```json
{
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
}
```

**Response (201 Created):**
```json
{
  "id": "d290f1ee-6c54-4b01-90e6-d701748f0851",
  "amount": 99.99,
  "currency": "USD",
  "category": "FOOD",
  "categoryDisplayName": "Food & Dining",
  "description": "Lunch at restaurant",
  "expenseDate": "2024-01-15",
  "paymentMethod": "CREDIT_CARD",
  "createdAt": "2024-01-15T14:30:00Z",
  "updatedAt": "2024-01-15T14:30:00Z",
  "items": [...],
  "images": [...]
}
```

#### GET /api/v1/expenses
List expenses with pagination and filtering.

**Query Parameters:**

| Parameter | Type | Required | Description | Example |
|-----------|------|----------|-------------|---------|
| `page` | int | No | Page number (0-indexed) | `0` |
| `size` | int | No | Page size (default: 20) | `10` |
| `sort` | string | No | Sort field and direction | `expenseDate,desc` |
| `from` | date | No | Filter from date (ISO 8601) | `2024-01-01` |
| `to` | date | No | Filter to date | `2024-01-31` |
| `minAmount` | decimal | No | Minimum amount | `50.00` |
| `maxAmount` | decimal | No | Maximum amount | `500.00` |
| `category` | string | No | Filter by category | `FOOD` |
| `search` | string | No | Search in description | `restaurant` |

**Example Request:**
```bash
GET /api/v1/expenses?from=2024-01-01&to=2024-01-31&category=FOOD&minAmount=50&page=0&size=10&sort=expenseDate,desc
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": "d290f1ee-6c54-4b01-90e6-d701748f0851",
      "amount": 99.99,
      "currency": "USD",
      "category": "FOOD",
      "categoryDisplayName": "Food & Dining",
      "description": "Lunch at restaurant",
      "expenseDate": "2024-01-15",
      "paymentMethod": "CREDIT_CARD",
      "createdAt": "2024-01-15T14:30:00Z",
      "updatedAt": "2024-01-15T14:30:00Z",
      "items": [],
      "images": []
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {
      "sorted": true,
      "unsorted": false,
      "empty": false
    }
  },
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 1,
  "empty": false
}
```

#### GET /api/v1/expenses/{id}
Get a single expense by ID.

**Response (200 OK):** Single expense object
**Response (404 Not Found):** If expense doesn't exist or belongs to another user

#### PATCH /api/v1/expenses/{id}
Partially update an expense.

**Request Body (all fields optional):**
```json
{
  "amount": 120.00,
  "description": "Updated description",
  "category": "GROCERIES"
}
```

**Response (200 OK):** Updated expense object

#### DELETE /api/v1/expenses/{id}
Delete an expense.

**Response (204 No Content):** Successfully deleted
**Response (404 Not Found):** If expense doesn't exist or belongs to another user

#### POST /api/v1/expenses/{id}/images
Upload a receipt image to an expense.

**Request:** `multipart/form-data`
- `file` (required): Image file (JPEG, PNG, or WebP)
- `imageType` (optional): `RECEIPT` or `OTHER` (default: `RECEIPT`)

**File Validation:**
- **Allowed types:** `image/jpeg`, `image/png`, `image/webp`
- **Max size:** 10MB

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "expenseId": "d290f1ee-6c54-4b01-90e6-d701748f0851",
  "s3Key": "receipts/2024/01/user-abc/uuid.jpg",
  "url": "https://bucket.s3.region.amazonaws.com/receipts/2024/01/user-abc/uuid.jpg",
  "contentType": "image/jpeg",
  "sizeBytes": 2048576,
  "imageType": "RECEIPT",
  "uploadedAt": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- **400 Bad Request:** Invalid file type, oversized file, or empty file
- **404 Not Found:** Expense not found or belongs to another user

**Example cURL:**
```bash
curl -X POST http://localhost:8080/api/v1/expenses/{expenseId}/images \
  -H "Authorization: Bearer <your-token>" \
  -F "file=@receipt.jpg" \
  -F "imageType=RECEIPT"
```

## 📝 Expense Categories

The system supports the following predefined categories:

| Enum Value | Display Name | Use Case |
|------------|--------------|----------|
| `FOOD` | Food & Dining | Restaurants, takeout, dining |
| `TRANSPORTATION` | Transportation | Gas, public transit, rideshares |
| `GROCERIES` | Groceries | Supermarket, food shopping |
| `RENT` | Rent & Housing | Rent, mortgage, HOA fees |
| `UTILITIES` | Utilities | Electric, water, internet, phone |
| `ENTERTAINMENT` | Entertainment | Movies, concerts, streaming |
| `HEALTH` | Health & Medical | Doctor, pharmacy, insurance |
| `EDUCATION` | Education | Tuition, books, courses |
| `SHOPPING` | Shopping | Clothing, electronics, general |
| `TRAVEL` | Travel | Hotels, flights, vacation |
| `PERSONAL_CARE` | Personal Care | Haircut, spa, cosmetics |
| `INSURANCE` | Insurance | Life, auto, health insurance |
| `SAVINGS` | Savings & Investments | Retirement, stocks, savings |
| `GIFTS` | Gifts & Donations | Presents, charity, tips |
| `OTHER` | Other | Miscellaneous expenses |

Categories are validated at the controller level via Jakarta Validation.

## 🔒 Security Architecture

### JWT Authentication Flow

1. **Registration/Login**: User provides credentials → receives JWT token
2. **Token Structure**: 
   - Subject: User ID (UUID)
   - Claim: Username
   - Expiration: 24 hours (configurable)
   - Signature: HMAC-SHA256
3. **Request Authentication**: 
   - Client sends token in `Authorization: Bearer <token>` header
   - `JwtAuthenticationFilter` validates token
   - Extracts user ID and sets in `UserContextHolder` (request-scoped)
   - Populates Spring Security `Authentication`
4. **User Isolation**:
   - All expense queries automatically filter by `user_id`
   - Repository methods enforce user ownership
   - `UserContextHolder.requireUserId()` used in service layer

### Password Security
- BCrypt hashing with Spring Security's `PasswordEncoder`
- Minimum 8 characters enforced
- Password never returned in responses

### Configuration
```yaml
app:
  jwt:
    secret: <base64-encoded-secret>  # Min 256 bits for HS256
    expiration-ms: 86400000          # 24 hours
```

## 🧪 Testing Strategy

### Unit Tests
- **Controller Layer**: `@WebMvcTest` with mocked services
- **Service Layer**: `@ExtendWith(MockitoExtension.class)` with mocked repositories
- **Repository Layer**: N/A (covered by integration tests)
- **Security**: JWT token generation/validation tests

### Integration Tests
- **Database**: H2 in-memory with MySQL compatibility mode
- **Context**: Full Spring Boot context with `@SpringBootTest`
- **User Isolation**: `UserIsolationIT` verifies cross-user access prevention
- **Flyway**: Disabled in test profile, using JPA `create-drop`

### Test Configuration
```yaml
# src/test/resources/application-test.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
  flyway:
    enabled: false
```

### Running Tests
```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=UserIsolationIT

# With coverage
mvn test jacoco:report
```

## 🔧 Configuration Reference

### Application Properties

```yaml
spring:
  application:
    name: expense-tracker
  
  # Database
  datasource:
    url: jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&serverTimezone=UTC
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  # JPA/Hibernate
  jpa:
    hibernate:
      ddl-auto: validate              # Never use 'update' in production
    show-sql: true                     # Disable in production
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect
  
  # Flyway
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true

# JWT Configuration
app:
  jwt:
    secret: <your-base64-secret>       # Generate with: openssl rand -base64 32
    expiration-ms: 86400000            # 24 hours
  
  # S3 Configuration
  s3:
    enabled: true                      # Set to true to enable AWS S3 uploads
    bucket-name: expense-tracker-receipts
    region: us-east-1
    access-key: <your-aws-access-key>
    secret-key: <your-aws-secret-key>
    max-file-size-mb: 10
    allowed-content-types: image/jpeg,image/png,image/webp

# Server
server:
  port: 8080

# OpenAPI/Swagger
springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
    operationsSorter: method

# Logging
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
    com.ginotamaca.projects.expensetracker: DEBUG
```

### Environment-Specific Profiles

```bash
# Development (with DevDataLoader)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## 📦 Dependencies

Key dependencies from `pom.xml`:

```xml
<!-- Spring Boot Starters -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>

<!-- Database -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>

<!-- Utilities -->
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
    <version>1.5.5.Final</version>
</dependency>
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
</dependency>

<!-- Documentation -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>

<!-- AWS SDK v2 for S3 -->
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>s3</artifactId>
    <version>2.21.29</version>
</dependency>

<!-- Testing -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

## 🚀 Deployment Considerations

### Pre-Production Checklist
- [ ] Change `hibernate.ddl-auto` to `validate`
- [ ] Disable SQL logging (`show-sql: false`)
- [ ] Use environment variables for secrets
- [ ] Configure proper logging levels
- [ ] Enable HTTPS/TLS
- [ ] Configure CORS properly
- [ ] Set up database connection pooling
- [ ] Configure JWT secret rotation
- [ ] Add rate limiting
- [ ] Set up monitoring and alerting

### Database Migrations
- Always use Flyway for schema changes
- Never modify existing migrations
- Test migrations on staging environment first
- Keep migrations idempotent when possible
- Include rollback procedures in documentation

---

For setup and running instructions, see [README.md](README.md)

