# Library Management System

Server-rendered Library Management System built with Spring Boot, Thymeleaf, Spring Security, JPA, H2, and Lombok.

## Features

- Role-based login for `ADMIN`, `LIBRARIAN`, and `MEMBER`
- Author management
- Book catalog management
- Issue and return tracking
- Member dashboard with issued-book history
- Embedded H2 database and console

## Default Login Credentials

- `admin / admin123`
- `librarian / lib123`
- `member / member123`
- `student / student123`

## Run

```bash
mvn spring-boot:run
```

Application URL: `http://localhost:8080`

H2 console: `http://localhost:8080/h2-console`
