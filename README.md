# twins-tech-BE

The Twins Tech e-commerce backend is a Java 21 application built with Spring Boot and Maven. The repository currently contains the application bootstrap, database configuration, and a Spring Boot startup test.

## Technology stack

- Spring MVC and Bean Validation for HTTP endpoints and request validation
- Spring Data JPA and PostgreSQL for persistence, with Flyway for schema migrations
- Spring Security OAuth 2.0 resource server starter for token-based authentication
- springdoc-openapi for API documentation and Swagger UI

## Local setup

Install JDK 21 and start a PostgreSQL instance. The default configuration expects a database named `twins_tech` on `localhost:5433`. Create the database and set `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` for your PostgreSQL account. Set `SPRING_DATASOURCE_URL` if you use a different host, port, or database. The defaults are in [application.yaml](src/main/resources/application.yaml).

Run the application with the included Maven Wrapper.

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, run `./mvnw spring-boot:run`.

## Build and test

From the repository root, run `.\mvnw.cmd test` to run the tests or `.\mvnw.cmd package` to build the JAR. On macOS or Linux, use `./mvnw` in place of `.\mvnw.cmd`.

The startup test loads the Spring application context using the configured datasource, so PostgreSQL must be reachable when running the test or packaging the application.
