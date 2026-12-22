# Equipment Rental System: API

A REST API for renting out equipment. Users log in, see what is available, rent items for up to 30 days and return them. Admins manage the equipment catalogue and user accounts.

This is the back end. The Angular front end is in [EquipmentManagementFrontend](https://github.com/madatalatejareddy/EquipmentManagementFrontend).

![Java](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white)

## Features

- **Login with roles.** Users sign in as a `user` or an `admin` and get a JSON Web Token (JWT) that expires after 2 hours. Passwords are stored as BCrypt hashes.
- **Renting and returning.** Users can rent any item that is in stock for 1 to 30 days. Stock goes down by one on each rental and back up on return.
- **Overdue rule.** A user with an overdue rental cannot rent anything else until it is returned. Each rental shows whether it is overdue.
- **Admin management.** Admins can add, edit and remove equipment and user accounts. Records are deactivated rather than deleted, so rental history is kept.
- **Safety checks.** An admin cannot delete their own account or remove their own admin role.
- **Clear errors.** Input is validated and a global exception handler returns consistent error messages.

## API endpoints

| Method | Endpoint | Who | What it does |
|---|---|---|---|
| POST | `/api/auth/login` | Anyone | Log in with username, password and role; returns a token |
| GET | `/api/auth/me` | Logged in | The current user |
| GET | `/api/user/equipment` | User | Equipment that is in stock |
| GET | `/api/user/rentals` | User | The user's rentals, with due dates and overdue status |
| POST | `/api/user/rentals` | User | Rent an item (`equipmentId`, `rentalDays`) |
| POST | `/api/user/rentals/{rentalId}/return` | User | Return a rented item |
| GET, POST | `/api/admin/equipment` | Admin | List or add equipment |
| PUT, DELETE | `/api/admin/equipment/{id}` | Admin | Edit or remove equipment |
| GET, POST | `/api/admin/users` | Admin | List or add users |
| PUT, DELETE | `/api/admin/users/{id}` | Admin | Edit or remove a user |
| GET | `/api/health` | Anyone | Health check |

Send the token in the `Authorization: Bearer <token>` header for every endpoint except login and health.

## How the code is organised

```
src/main/java/com/teja/backend/
  controller/   REST endpoints (auth, user rentals, admin management)
  service/      business rules: login and JWT, renting and returning, admin actions
  repository/   Spring Data JPA repositories
  model/        JPA entities: User, Equipment, Rental
  dto/          request and response records with validation
  config/       CORS, password hashing, demo data
  exception/    API errors and the global exception handler
```

## Run it locally

**You need:** Java 21 and MySQL 8 running locally.

1. Copy `.env.example` to `.env` and set your MySQL user and password. The database `equipment_rental_db` is created automatically if it does not exist.
2. Set `SECRET_KEY` in `.env` to your own random key. It signs the login tokens, so keep it private and never commit it. To generate one:
   ```bash
   python -c "import secrets; print(secrets.token_hex(32))"
   ```
   The API will not start if the key is missing or shorter than 32 characters.
3. Start the API:
   ```bash
   ./gradlew bootRun        # Windows: gradlew.bat bootRun
   ```
4. Check it is running: open `http://localhost:3000/api/health`.

On first start the app adds two demo accounts **for local testing only**:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |

Then start the [front end](https://github.com/madatalatejareddy/EquipmentManagementFrontend), which expects the API on port 3000.

## What I would improve next

- Move access control into a Spring Security filter chain instead of checking the token in each service
- Add unit and integration tests for the rental rules
- Add OpenAPI (Swagger) documentation
- Add a Docker Compose file so the API, database and front end start with one command
