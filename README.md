# TemplateAPI — Spring Boot RESTful API Starter

A Spring Boot 3.4.0 RESTful API template using JWT authentication, Spring Security, PostgreSQL, and Flyway database migration.

---

## Tech Stack

| Technology | Version |
|---|---|
| Java | 17 |
| Spring Boot | 3.4.0 |
| Spring Security | (included with Boot) |
| JWT (jjwt) | 0.11.5 |
| PostgreSQL | latest |
| Flyway | latest |
| Lombok | latest |

---

## 1. Commands

### Run the Application

```bash
# Run in development mode (default profile)
./mvnw spring-boot:run

# Run with explicit dev profile
./mvnw spring-boot:run -Pdev

# Run with production profile
./mvnw spring-boot:run -Pprod
```

### Build the Application into `.jar`

```bash
# Build and package into a JAR file (skipping tests)
./mvnw clean package -DskipTests

# Build with tests
./mvnw clean package

# The output JAR will be located at:
# target/starter-0.0.1.jar
```

### Build the Docker Image

> Make sure to build the JAR first before building the Docker image.

```bash
# Step 1: Build the JAR
./mvnw clean package -DskipTests

# Step 2: Build the Docker image
docker build -t template-api:latest .

# Step 3: Run the Docker container
docker run -p 8088:8088 \
  -e DATASOURE_URL=jdbc:postgresql://host.docker.internal:5432/sample_db \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=admin@123 \
  -e JWT_SECRET=fnRWO294ksLLDF21933ozme103ERB3ed \
  -e SERVER_PORT=8088 \
  template-api:latest
```

### Environment Variables

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8088` | Application server port |
| `SERVER_PATH` | `/` | Servlet context path |
| `APP_TIMEZONE` | `GMT+8` | Application timezone |
| `JWT_SECRET` | `fnRWO294ksLLDF21933ozme103ERB3ed` | JWT signing secret |
| `DATASOURE_URL` | `jdbc:postgresql://localhost:5432/sample_db` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `admin@123` | Database password |
| `DATABASE_SCHEMA` | `public` | PostgreSQL schema |
| `FLYWAY_ENABLED` | `false` | Enable Flyway migration |

---

## 2. Default Users

| Username | Password | Role |
|---|---|---|
| `superadmin` | `password` | SUPERADMIN |
| `admin` | `password` | ADMIN |
| `user` | `password` | USER |

> **Note:** Passwords are stored as BCrypt hashes in the database.

---

## 3. API Endpoints

### Base URL

```
http://localhost:8088
```

---

### `GET /`

**Description:** Health-check / welcome endpoint. Publicly accessible.

**Request:**
```http
GET / HTTP/1.1
Host: localhost:8088
```

**Response:** `200 OK`
```json
{"message": "Welcome to the main page!"}
```

---

### `GET /api`

**Description:** API root welcome endpoint. Publicly accessible.

**Request:**
```http
GET /api HTTP/1.1
Host: localhost:8088
```

**Response:** `200 OK`
```json
{"message": "Welcome to the main page!"}
```

---

### `POST /api/auth/signin`

**Description:** Authenticates a user and returns a JWT Bearer token. Publicly accessible.

**Request:**
```http
POST /api/auth/signin HTTP/1.1
Host: localhost:8088
Content-Type: application/json
User-Agent: MyApp/1.0
```
```json
{
  "username": "superadmin",
  "password": "password"
}
```

**Response — Success:** `200 OK`
```json
{
  "success": true,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "USER_LOGGED_IN",
  "data": {
    "type": "Bearer",
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJzdXBlcmFkbWluIiwiaWF0IjoxNzUyNDEwMDAwLCJleHAiOjE3NTI0OTY0MDB9.xxxxxxxxxxxxxxxxxxxx"
  }
}
```

**Response — User Not Found:** `401 Unauthorized`
```json
{
  "success": false,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "USER_NOT_FOUND"
}
```

