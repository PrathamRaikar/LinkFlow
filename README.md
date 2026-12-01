# LinkFlow

LinkFlow is a secure URL shortening backend built using Java and Spring Boot. It allows users to convert long URLs into short links, redirect users to their original destinations, and track link analytics.

## Features

- Short URL generation
- URL redirection
- User registration and login
- JWT-based authentication
- Secure password hashing using BCrypt
- URL expiration
- Click tracking and analytics
- User-specific URL management
- REST API
- Input validation
- Centralized exception handling
- API documentation using Swagger UI
- Automated testing

## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- MySQL
- Spring Security
- JWT
- Maven
- JUnit 5
- Mockito
- MockMvc
- Swagger / OpenAPI

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and obtain JWT |

### URL Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/urls` | Create a short URL |
| GET | `/{shortCode}` | Redirect to original URL |
| GET | `/api/urls/my` | Get URLs belonging to authenticated user |
| GET | `/api/urls/{shortCode}/analytics` | Get URL analytics |

## Authentication

LinkFlow uses JWT-based authentication.

Users register and log in through the authentication endpoints. Upon successful login, a JWT token is generated and used to access protected endpoints.

Protected endpoints require the following HTTP header:

`Authorization: Bearer <your-token>`

## Running Locally

### Prerequisites

- Java 21
- MySQL 8
- Git

### Setup

1. Clone the repository.

   ```bash
   git clone https://github.com/PrathamRaikar/LinkFlow.git
   ```

2. Navigate into the project directory.

   ```bash
   cd LinkFlow
   ```

3. Configure your MySQL database and application properties.

4. Configure the required environment variables:

   - `SPRING_DATASOURCE_URL`
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
   - `JWT_SECRET`

5. Run the application.

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

The backend will run at:

`http://localhost:8080`

## API Documentation

Swagger UI is available locally at:

`http://localhost:8080/swagger-ui/index.html`

## Testing

Run the test suite using Maven:

```powershell
.\mvnw.cmd test
```

The project includes unit tests and integration tests covering URL creation, validation, authentication, security, click tracking, and user-specific access.

## Deployment

LinkFlow is deployed using Railway.

The deployed application uses Railway-hosted MySQL for database persistence and environment variables for configuration and secret management.

## Project Status

LinkFlow is deployed and functional. The project includes URL shortening, redirection, authentication, URL expiration, click analytics, user-specific URL management, security, automated testing, and API documentation.

The application has been deployed to Railway, and its core API functionalities have been tested through Swagger UI.
