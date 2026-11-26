# ExpenseTracker

A RESTful expense tracking application built with Java and Spring Boot. It allows authenticated users to manage their personal expenses, organize them by category, and track their spending over different time periods.

## Features

- **User Authentication:** JWT-based authentication using Spring Security.
- **Expense Management:** Create, retrieve, update, and delete expenses.
- **Category Filtering:** Filter expenses by category.
- **Date Filtering:** Retrieve expenses for a specific date.
- **Period Filtering:** Filter expenses by:
    - This week
    - Last week
    - This month
    - Last month
- **Expense Summaries:** Calculate total spending for retrieved expenses.
- **Input Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Exception Handling:** Centralized exception handling with meaningful HTTP responses.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.1.1 | Application framework |
| Spring Security | Authentication and authorization |
| JWT | Stateless authentication |
| Spring Data JPA | Database access and ORM |
| Hibernate | ORM implementation |
| H2 Database | Relational database |
| Maven | Dependency management and build tool |
| JUnit 5 | Testing |
| Mockito | Unit testing and mocking |
| MockMvc | Controller testing |

## Architecture

The application follows a layered architecture:

```text
Controller Layer
       |
       v
Service Layer
       |
       v
Repository Layer
       |
       v
H2 Database
```

**Controller Layer**
- Handles HTTP requests and responses.
- Extracts authenticated user information from JWT.
- Validates incoming request data.

**Service Layer**
- Contains business logic.
- Handles expense ownership and filtering.
- Calculates expense totals.
- Converts entities into response DTOs.

**Repository Layer**
- Handles database operations.
- Uses Spring Data JPA derived query methods.
- Retrieves expenses based on user, category, and date conditions.

## Database Relationships

The application contains three main entities:

- **User:** Stores user account information.
- **Expense:** Stores expense details, including amount, date, and description.
- **Category:** Represents expense categories.

Entity relationships:

```text
User (1) -------- (*) Expense

Category (1) ---- (*) Expense
```

Each expense belongs to one user and one category.

## Authentication

The application uses JWT-based stateless authentication.

Authentication flow:

1. A user registers an account.
2. The user authenticates through the login endpoint.
3. The application issues a JWT.
4. The client includes the token in subsequent requests.
5. Spring Security validates the JWT.
6. The application identifies the authenticated user using the JWT subject.

Protected endpoints use the authenticated user's identity rather than trusting a user ID supplied by the client.

## API Endpoints

Base path: `/expense`

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/user` | Register a user | Not required |
| POST | `/auth/login` | Authenticate and obtain a JWT | Not required |
| POST | `/expense` | Create an expense | Required |
| GET | `/expense/{id}` | Retrieve a specific expense | Required |
| GET | `/expense/me/expenses` | Retrieve and filter personal expenses | Required |
| PUT | `/expense/{id}` | Update an expense | Required |
| DELETE | `/expense/{id}` | Delete an expense | Required |

### Expense Filtering

The endpoint `/expense/me/expenses` supports optional query parameters.

| Parameter | Description |
|---|---|
| `categoryId` | Filter by expense category |
| `date` | Filter by a specific date |
| `period` | Filter by a predefined period |

Supported period values:

```text
THIS_WEEK
LAST_WEEK
THIS_MONTH
LAST_MONTH
```

Examples:

Retrieve all personal expenses:

```http
GET /expense/me/expenses
```

Filter by category:

```http
GET /expense/me/expenses?categoryId=1
```

Filter by date:

```http
GET /expense/me/expenses?date=2026-11-12
```

Filter by period:

```http
GET /expense/me/expenses?period=THIS_MONTH
```

Combine category and period:

```http
GET /expense/me/expenses?categoryId=1&period=THIS_MONTH
```

Combine category and date:

```http
GET /expense/me/expenses?categoryId=1&date=2026-11-12
```

Date and period filters cannot be used together.

## Example Expense Request

```http
POST /expense
Authorization: Bearer <JWT>
Content-Type: application/json
```

```json
{
    "categoryId": 1,
    "amount": 100.00,
    "date": "2026-11-12",
    "description": "Lunch"
}
```

## Example Expense Response

```json
{
    "id": 1,
    "amount": 100.00,
    "categoryName": "Food",
    "description": "Lunch",
    "date": "2026-11-12"
}
```

## Exception Handling

The application uses centralized exception handling with `@RestControllerAdvice`.

Examples:

| HTTP Status | Description |
|---|---|
| 400 Bad Request | Invalid request data or validation failure |
| 401 Unauthorized | Missing or invalid authentication |
| 404 Not Found | Requested resource does not exist |

## Testing

The project includes tests across three testing layers:

**1. Service Unit Testing**
- JUnit 5
- Mockito
- ArgumentCaptor
- Exception testing
- Repository interaction verification

**2. Controller Testing**
- MockMvc
- WebMvcTest
- JWT request simulation
- HTTP status verification
- JSON response assertions
- Request validation testing

**3. Repository Testing**
- DataJpaTest
- H2 database
- Derived query testing
- Entity relationship testing
- User ownership and date filtering verification

The latest recorded test run completed with 31 tests and zero failures.

## Running the Application

### Requirements

- JDK 21
- Maven (or Maven Wrapper, if included)

### Clone the repository

```bash
git clone <https://github.com/Vusalo6/ExpenseTracker
cd ExpenseTracker
```

### Run the application

If Maven Wrapper is included:

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Alternatively, with Maven installed:

```bash
mvn spring-boot:run
```

You can also run the Spring Boot main application class directly from IntelliJ IDEA.

### Run tests

With Maven Wrapper:

```powershell
.\mvnw.cmd clean test
```

With Maven installed:

```bash
mvn clean test
```

## What I Learned

Through developing this project, I gained practical experience with:

- Designing RESTful APIs using Spring Boot.
- Implementing JWT authentication and authorization.
- Managing entity relationships with Spring Data JPA.
- Separating application responsibilities using layered architecture.
- Implementing DTOs and request validation.
- Handling exceptions centrally.
- Writing unit, controller, and repository tests.
- Understanding Hibernate persistence contexts and transaction management.
- Using Git and Maven in a Java development workflow.

---

**Project:** ExpenseTracker  
**Language:** Java 21  
**Framework:** Spring Boot