**Response — Wrong Password:** `401 Unauthorized`
```json
{
  "success": false,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "WRONG_CREDENTIALS"
}
```

> Use the returned `token` as the `Authorization: Bearer <token>` header for all protected endpoints.

---

### `GET /api/user`

**Description:** Retrieves all users or searches for a specific user by username. Requires authentication.

#### Get All Users

**Request:**
```http
GET /api/user HTTP/1.1
Host: localhost:8088
Authorization: Bearer <token>
```

**Response — Success:** `200 OK`
```json
{
  "success": true,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "Users retrieved successfully",
  "data": [
    {
      "id": 1,
      "username": "superadmin",
      "name": "Super Admin",
      "status": true,
      "createdAt": "2026-07-01T00:00:00.000+0000",
      "createdBy": null,
      "updatedAt": "2026-07-01T00:00:00.000+0000",
      "updatedBy": null,
      "roles": [
        {
          "id": 1,
          "code": "SUPERADMIN",
          "name": "Super Administrator",
          "createdAt": "2026-07-01T00:00:00.000+0000",
          "createdBy": null,
          "updatedAt": "2026-07-01T00:00:00.000+0000",
          "updatedBy": null
        }
      ]
    },
    {
      "id": 2,
      "username": "admin",
      "name": "Admin",
      "status": true,
      "createdAt": "2026-07-01T00:00:00.000+0000",
      "createdBy": null,
      "updatedAt": "2026-07-01T00:00:00.000+0000",
      "updatedBy": null,
      "roles": [
        {
          "id": 2,
          "code": "ADMIN",
          "name": "Administrator",
          "createdAt": "2026-07-01T00:00:00.000+0000",
          "createdBy": null,
          "updatedAt": "2026-07-01T00:00:00.000+0000",
          "updatedBy": null
        }
      ]
    },
    {
      "id": 3,
      "username": "user",
      "name": "User",
      "status": true,
      "createdAt": "2026-07-01T00:00:00.000+0000",
      "createdBy": null,
      "updatedAt": "2026-07-01T00:00:00.000+0000",
      "updatedBy": null,
      "roles": [
        {
          "id": 3,
          "code": "USER",
          "name": "Regular User",
          "createdAt": "2026-07-01T00:00:00.000+0000",
          "createdBy": null,
          "updatedAt": "2026-07-01T00:00:00.000+0000",
          "updatedBy": null
        }
      ]
    }
  ]
}
```

**Response — No Users:** `204 No Content`
```json
{
  "success": true,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "No users found"
}
```

#### Search User by Username

**Request:**
```http
GET /api/user?find=admin HTTP/1.1
Host: localhost:8088
Authorization: Bearer <token>
```

**Response — Found:** `200 OK`
```json
{
  "success": true,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "User retrieved successfully",
  "data": {
    "id": 2,
    "username": "admin",
    "name": "Admin",
    "status": true,
    "createdAt": "2026-07-01T00:00:00.000+0000",
    "createdBy": null,
    "updatedAt": "2026-07-01T00:00:00.000+0000",
    "updatedBy": null,
    "roles": [
      {
        "id": 2,
        "code": "ADMIN",
        "name": "Administrator",
        "createdAt": "2026-07-01T00:00:00.000+0000",
        "createdBy": null,
        "updatedAt": "2026-07-01T00:00:00.000+0000",
        "updatedBy": null
      }
    ]
  }
}
```

**Response — Not Found:** `404 Not Found`
```json
{
  "success": false,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "User not found with username: admin"
}
```

**Response — Unauthenticated:** `401 Unauthorized`
```json
{
  "path": "/api/user",
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource",
  "status": 401
}
```

---

### `POST /api/user`

**Description:** Creates a new user. Requires authentication.

