# Loan Evaluation Service - Development Notes

## Overall Approach and Architecture

This project implements a Spring Boot REST service for evaluating loan applications and determining approval based on defined business rules. The application follows a clean, layered architecture with clear separation of concerns.

### Architecture Layers

1. **Controller Layer** - REST API endpoints for loan application operations
2. **Service Layer** - Business logic for loan evaluation, EMI calculation, and risk classification
3. **Domain Layer** - JPA entities representing the core business objects
4. **DTO Layer** - Data Transfer Objects for request/response handling
5. **Repository Layer** - Data access layer using Spring Data JPA
6. **Exception Layer** - Centralized exception handling

### Key Components

- **LoanApplicationController** - REST controller handling POST /applications endpoint
- **LoanEvaluationService** - Main service orchestrating the loan evaluation process
- **EmiCalculatorService** - Service for EMI calculations using the standard formula
- **RiskClassificationService** - Service for risk band classification and interest rate calculation
- **LoanApplicationRepository** - JPA repository for audit storage

## Key Design Decisions and Rationale

### 1. BigDecimal for Financial Calculations
**Decision**: Used `BigDecimal` for all monetary and interest rate calculations.

**Rationale**: 
- `BigDecimal` provides precise decimal arithmetic without floating-point errors
- Required for accurate financial calculations
- Specified in the requirements with scale of 2 and `RoundingMode.HALF_UP`

### 2. Embedded Domain Objects
**Decision**: Used `@Embeddable` for `Applicant` and `Loan` objects within `LoanApplication`.

**Rationale**:
- Applicant and Loan are value objects that don't have independent identity
- Simplifies the database schema by avoiding unnecessary joins
- Maintains data integrity by keeping related data together

### 3. Separate Service Classes
**Decision**: Split business logic into three service classes:
- `LoanEvaluationService` - Main orchestration
- `EmiCalculatorService` - EMI calculations
- `RiskClassificationService` - Risk and interest rate calculations

**Rationale**:
- Single Responsibility Principle - each service has a clear, focused purpose
- Better testability - each service can be unit tested independently
- Reusability - services can be reused in different contexts
- Maintainability - easier to modify or extend individual components

### 4. DTO Pattern for API Layer
**Decision**: Used separate DTOs for request and response instead of exposing domain entities.

**Rationale**:
- Decouples API contract from internal domain model
- Allows for different validation rules on input vs. internal representation
- Provides flexibility to change internal implementation without affecting API
- Enables different serialization requirements for input/output

### 5. Centralized Exception Handling
**Decision**: Implemented `GlobalExceptionHandler` using `@RestControllerAdvice`.

**Rationale**:
- Consistent error response format across the application
- Centralized error handling logic
- Cleaner controller code without try-catch blocks
- Better separation of concerns

### 6. UUID for Application ID
**Decision**: Used `UUID` as the primary key for `LoanApplication`.

**Rationale**:
- Globally unique identifiers suitable for distributed systems
- No risk of ID collision across different environments
- Secure - not predictable like sequential IDs
- Standard practice for modern applications

## Trade-offs Considered

### 1. In-Memory Database vs. Production Database
**Trade-off**: Used H2 in-memory database for development/testing.

**Considerations**:
- **Pros**: Fast, no setup required, perfect for development and testing
- **Cons**: Not suitable for production, data lost on restart
- **Decision**: Appropriate for this exercise; production would use PostgreSQL/MySQL

### 2. Validation Approach
**Trade-off**: Used Bean Validation annotations on DTOs vs. manual validation in service layer.

**Considerations**:
- **Pros**: Declarative, less boilerplate, automatic error messages
- **Cons**: Limited to simple validations, complex business rules still need service layer
- **Decision**: Used both - Bean Validation for basic constraints, service layer for business rules

### 3. Error Response Structure
**Trade-off**: Simple error message vs. detailed error structure.

**Considerations**:
- **Pros of detailed**: Better debugging, clearer user feedback
- **Cons of detailed**: Potential information leakage, more complex
- **Decision**: Used detailed structure with field-level errors for validation, generic for system errors

### 4. Test Coverage Strategy
**Trade-off**: Unit tests only vs. unit + integration tests.

**Considerations**:
- **Pros of unit only**: Faster, simpler, focuses on business logic
- **Cons of unit only**: Doesn't test full integration
- **Decision**: Comprehensive unit tests for core logic; integration tests would be added in production

## Assumptions Made

1. **Interest Rate Calculation**: Assumed the base rate and premiums are additive as specified in requirements.

