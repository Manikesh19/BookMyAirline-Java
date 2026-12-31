# BookMyAirline (Java)

Work-in-progress Java 17 and Spring Boot rebuild of the [original Node.js version](https://github.com/Manikesh19/FlightsAndSearch).

## Scope so far

- Sign-up and login with Spring Security, BCrypt and JWT. Only admins can create flights.
- Flight search by route and maximum price.
- Bookings in one transaction with a row lock on the flight, to prevent overselling.
- A Kafka event after each committed booking, read by three consumer threads.
- JUnit 5 and Mockito unit tests, plus a 20-request concurrency test.
- GitHub Actions build and Docker Compose setup.

## Still to do

- Send the booking email (the listener only logs today).
- Flyway migrations instead of `ddl-auto: update`.
- Split auth, flights, bookings and notifications into services behind Spring Cloud Gateway.
- Outbox table, so an event is not lost if Kafka is down when a booking commits.

## Run

Tests need only Java 17+ and Maven: `mvn verify`

Full app: copy `.env.example` to `.env`, fill it in (`JWT_SECRET` needs 32+ characters), then run `docker compose up --build`.

| Method | Path | Access |
|---|---|---|
| POST | `/api/v1/auth/signup`, `/api/v1/auth/login` | Public |
| GET | `/api/v1/flights?origin=DEL&destination=BLR&maxPrice=5000` | Public |
| POST | `/api/v1/flights` | Admin |
| POST, GET | `/api/v1/bookings` | Signed in |
