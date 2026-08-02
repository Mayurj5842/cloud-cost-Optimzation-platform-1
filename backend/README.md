# CloudCostAI Authentication Backend

A Spring Boot 3.1.4 authentication service with JWT, BCrypt, Spring Security, and PostgreSQL.

## Features

- ✅ User Registration with BCrypt password hashing
- ✅ JWT-based Login and Authentication
- ✅ Spring Security configuration with stateless sessions
- ✅ PostgreSQL database integration
- ✅ Email validation
- ✅ Protected routes supported via JWT tokens
- ✅ Production-ready configuration with environment variables

## Prerequisites

- Java 17+
- Maven 3.8.1+
- PostgreSQL 12+
- PostgreSQL/Docker setup for database

## Quick Start

### 1. Set up PostgreSQL Database

If you do not want to use Docker, use a local PostgreSQL installation instead. The backend can run against a local `postgres` service on `localhost:5432` as long as the `cloudcostai` database exists.

#### Option A: Manual PostgreSQL Setup (Recommended for local install)

If PostgreSQL is already installed locally:

```bash
psql -U postgres -c "CREATE DATABASE cloudcostai;"
```

If the default password is different, update `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    username: postgres
    password: YOUR_POSTGRES_PASSWORD
```

#### Option B: Using Docker & Docker Compose

```bash
cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend
docker-compose up -d postgres
```

This will start PostgreSQL on `localhost:5432` with:
- Database: `cloudcostai`
- User: `postgres`
- Password: `postgres`

> Note: Docker creates `cloudcostai` only when the PostgreSQL data volume initializes for the first time. If you previously started the container with a different database or password, run `docker-compose down -v` and then `docker-compose up -d postgres`.

#### Option C: Using pgAdmin (GUI)

1. Install pgAdmin from https://www.pgadmin.org/download/
2. Create a new server connection to PostgreSQL
3. Create a new database named `cloudcostai`

### 2. Build the Backend

```bash
cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend
mvn clean package -DskipTests
```

### 3. Run the Backend

```bash
cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend
mvn spring-boot:run
```

The backend will start on `http://localhost:8081`

## API Endpoints

### Register a New User

```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "SecurePassword123",
    "fullName": "John Doe"
  }'
```

**Response:**
```json
{
  "message": "User registered"
}
```

### Login

```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "SecurePassword123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Logout

```bash
curl -X POST http://localhost:8081/api/auth/logout \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Access Protected Resources

Include the JWT token in the `Authorization` header:

```bash
curl -X GET http://localhost:8081/api/some-protected-endpoint \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Configuration

### Development (application.yml)

Default configuration for local development. PostgreSQL at `localhost:5432`.

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cloudcostai
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update  # Auto-create/update tables

jwt:
  secret: CloudCostAI-JWT-Secret-Key-Please-Change-This-In-Production-Environment-2026
  expiration-ms: 86400000  # 1 day
```

### Production (application-prod.yml)

Use environment variables for sensitive data:

```bash
export DB_URL=jdbc:postgresql://prod-db.example.com:5432/cloudcostai
export DB_USER=prod_user
export DB_PASSWORD=secure_password
export JWT_SECRET=your-very-secure-random-secret-key-at-least-32-chars

cd backend
mvn spring-boot:run -Dspring.profiles.active=prod
```

Or run the JAR directly:

```bash
java -Dspring.profiles.active=prod \
  -Dspring.datasource.url=$DB_URL \
  -Dspring.datasource.username=$DB_USER \
  -Dspring.datasource.password=$DB_PASSWORD \
  -Djwt.secret=$JWT_SECRET \
  -jar target/auth-0.0.1-SNAPSHOT.jar
```

## Docker Deployment

### Build Docker Image

```bash
cd backend
mvn clean package -DskipTests
docker build -t cloudcostai-auth:latest .
```

### Run with Docker Compose

```bash
cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend
docker-compose up -d
```

This starts both PostgreSQL and the Spring Boot backend.

### Run Docker Container

```bash
docker run -d \
  --name cloudcostai-auth \
  -p 8081:8081 \
  -e DB_URL=jdbc:postgresql://postgres:5432/cloudcostai \
  -e DB_USER=postgres \
  -e DB_PASSWORD=postgres \
  -e JWT_SECRET=your-secure-secret \
  cloudcostai-auth:latest
```

## Frontend Integration

The React frontend is configured to use JWT tokens. See `frontend/src/services/authService.jsx` for integration details.

### Token Storage

- Tokens are stored in browser `localStorage` under the key `token`
- Axios is configured to automatically attach tokens to API requests
- Use `PrivateRoute` component to protect routes

### Example Usage

```jsx
import { loginUser, setToken } from "../services/authService";
import PrivateRoute from "../routes/PrivateRoute";

// Login and store token
const res = await loginUser({ email: "user@example.com", password: "pass" });
setToken(res.data.token);

// Use PrivateRoute to protect pages
<PrivateRoute>
  <Dashboard />
</PrivateRoute>
```

## Troubleshooting

### Maven not found

Install Maven using the setup script or download from https://maven.apache.org/download.cgi

### PostgreSQL Connection Refused

1. Check PostgreSQL is running: `psql -U postgres -c "SELECT 1;"`
2. Verify database exists: `psql -U postgres -l | grep cloudcostai`
3. Check credentials in `application.yml`

### Invalid JWT Secret

The JWT secret must be at least 32 bytes. Update `jwt.secret` in `application.yml` if needed.

### Port 8081 Already in Use

Change the port in `application.yml`:

```yaml
server:
  port: 8082
```

## Project Structure

```
backend/
├── pom.xml
├── Dockerfile
├── src/
│   ├── main/
│   │   ├── java/com/cloudcostai/auth/
│   │   │   ├── AuthApplication.java          # Main Spring Boot app
│   │   │   ├── controller/
│   │   │   │   └── AuthController.java       # /api/auth/* endpoints
│   │   │   ├── entity/
│   │   │   │   └── User.java                 # User JPA entity
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java       # User CRUD repo
│   │   │   ├── service/
│   │   │   │   └── UserService.java          # User business logic
│   │   │   ├── dto/
│   │   │   │   ├── AuthRequest.java          # Login/Register DTO
│   │   │   │   └── AuthResponse.java         # JWT response DTO
│   │   │   └── security/
│   │   │       ├── SecurityConfig.java       # Spring Security config
│   │   │       ├── JwtUtil.java              # JWT token generation/validation
│   │   │       └── JwtFilter.java            # JWT token filter
│   │   └── resources/
│   │       ├── application.yml               # Dev config
│   │       └── application-prod.yml          # Prod config
│   └── test/
└── target/
    └── auth-0.0.1-SNAPSHOT.jar
```

## Security Notes

1. **Change the JWT Secret**: Update `jwt.secret` in `application-prod.yml` before deploying to production
2. **Use HTTPS**: Always use HTTPS in production
3. **Password Hashing**: Passwords are hashed using BCrypt with strength 10
4. **CSRF Protection**: Disabled for REST API (JWT used instead)
5. **Session Management**: Stateless (no server-side sessions)

## Testing

### Run Unit Tests

```bash
cd backend
mvn test
```

### Manual Testing with Postman

1. Import the API endpoints from the sections above
2. Register a user first
3. Login to get a JWT token
4. Use the token in the `Authorization` header for protected routes

## Next Steps

- Add email verification
- Implement password reset flow
- Add refresh tokens
- Implement role-based access control (RBAC)
- Add API documentation with Swagger/OpenAPI

## Support

For issues, check logs:

```bash
cd backend
tail -f logs/application.log
```

Or build with debug enabled:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
```
