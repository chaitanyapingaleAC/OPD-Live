# OPD Live – Smart Clinic Queue & Token Management System

Shared starter project for our CDAC mini project. It contains everything **both members need in common**: database entities, repositories, registration, login (browser + JWT API), security rules and a default admin.

**Problem:** Patients face long queues and do not know their token number or waiting status. OPD Live lets patients register, view clinic services, book OPD tokens and track status, while admins manage services and the queue.

**Stack:** Java 17, Spring Boot 3.5.16, Maven, Spring MVC, Thymeleaf, MySQL 8, Spring Data JPA, Spring Security 6, JWT (JJWT 0.12.6), BCrypt, Jakarta Validation, Bootstrap 5.

---

## 1. Import the ZIP into STS

1. Extract `OPD-Live-Shared-Starter.zip`. You get a folder named `opd-live`.
2. In STS: **File → Import → Maven → Existing Maven Projects**.
3. Select the `opd-live` folder → **Finish**. Wait for Maven to download dependencies.
4. If you see errors: right-click the project → **Maven → Update Project** (tick *Force Update*).
5. Make sure the project uses **JDK 17** (Project → Properties → Java Build Path → Libraries).

## 2. Configure MySQL

1. Install MySQL 8 and make sure it is running on `localhost:3306`.
2. Database name is **`opd_management_db`** (not `opd_live`). It is created automatically (`createDatabaseIfNotExist=true`), you do not have to create it.
3. Set these **environment variables** (never write real passwords in the code or push them to GitHub):

| Variable | Meaning | Example |
|---|---|---|
| `DB_USERNAME` | MySQL user (default `root`) | `root` |
| `DB_PASSWORD` | MySQL password | *your password* |
| `JWT_SECRET` | Secret used to sign JWT, **at least 32 characters** | *any long random text* |
| `APP_ADMIN_PASSWORD` | Password of the default admin | *choose one* |

**In STS:** Run → Run Configurations → Spring Boot App (OpdLiveApplication) → **Environment** tab → Add the four variables.

(Alternative on Windows, then restart STS: `setx DB_PASSWORD "yourpassword"`.)

The application will not start if `JWT_SECRET` or `APP_ADMIN_PASSWORD` is missing. This is intentional.

## 3. Admin credentials

- Email: `admin@opdlive.com`
- Password: the value of `APP_ADMIN_PASSWORD`

The admin is created by `DataSeeder` on the first startup only (stored as a BCrypt hash). If the admin already exists, changing the environment variable later will **not** change the password.

`DataSeeder` also inserts 5 sample services if the `clinic_service` table is empty: General Medicine, Pediatrics, Orthopedics, Dermatology, Dental Care. No duplicates are created on later startups.

## 4. Run the application

Right-click `OpdLiveApplication.java` → **Run As → Spring Boot App** (or `mvn spring-boot:run`), then open <http://localhost:8080>.

To run the unit test: `mvn clean test` (the JWT test needs no database).

> After login, you will see a 404 page for `/admin/dashboard` or `/patient/dashboard` until the members add those pages. This is expected.

---

## 5. Package structure

```
com.opdlive
├── OpdLiveApplication.java
├── config
│   ├── SecurityConfig.java        # security rules (browser + API)
│   └── DataSeeder.java            # default admin + sample services
├── controller
│   ├── AuthController.java        # home, login, register pages
│   └── ApiAuthController.java     # POST /api/auth/login
├── dto
│   ├── RegisterRequest.java
│   ├── ApiLoginRequest.java
│   └── ApiLoginResponse.java
├── entity
│   ├── AppUser.java
│   ├── ClinicService.java
│   └── Token.java
├── enums
│   ├── Role.java                  # ADMIN, USER
│   └── TokenStatus.java           # WAITING, CALLED, COMPLETED, CANCELLED
├── repository
│   ├── AppUserRepository.java
│   ├── ClinicServiceRepository.java
│   └── TokenRepository.java
├── security
│   ├── JwtService.java
│   └── JwtAuthenticationFilter.java
└── service
    ├── CustomUserDetailsService.java
    └── RegistrationService.java

src/main/resources
├── application.properties
└── templates
    ├── home.html
    ├── login.html
    ├── register.html
    └── error/access-denied.html
```

## 6. Database schema

Tables are created by Hibernate (`ddl-auto=update`, which never drops existing data).

**app_user**: `id` (PK), `name`, `email` (unique), `password` (BCrypt), `mobile`, `role` (ADMIN / USER)

**clinic_service**: `id` (PK), `service_name` (unique), `description`, `active`

**opd_token**: `id` (PK), `token_number`, `visit_date`, `status` (WAITING / CALLED / COMPLETED / CANCELLED), `created_at`, `patient_id` (FK → app_user), `clinic_service_id` (FK → clinic_service)

```
app_user 1 ────< opd_token >──── 1 clinic_service
 (patient)        (Token)
```

- One `AppUser` has many `Token`s. One `ClinicService` has many `Token`s.
- Each `Token` belongs to exactly one patient and one clinic service.

## 7. Shared authentication flow