**Request:**
```http
POST /api/user HTTP/1.1
Host: localhost:8088
Content-Type: application/json
Authorization: Bearer <token>
```
```json
{
  "username": "newuser",
  "password": "password123",
  "name": "New User",
  "status": true
}
```

**Request Body Fields:**

| Field | Type | Required | Constraints | Description |
|---|---|---|---|---|
| `username` | String | Yes | 3–20 characters | Unique login username |
| `password` | String | Yes | 6–40 characters | User password (BCrypt encoded on save) |
| `name` | String | Yes | Not blank | Display name |
| `status` | Boolean | No | — | Active status (default: `false`) |

**Response — Created:** `201 Created`
```json
{
  "success": true,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "User created successfully",
  "data": {
    "id": 4,
    "username": "newuser",
    "name": "New User",
    "status": true,
    "createdAt": "2026-07-13T14:00:00.000+0000",
    "createdBy": null,
    "updatedAt": null,
    "updatedBy": null,
    "roles": []
  }
}
```

**Response — Username Already Taken:** `409 Conflict`
```json
{
  "success": false,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "Username 'newuser' is already taken"
}
```

---

### `POST /api/user/{id}`

**Description:** Updates an existing user by their ID. Requires authentication.

**Path Variable:**

| Parameter | Type | Description |
|---|---|---|
| `id` | Integer | The ID of the user to update |

**Request:**
```http
POST /api/user/4 HTTP/1.1
Host: localhost:8088
Content-Type: application/json
Authorization: Bearer <token>
```
```json
{
  "name": "Updated Name",
  "password": "newpassword456",
  "status": false
}
```

**Request Body Fields:**

| Field | Type | Required | Constraints | Description |
|---|---|---|---|---|
| `name` | String | Yes | Not blank | Updated display name |
| `password` | String | No | 6–40 characters | New password (omit to keep existing) |
| `status` | Boolean | No | — | Updated active status |

**Response — Updated:** `200 OK`
```json
{
  "success": true,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "User updated successfully",
  "data": {
    "id": 4,
    "username": "newuser",
    "name": "Updated Name",
    "status": false,
    "createdAt": "2026-07-13T14:00:00.000+0000",
    "createdBy": null,
    "updatedAt": "2026-07-13T15:00:00.000+0000",
    "updatedBy": null,
    "roles": []
  }
}
```

**Response — Not Found:** `404 Not Found`
```json
{
  "success": false,
  "timestamp": "2026-07-13T14:00:00.000+0000",
  "message": "User not found with id: 4"
}
```

---

## 4. Authentication Flow

```
Client                              Server
  |                                    |
  |  POST /api/auth/signin             |
  |  { username, password }  --------> |
  |                                    | Validates credentials
  |                                    | Generates JWT (24h expiry)
  | <---- { token: "Bearer ..." }      |
  |                                    |
  |  GET /api/user                     |
  |  Authorization: Bearer <token>     |
  | ---------------------------------> |
  |                                    | Validates JWT
  |                                    | Returns data
  | <---- { success: true, data: [...] }|
```

---

## 5. Database Schema

```sql
-- Users table
CREATE TABLE USERS (
    ID         serial PRIMARY KEY,
    USERNAME   VARCHAR NOT NULL UNIQUE,
    PASSWORD   VARCHAR,
    NAME       VARCHAR NOT NULL,
    STATUS     BOOLEAN DEFAULT FALSE,
    CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY int,
    UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATED_BY int
);

-- Roles table
CREATE TABLE ROLE (
    ID         serial PRIMARY KEY,
    CODE       VARCHAR NOT NULL,
    NAME       VARCHAR NOT NULL,
    CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY int,
    UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATED_BY int
);

-- User-Role join table
CREATE TABLE USER_ROLES (
    ID         serial PRIMARY KEY,
    USER_ID    int NOT NULL REFERENCES USERS(ID) ON DELETE CASCADE,
    ROLE_ID    int NOT NULL REFERENCES ROLE(ID)  ON DELETE CASCADE,
    CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CREATED_BY int,
    UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATED_BY int
);
```

