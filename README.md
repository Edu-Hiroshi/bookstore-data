# bookstore-data

REST API for a simple bookstore/library, built to practice Spring Boot concepts including JPA, Mockito, validation, JWT authentication, and Spring Security.

The API can publish email events to RabbitMQ for the [email-manager](https://github.com/Edu-Hiroshi/email-manager) microservice.


## General features

- CRUD operations for books, authors, and publishers;
- JWT-based authentication and role-based authorization;
- PostgreSQL persistence with Spring Data JPA;
- Input validation and error handling;
- Maven test suite and basic GitHub Actions CI;
- Basic operations for users (save and get) for email microservice integration (rabbitMQ message publishing).


## Dependencies

- Java 21
- Spring Boot 4.0.6
- Spring Data JPA
- Spring Security and JJWT
- PostgreSQL
- RabbitMQ
- Maven
- JUnit and Mockito


## Environment Variables

| Variable | Description |
| --- | --- |
| `DATASOURCE_URL` | Your PostgreSQL JDBC URL |
| `DATASOURCE_USERNAME` | Your PostgreSQL username |
| `DATASOURCE_PASSWORD` | Your PostgreSQL password |
| `RABBITMQ_ADDRESS` | Your RabbitMQ connection address |
| `JWT_EXPIRATION` | Token lifetime in milliseconds |
| `JWT_KEY` | A private secret key for signing JWTs |

## Getting Started

1. Create a PostgreSQL database named `bookstore`.
2. Start RabbitMQ locally or provide a reachable RabbitMQ address.
3. Set the environment variables.
4. Run the application in bash:

```bash
./mvnw spring-boot:run
```

4. Or in windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8081` by default.

## Running Tests

```bash
./mvnw test
```

or

```bash
./mvnw verify
```

## API Overview

| Resource | Base path | Operations                                 |
| --- | --- |--------------------------------------------|
| Authentication | `/auth` | Register and log in                        |
| Books | `/bookstore/books` | Create, read, update, delete, and get pages |
| Authors | `/bookstore/authors` | Create, read, update, and delete           |
| Publishers | `/bookstore/publishers` | Create, read, update, and delete           |
| Users | `/users` | Create and read                            |


## Build

The project is packaged with:

```bash
./mvnw clean package
```

The GitHub Actions workflow runs `./mvnw --batch-mode verify` for pushes to `main` and pull requests.


# Environment setup

Bash:
```bash
export DATASOURCE_URL="<your-postgresql-jdbc-url>"
export DATASOURCE_USERNAME="<your-postgresql-username>"
export DATASOURCE_PASSWORD="<your-postgresql-password>"
export RABBITMQ_ADDRESS="<your-rabbitmq-address>"
export JWT_EXPIRATION="<your-token-expiration-in-milliseconds>"
export JWT_KEY="<your-private-jwt-secret>"
```

PowerShell:

```powershell
$env:DATASOURCE_URL="<your-postgresql-jdbc-url>"
$env:DATASOURCE_USERNAME="<your-postgresql-username>"
$env:DATASOURCE_PASSWORD="<your-postgresql-password>"
$env:RABBITMQ_ADDRESS="<your-rabbitmq-address>"
$env:JWT_EXPIRATION="<your-token-expiration-in-milliseconds>"
$env:JWT_KEY="<your-private-jwt-secret>"
```
or replace them within your own IDE.


## Authentication

Register a user:

```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Ana",
    "email": "ana@example.com",
    "password": "secret",
    "roles": ["ROLE_CUSTOMER"]
  }'
```

Log in:

```bash
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "ana@example.com",
    "password": "secret"
  }'
```

The login response contains a JWT. Send it with protected requests:

```bash
curl http://localhost:8081/bookstore/books \
  -H "Authorization: Bearer <jwt-token>"
```

Available roles are `ROLE_STUDENT`, `ROLE_CUSTOMER`, and `ROLE_ADMIN`, with the configurations being found in (\bookstore\configs\SecurityConfig.java).

### Example:

Create a book:

```bash
curl -X POST http://localhost:8081/bookstore/books \
  -H "Authorization: Bearer <jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Two Piece",
    "publisherId": "<publisher-uuid>",
    "authorIds": ["<author-uuid>"],
    "reviewComment": "If One Piece is that good why isn't there... wait."
  }'
```


# Roadmap - TO DO

- Expand test coverage for remaining services and controllers
- Resolve known application bugs
- Improve validation and error responses
- Add complete OpenAPI/Swagger documentation
- Add Docker Compose for PostgreSQL and RabbitMQ