**Registration (browser):** `/register` form → `AuthController` → `RegistrationService` checks duplicate email → password encrypted with BCrypt → role `USER` → saved in MySQL → redirect to `/login`.

**Browser login (form login + session):** `/login` form (email + password) → Spring Security uses `CustomUserDetailsService` to load the user from MySQL and compares the BCrypt password → ADMIN goes to `/admin/dashboard`, USER goes to `/patient/dashboard`. Logout is a **POST** to `/logout` (use a form with `th:action`, which adds the CSRF token automatically).

**REST API (JWT):**
1. `POST /api/auth/login` with email + password → returns a JWT.
2. Client sends `Authorization: Bearer <token>` on later requests.
3. `JwtAuthenticationFilter` reads the token, `JwtService` validates it and gets the email, the user is loaded and authenticated.
4. No token or a bad token → HTTP 401.

`SecurityConfig` has two chains: one for `/api/**` (JWT, no session) and one for browser pages (form login, session). JWT is not mixed into the browser login.

**Access rules**

| URL | Who |
|---|---|
| `/`, `/login`, `/register`, `/css/**`, `/js/**`, `/images/**` | Public |
| `/admin/**` | ADMIN |
| `/patient/**` | USER |
| `POST /api/auth/login` | Public |
| `GET /api/tokens/my` | USER |
| other `/api/tokens/**` | ADMIN (patient booking endpoints, if both members agree, are added above this rule in `SecurityConfig`) |

**Postman test:** `POST http://localhost:8080/api/auth/login`, body (raw JSON):
```json
{ "email": "admin@opdlive.com", "password": "<APP_ADMIN_PASSWORD>" }
```
Response: `{ "token": "...", "email": "admin@opdlive.com", "role": "ADMIN" }`. Wrong password gives HTTP 401.

---

## 8. Member 1 – Patient Module

Add these files (they do not exist yet):

```
controller/PatientController.java
service/PatientService.java
resources/templates/patient/dashboard.html
resources/templates/patient/services.html
resources/templates/patient/book-token.html
resources/templates/patient/my-tokens.html
```

All patient URLs must start with `/patient/` (they are already restricted to USER).

Responsibilities:
1. Patient dashboard (`/patient/dashboard`)
2. Display active clinic services (`findByActiveTrue()`)
3. Search clinic services
4. Book an OPD token
5. Generate the token number (`findMaximumTokenNumber()` + 1, start from 1 if it returns `null`)
6. Prevent duplicate active tokens for the same patient on the same date (`existsByPatientIdAndVisitDateAndStatusIn()` with WAITING and CALLED)
7. View personal token history (`findByPatientIdOrderByVisitDateDescCreatedAtDesc()`)
8. View token status

## 9. Member 2 – Admin Module

Add these files (they do not exist yet):

```
controller/AdminController.java
controller/ClinicServiceController.java
service/AdminService.java            (if needed)
resources/templates/admin/dashboard.html
resources/templates/admin/services.html
resources/templates/admin/add-service.html
resources/templates/admin/edit-service.html
resources/templates/admin/queue.html
```

All admin URLs must start with `/admin/` (already restricted to ADMIN).

Responsibilities:
1. Admin dashboard (`/admin/dashboard`)
2. Add clinic service (`existsByServiceNameIgnoreCase()` to avoid duplicates)
3. Edit clinic service
4. Delete / deactivate clinic service (prefer deactivate: set `active=false`)
5. View all tokens
6. Filter tokens by date and service
7. Call the next waiting token
8. Update token status

## 10. GitHub workflow

1. One member creates the GitHub repository, extracts the ZIP, and pushes it to `main`. The other member clones it.
2. Each member works on their own branch:
   - `feature/patient-module` (Member 1)
   - `feature/admin-module` (Member 2)
3. Commit small and often: `git add .` → `git commit -m "Add patient service search"` → `git push origin feature/patient-module`
4. Open a **Pull Request** into `main` on GitHub. The other member reviews it, then merges.
5. Before starting new work: `git checkout main` → `git pull`, then `git merge main` into your branch.
6. Never commit passwords or secrets. Use environment variables only.

## 11. Shared files – do NOT modify independently

Both members must **agree first** (talk, then one small PR reviewed by the other) before changing:

- `pom.xml`
- `application.properties`
- `AppUser.java`, `ClinicService.java`, `Token.java`
- `Role.java`, `TokenStatus.java`
- `AppUserRepository.java`, `ClinicServiceRepository.java`, `TokenRepository.java`
- `SecurityConfig.java`
- JWT classes: `JwtService.java`, `JwtAuthenticationFilter.java`
- Authentication classes: `AuthController.java`, `ApiAuthController.java`, `CustomUserDetailsService.java`, `RegistrationService.java`, `DataSeeder.java`, and the DTOs

If you need a new repository method, a new entity field or a new API rule, tell your partner first. Do not rename entity fields or tables.

## 12. Features intentionally left for the members

- All patient pages and logic (Member 1, section 8)
- All admin pages and logic (Member 2, section 9)
- Patient REST endpoints such as `GET /api/tokens/my` and any booking API (decide together; the security rules already exist)
- Custom CSS/JS (put files in `static/css`, `static/js`; the URLs are already public)
