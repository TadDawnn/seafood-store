# Seafood Store

A Vietnamese seafood shop demo built with Spring Boot, Spring MVC, Thymeleaf, and SQL Server. The app includes product browsing, a shopping cart, checkout, account registration and login, order history, and an admin area for products, categories, and orders.

## Tech stack

- Java 17 and Spring Boot
- Spring MVC and Thymeleaf
- Spring Data JPA and Hibernate
- Microsoft SQL Server
- Maven

## Run locally

1. Install Java 17 and SQL Server, then create an empty database named `SeafoodDB`.
2. Set the database environment variables for your local SQL Server account:

   ```powershell
   $env:DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=SeafoodDB;encrypt=true;trustServerCertificate=true;"
   $env:DB_USERNAME = "your-local-sql-username"
   $env:DB_PASSWORD = "your-local-sql-password"
   ```

3. From this directory, start the app:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

The application creates or updates its tables through Hibernate. Add products from the admin area after the first run.

## Project layout

- `src/main/java` — controllers, services, entities, and repositories
- `src/main/resources/templates` — Thymeleaf pages
- `src/main/resources/static` — styles, scripts, and product images
- `src/main/resources/application.properties` — local defaults and environment-based database configuration

This is a learning and portfolio project. Use a dedicated local database account and keep credentials in environment variables.