2. **EMI Calculation**: Used the standard EMI formula with monthly compounding as specified.

3. **Risk Band Classification**: Assumed credit score ranges are inclusive (e.g., 750+ includes 750).

4. **Age Calculation**: Assumed age at maturity is calculated as `age + (tenureMonths / 12)` using integer division.

5. **Employment Types**: Assumed only two employment types: SALARIED and SELF_EMPLOYED.

6. **Loan Purposes**: Assumed three loan purposes: PERSONAL, HOME, AUTO.

7. **Rejection Reasons**: Assumed rejection reasons are stored as comma-separated strings for simplicity.

8. **Timestamps**: Assumed `createdAt` and `updatedAt` are set automatically on entity creation/update.

## Potential Improvements with More Time

### 1. Enhanced Validation
- Add custom validators for complex business rules
- Validate employment type and loan purpose against enum values
- Add cross-field validation (e.g., loan amount limits based on purpose)

### 2. Additional Features
- Support for multiple loan offers with different tenures
- Loan application status tracking and updates
- Ability to retrieve loan application by ID
- Pagination for listing loan applications
- Search and filter capabilities

### 3. Security Enhancements
- Add authentication and authorization
- Rate limiting for API endpoints
- Input sanitization to prevent injection attacks
- Audit logging for all operations

### 4. Performance Optimizations
- Caching for frequently accessed data (e.g., interest rate configurations)
- Database indexing for common queries
- Async processing for non-critical operations
- Connection pooling configuration

### 5. Monitoring and Observability
- Add health check endpoints
- Implement metrics collection (e.g., application rate, approval rate)
- Distributed tracing for request flow
- Structured logging with correlation IDs

### 6. Testing Improvements
- Integration tests with TestContainers
- Performance/load testing
- Contract testing for API consumers
- Mutation testing for test quality verification

### 7. Documentation
- OpenAPI/Swagger documentation for API
- API versioning strategy
- Client SDK generation
- Postman collection for API testing

### 8. Database Enhancements
- Flyway/Liquibase for database migrations
- Soft delete for loan applications
- Database partitioning for large datasets
- Read replicas for reporting queries

### 9. Business Logic Refinements
- Configurable business rules (e.g., interest rates, thresholds)
- Support for different loan products with different rules
- EMI moratorium support
- Prepayment and foreclosure calculations

### 10. DevOps and Deployment
- Docker containerization
- CI/CD pipeline configuration
- Environment-specific configurations
- Blue-green deployment support

## How to Run the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Running the Application
```bash
# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`.

### API Endpoint
- **POST /applications** - Create and evaluate a loan application

### H2 Console
- Access H2 database console at `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:loandb`
- Username: `sa`
- Password: (empty)

### Running Tests
```bash
# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report
```

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── loanplatform/
│   │           ├── LoanEvaluationApplication.java
│   │           ├── controller/
│   │           │   └── LoanApplicationController.java
│   │           ├── domain/
│   │           │   ├── Applicant.java
│   │           │   ├── Loan.java
│   │           │   └── LoanApplication.java
│   │           ├── dto/
│   │           │   ├── ApplicantRequest.java
│   │           │   ├── ErrorResponse.java
│   │           │   ├── LoanApplicationRequest.java
│   │           │   ├── LoanApplicationResponse.java
│   │           │   ├── LoanRequest.java
│   │           │   └── OfferResponse.java
│   │           ├── exception/
│   │           │   └── GlobalExceptionHandler.java
│   │           ├── repository/
│   │           │   └── LoanApplicationRepository.java
│   │           └── service/
│   │               ├── EmiCalculatorService.java
│   │               ├── LoanEvaluationService.java
│   │               └── RiskClassificationService.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/
            └── loanplatform/
                └── service/
                    ├── EmiCalculatorServiceTest.java
                    ├── LoanEvaluationServiceTest.java
                    └── RiskClassificationServiceTest.java
```

## Commit Strategy

The project will be committed incrementally following these logical steps:

1. **Project Setup** - Initial Spring Boot project structure and configuration
2. **Domain Models** - Create Applicant, Loan, and LoanApplication entities
3. **DTOs** - Create request and response DTOs
4. **Service Layer** - Implement EMI calculator, risk classification, and loan evaluation services
5. **Repository** - Create JPA repository for data access
6. **Controller** - Implement REST controller with validation
7. **Exception Handling** - Add global exception handler
8. **Tests** - Write comprehensive unit tests
9. **Documentation** - Add development notes and README

Each commit will have a clear, imperative-style message describing the change.
