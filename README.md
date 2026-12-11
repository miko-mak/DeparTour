# DeparTour
A Spring Boot REST API with CRUD for managing flights, passengers and reservations.
It is meant to be used by another system, so it has no frontend or login of its own.

## Tech stack and infrastructure
- Java 25
- Gradle 9.9.3
- Spring Boot 4.2.0
- Spring Data JPA
- Hibernate
- Docker
- Docker Compose
- PostgreSQL (Docker image)
- Flyway (migrations)
- Mailpit (Docker image)
- Swagger
- JUnit (unit tests)
- Mockito (unit tests)

## How to run
1. Create a `.env` file in the project root. Example:
```
POSTGRES_HOST=localhost
POSTGRES_PORT=5332
POSTGRES_USER=user
POSTGRES_PASSWORD=yourpassword
POSTGRES_DB=departour
MAIL_HOST=localhost
MAIL_PORT=1025
```
2. Run your docker engine
3. Use `docker compose up --build` in the terminal
4. Visit `localhost:8080/swagger-ui.html` for the Swagger UI
5. Visit `localhost:8025` for Mailpit

## Features
- Create, edit, view and delete flights
- Create, edit view and delete passengers
- Create reservations
- Look up, cancel or change the seat of a reservation using the reservation code and passenger surname
- Asynchronous email notifications when a reservation is created, cancelled or its seat is changed

## Business Logic
- A reservation cannot be created, cancelled or changed after the flight has departed
- A passenger can book a given flight only once
- A passenger cannot book flights that overlap in time
- Seats use the format of row number + letter A-F (e.g. 10A), with 6 seats per row
- A seat must exist on the plane and must not be already reserved
- A passenger can change their seat only to a free one
- The total number of seats cannot be reduced below an already reserved seat
- A flight cannot have the same departure and arrival location
- The departure time must be in the future
- Passenger email must be unique

## Security
- Looking up, cancelling or changing the seat of a reservation requires the reservation code and passenger surname (the code can still be seen through other endpoints, as mentioned at the beginning)
- Reservation codes are random and 10 characters long
- Logs contain only IDs, with no personal data
- The backend container runs as a non-root user
- Other endpoints are not secured, as authentication is expected to be handled by the integrating system

## Data Integrity
- Seats are unique per flight at the database level, so two parallel bookings of the same seat end with an error instead of a duplicate
- A flight or passenger with existing reservations cannot be deleted
- Editing passenger data does not affect their reservations, because reservations reference the passenger by ID

## Error Handling
- One common error format (ProblemDetail)
- Validation errors are shown for each field
- Unexpected error details are logged only on the server

## Sample Data
The database is filled with sample flights, passengers and reservations on startup (Flyway migration), so the API can be tested right away.
Remember that passengers and flights with reservations cannot be deleted.

## Screenshots
<img width="1097" height="862" alt="image" src="https://github.com/user-attachments/assets/3a1053ce-57d1-41f5-9baa-52d5ff72fcab" />
<img width="945" height="390" alt="image" src="https://github.com/user-attachments/assets/466f21a4-fe5a-4fff-89ca-b6c892125218" />
