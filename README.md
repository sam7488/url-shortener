# URL Shortener

A backend URL shortening service built with Spring Boot. It allows users to create short URLs, redirect to the original URLs, track clicks, and view URL statistics.

## Features

* Create short URLs
* Redirect short URLs to original URLs
* URL expiration
* User registration and login with JWT authentication
* Role-based authorization
* Anonymous and authenticated URL creation
* Track URL clicks
* Track anonymous and authenticated users who click URLs
* Admin URL click history with IP addresses
* URL owner statistics without exposing IP addresses
* Redis caching
* Redis-based rate limiting
* PostgreSQL database
* Flyway database migrations
* Input validation and custom exception handling
* Swagger/OpenAPI documentation
* Docker support

## Technologies

* Java
* Spring Boot
* Spring Security
* Spring Data JPA
* PostgreSQL
* Redis
* Flyway
* Docker
* JWT
* Swagger/OpenAPI

## What I Learned

* Building REST APIs with Spring Boot
* Implementing authentication and authorization with Spring Security and JWT
* Handling relationships between users, URLs, and click records using JPA
* Using Flyway to manage database schema changes
* Using Redis for caching and rate limiting
* Implementing rate limiting with Redis and Lua scripts
* Tracking both authenticated and anonymous users
* Designing DTOs to avoid exposing JPA entities directly
* Handling transactions for operations involving multiple database actions
* Using Docker to run application dependencies
* Writing API documentation with Swagger/OpenAPI

## API Documentation

Swagger UI is available at:

`/swagger-ui/index.html`

## Database Structure

The main entities are:

* **User** — application users and their roles
* **Role** — USER and ADMIN roles
* **Url** — original URL, short code, owner, creation and expiration information
* **UrlClick** — records each click, including the URL, user, timestamp and IP address
