# ORBIT — Flight Management System (Spring Boot)

A full-stack flight management system: Spring Boot REST API + JPA/H2
persistence on the backend, and a departure-board-styled single-page
web UI on the front end (static HTML/CSS/JS, no build step needed).

## Stack

- Java 17, Spring Boot 3.2.5
- Spring Web (REST API)
- Spring Data JPA + H2 (in-memory database)
- Bean Validation (`spring-boot-starter-validation`)
- Plain HTML/CSS/JS frontend served from `src/main/resources/static`

## Project layout

```
src/main/java/com/orbit/flightsystem/
  FlightSystemApplication.java   entry point
  model/        Flight, Ticket entities + FlightStatus enum
  repository/   Spring Data JPA repositories
  service/      business logic (seat management, booking codes, etc.)
  controller/   REST controllers (/api/flights, /api/tickets)
  dto/          request bodies with validation (FlightRequest, BookingRequest)
  exception/    custom exceptions + @RestControllerAdvice error handler
  config/       DataSeeder (seeds 5 demo flights + bookings on startup)
src/main/resources/
  application.properties
  static/index.html, css/style.css, js/app.js   the web UI
```

## Prerequisites

- JDK 17 or newer (`java -version`)
- Maven 3.8+ (`mvn -version`) — or use the Maven wrapper if you generate
  one with `mvn -N wrapper:wrapper`

> I built this in a sandbox without internet access or a JDK/Maven
> installed, so I wasn't able to run `mvn compile` myself to
> compile-verify it. I reviewed every file carefully by eye, but please
> run a build on your end before relying on it — if `mvn spring-boot:run`
> throws an error, paste it back to me and I'll fix it immediately.

## How to run

From the project root (the folder with `pom.xml`):

```bash
mvn spring-boot:run
```

or build a jar and run it directly:

```bash
mvn clean package
java -jar target/flight-management-system-1.0.0.jar
```

Then open **http://localhost:8080** in a browser for the web UI.

The H2 console (to inspect the database directly) is available at
**http://localhost:8080/h2-console** — JDBC URL `jdbc:h2:mem:flightdb`,
user `sa`, empty password.

## REST API

| Method | Path                          | Description                          |
|--------|-------------------------------|---------------------------------------|
| GET    | `/api/flights`                | List all flights                     |
| GET    | `/api/flights/{id}`           | Get one flight                       |
| POST   | `/api/flights`                | Add a flight                         |
| DELETE | `/api/flights/{id}`           | Delete a flight (and its bookings)   |
| PATCH  | `/api/flights/{id}/status?status=DELAYED` | Set DELAYED/CANCELLED override |
| GET    | `/api/tickets`                | List all bookings                    |
| POST   | `/api/tickets`                | Book a ticket                        |
| DELETE | `/api/tickets/{bookingCode}`  | Cancel a booking, releases seats     |

Example: add a flight

```bash
curl -X POST http://localhost:8080/api/flights \
  -H "Content-Type: application/json" \
  -d '{
    "flightNumber": "OR 610",
    "origin": "Delhi", "originCode": "DEL",
    "destination": "Bangkok", "destinationCode": "BKK",
    "departureTime": "2026-08-01T09:30:00",
    "arrivalTime": "2026-08-01T14:45:00",
    "gate": "A9", "aircraft": "A321",
    "totalSeats": 186, "price": 210
  }'
```

Example: book a ticket

```bash
curl -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{"flightId": 1, "passengerName": "Sam Lee", "passportId": "P998877", "seats": 2}'
```

## What it does

- **Flight status** is derived live from the current time versus each
  flight's departure/arrival (`SCHEDULED` → `BOARDING` → `IN_AIR` →
  `LANDED`), unless an ops user manually sets `DELAYED` or `CANCELLED`
  via the status endpoint.
- **Booking** validates seat availability transactionally, generates a
  unique booking code (e.g. `OR-7F3K9`), and decrements available seats.
- **Cancelling** a booking releases its seats back to the flight.
- **Deleting** a flight cascades and removes any tickets booked on it.
- **Tracking** shows live route progress (%), simulated altitude/speed
  while in the air, and seat fill, refreshed every few seconds in the UI.

## Notes on persistence

The H2 database is in-memory (`jdbc:h2:mem:flightdb`), so all data
resets when the app restarts — it reseeds the same 5 demo flights each
time. To persist across restarts, swap the datasource URL in
`application.properties` for a file-based H2 URL
(`jdbc:h2:file:./data/flightdb`) or point it at Postgres/MySQL instead;
happy to wire that up if you want it.
