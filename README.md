# URL Shortener

A backend URL shortening service built with Spring Boot.

It allows users to create short URLs, redirect to the original URLs, set expiration times, and track URL usage. The project also includes JWT authentication, role-based authorization, Redis caching and rate limiting, database migrations, testing, Swagger/OpenAPI, and Docker support.

## Features

* Create short URLs
* Redirect short URLs to original URLs
* Optional URL expiration
* Create URLs as an anonymous or authenticated user
* Authenticated users can view their own short URLs
* JWT authentication
* Role-based authorization with USER and ADMIN roles
* Owner-only click statistics
* Admin-only detailed click statistics
* Track click time, IP address, and authenticated user
* Redis caching for frequently accessed URLs
* Redis-based rate limiting
* Atomic rate limiting using Redis Lua scripts
* Input validation and custom exception handling
* PostgreSQL database
* Flyway database migrations
* Swagger/OpenAPI documentation
* Unit, controller, and integration testing
* Dockerized application, PostgreSQL, and Redis

## API Endpoints

### Authentication

| Method | Endpoint         | Description             |
| ------ | ---------------- | ----------------------- |
| POST   | `/auth/register` | Register a new user     |
| POST   | `/auth/login`    | Login and receive a JWT |

### Short URLs

| Method | Endpoint                       | Access | Description                             |
| ------ | ------------------------------ | ------ | --------------------------------------- |
| POST   | `/api/urls`                    | Public | Create a short URL                      |
| GET    | `/api/urls/my`                 | USER   | Get the authenticated user's URLs       |
| GET    | `/api/urls/{shortCode}/clicks` | USER   | Get click statistics for the user's URL |
| GET    | `/api/urls/{shortCode}/stats`  | ADMIN  | Get detailed click statistics           |
| GET    | `/{shortCode}`                 | Public | Redirect to the original URL            |

Authenticated users can create URLs that are associated with their account. Anonymous URLs are created without an owner.

## How It Works

### Creating a Short URL

When a URL is submitted:

1. The URL is validated.
2. A unique short code is generated.
3. The current user is checked.
4. If authenticated, the URL is associated with that user.
5. The URL is stored in PostgreSQL.
6. The short code is returned.

### Redirecting

When a short URL is accessed:

1. Redis is checked for the URL.
2. If it is not cached, the URL is retrieved from PostgreSQL.
3. The expiration time is checked.
4. The click is recorded.
5. The client is redirected to the original URL.

Redis caching helps reduce repeated database queries for frequently accessed URLs.

### Click Tracking

Each click stores:

* Click timestamp
* IP address
* Authenticated user, if available
* Associated short URL

Users can see statistics for their own URLs without seeing IP addresses.

Admins can access detailed click information, including IP addresses.

### User URLs

Authenticated users can request:

```text
GET /api/urls/my
```

This returns all short URLs created by the currently authenticated user.

The ownership is determined from the JWT authentication context rather than accepting a user ID from the request.

## Authentication and Authorization

The application uses Spring Security with JWT authentication.

The authentication flow is:

```text
Register
   ↓
Login
   ↓
Receive JWT
   ↓
Send JWT with protected requests
   ↓
Spring Security authenticates the user
   ↓
Role-based access is applied
```

There are two roles:

* `USER`
* `ADMIN`

Protected endpoints require a valid JWT and the appropriate role.

## Redis

Redis is used for two main purposes.

### URL Caching

Frequently accessed short URLs are cached in Redis to reduce database queries during redirects.

### Rate Limiting

The application uses a Redis-based rolling-window rate limiter.

The rate limiter:

* Tracks requests by IP address
* Limits requests within a time window
* Uses a Redis Lua script
* Performs the rate-limit operation atomically

Using Lua prevents race conditions when multiple requests arrive at the same time.

## Database

The project uses PostgreSQL with Flyway for database migrations.

Main entities:

```text
User
 └── Role

User
 └── Url
      └── UrlClick
```

A user can own multiple URLs, while each URL can have multiple click records.

Flyway manages database schema changes through versioned migration files.

## Testing

The project includes different levels of testing:

* Unit tests with JUnit and Mockito
* Controller tests using `@WebMvcTest`
* HTTP testing with MockMvc
* Validation and authorization tests
* Integration tests using `@SpringBootTest`
* Redis rate-limiting integration tests using a real Redis instance

The tests cover both application logic and interactions between different components.

## Swagger

Swagger/OpenAPI is included to view and test the API.

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

The Swagger UI supports JWT authentication through the **Authorize** button, allowing protected USER and ADMIN endpoints to be tested with an access token.

## Docker

The project is fully Dockerized with three services:

```text
Spring Boot Application
        │
        ├── PostgreSQL
        │
        └── Redis
```

Docker Compose is used to run all services together.

### Build and Run

First build the application:

```bash
./mvnw clean package -DskipTests
```

Then start the containers:

```bash
docker compose up --build
```

The application will be available at:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

To stop the containers:

```bash
docker compose down
```

## Technologies

* Java 21
* Spring Boot
* Spring Security
* Spring Data JPA
* PostgreSQL
* Redis
* Flyway
* Docker
* Docker Compose
* JWT
* Swagger/OpenAPI
* JUnit
* Mockito
* MockMvc
* Maven

## What I Learned

* Built a complete backend application with Spring Boot
* Implemented JWT authentication and role-based authorization
* Handled both anonymous and authenticated users
* Implemented resource ownership using authenticated users
* Used Redis for caching and rate limiting
* Used Redis Lua scripts for atomic operations
* Implemented URL click tracking and analytics
* Managed database changes with Flyway
* Wrote unit, controller, and integration tests
* Worked with transactions, validation, and custom exceptions
* Designed REST API endpoints
* Used Docker Compose to run multiple services together
* Worked with container networking between Spring Boot, PostgreSQL, and Redis
* Integrated Swagger/OpenAPI with JWT authentication
