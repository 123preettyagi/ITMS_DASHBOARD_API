# Auth API (Spring Boot 4, Java 17, JWT, BCrypt)

## Structure
    src/main/java/com/example/auth/
      config/       security rules, first-admin seeder
      controller/   REST endpoints
      dto/          request and response bodies
      entity/       User table
      exception/    JSON error responses
      repository/   database access
      security/     JWT creation and filter
      service/      login and register logic
    src/main/resources/application.properties
    postman/        Postman collection

## Run (needs JDK 17+ and Maven)
Linux/macOS:

    export ADMIN_EMAIL=admin@example.com ADMIN_PASSWORD='ChangeMe@123'
    mvn spring-boot:run

Windows PowerShell:

    $env:ADMIN_EMAIL="admin@example.com"; $env:ADMIN_PASSWORD="ChangeMe@123"
    mvn spring-boot:run

These credentials are for local testing only.

## Endpoints
| Method | URL | Access |
|---|---|---|
| POST | /api/auth/login | public |
| POST | /api/auth/register | admin token |
| GET | /api/users/me | any valid token |

## Postman
Import postman/auth-api.postman_collection.json and run the requests in order (1 to 7).
Tokens are saved automatically.

## Real database
Set DB_URL, DB_USER, DB_PASSWORD (MySQL or PostgreSQL) and JWT_SECRET.
The entity uses a new table, app_users. To reuse an existing table, change the
@Table and column names to match, and test on a copy first.
