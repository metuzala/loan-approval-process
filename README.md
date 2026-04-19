# Loan Approval Process

Spring Boot backend for managing loan applications at Coop Bank.

## Requirements

- Docker and Docker Compose

## Running

Create a `.env` file in the project root:

```env
POSTGRES_DB=loandb
POSTGRES_USER=loanuser
POSTGRES_PASSWORD=loanpass
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/loandb
SPRING_DATASOURCE_USERNAME=loanuser
SPRING_DATASOURCE_PASSWORD=loanpass
```

Then start the full stack:

```bash
docker compose up --build
```

The application will be available at:

| URL                                   | Description              |
|---------------------------------------|--------------------------|
| http://localhost:8080                 | Customer view            |
| http://localhost:8080/admin           | Admin / loan review view |
| http://localhost:8080/swagger-ui.html | API documentation        |
