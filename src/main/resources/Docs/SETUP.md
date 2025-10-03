# Setup Guide

## Prerequisites
- Java 17+
- Maven
- PostgreSQL

## Steps
1. Clone the repository
2. Configure `src/main/resources/application.properties` with your DB credentials
3. Run `mvnw.cmd spring-boot:run` to start the backend
4. Access API at `http://localhost:8080`

## Database Setup
- Create a PostgreSQL database (e.g., `aegisq`)
- Update `application.properties`:
  ```properties
  spring.datasource.url=jdbc:postgresql://localhost:5432/aegisq
  spring.datasource.username=youruser
  spring.datasource.password=yourpassword
  ```

## Running Tests
- Run `mvnw.cmd test`

## Frontend
- (Planned) See roadmap for details