---

## 6. Security Notes

- All endpoints **except** `GET /`, `GET /api`, and `POST /api/auth/signin` require a valid JWT.
- Pass the token via the `Authorization` header: `Authorization: Bearer <token>`.
- JWT tokens expire after **24 hours** (`jwtExpirationMs: 86400000` ms).
- Sessions are **stateless** — no server-side session storage.
- CORS is enabled for all origins (`*`) with allowed methods: GET, POST, PUT, PATCH, DELETE, OPTIONS.


---

## 7. Running Tests

### Run All Tests

```bash
./mvnw test
```

### Run a Specific Test Class

```bash
./mvnw test -Dtest=AuthServiceImplTest
./mvnw test -Dtest=UserServiceImplTest
```

### Test Results Location

Surefire reports are generated in:

```
target/surefire-reports/
```

---

## 8. Test Coverage

Unit tests are written with **JUnit 5** + **Mockito** and live under `src/test/java/com/dnag4/app/starter/service/`.

> **Note (Java 25):** The project uses Byte Buddy via Mockito. Since Byte Buddy officially supports up to Java 24, the Surefire plugin is configured with `-Dnet.bytebuddy.experimental=true` in `pom.xml` to allow mocking on Java 25+.

### AuthServiceImplTest

Tests for `AuthServiceImpl` — all scenarios of the `Login` method:

| Test | Scenario | Expected |
|---|---|---|
| `login_validCredentials_returns200WithToken` | Valid username + password | `200 OK`, `USER_LOGGED_IN`, JWT token returned |
| `login_userNotFound_returns401` | Username not in database | `401 Unauthorized`, `USER_NOT_FOUND` |
| `login_wrongPassword_returns401` | Username correct, wrong password | `401 Unauthorized`, `WRONG_CREDENTIALS` |
| `login_unexpectedException_returns500` | Unexpected runtime error | `500 Internal Server Error`, `INTERNAL_SERVER_ERROR` |
| `login_responseAlwaysHasTimestamp` | Any successful login | Response timestamp is never null |

### UserServiceImplTest

Tests for `UserServiceImpl`, grouped by method using nested `@Nested` classes:

#### `findByUsername`

| Test | Scenario | Expected |
|---|---|---|
| `findByUsername_found_returns200` | Username exists | `200 OK`, user data returned |
| `findByUsername_notFound_returns404` | Username not found | `404 Not Found` |
| `findByUsername_repositoryThrows_returns500` | DB error | `500 Internal Server Error` |

#### `findAll`

| Test | Scenario | Expected |
|---|---|---|
| `findAll_usersExist_returns200` | Users in DB | `200 OK`, list returned |
| `findAll_noUsers_returns204` | Empty DB | `204 No Content` |
| `findAll_repositoryThrows_returns500` | DB error | `500 Internal Server Error` |

#### `create`

| Test | Scenario | Expected |
|---|---|---|
| `create_newUser_returns201` | Unique username | `201 Created`, user data returned |
| `create_nullStatus_defaultsFalse` | `status` field omitted | Status defaults to `false` |
| `create_duplicateUsername_returns409` | Username already taken | `409 Conflict` |
| `create_repositoryThrowsOnSave_returns500` | DB error on save | `500 Internal Server Error` |

#### `update`

| Test | Scenario | Expected |
|---|---|---|
| `update_userExists_returns200` | Valid ID + new data | `200 OK`, updated user returned |
| `update_nullPassword_doesNotEncodePassword` | Password field is null | Password encoder NOT called |
| `update_blankPassword_doesNotEncodePassword` | Password field is blank | Password encoder NOT called |
| `update_userNotFound_returns404` | ID doesn't exist | `404 Not Found` |
| `update_repositoryThrowsOnSave_returns500` | DB error on save | `500 Internal Server Error` |
