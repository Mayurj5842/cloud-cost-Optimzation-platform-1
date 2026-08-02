# CloudCostAI Authentication Backend - Setup Guide

This guide will help you set up and run the Spring Boot backend with PostgreSQL, JWT authentication, and BCrypt password hashing.

## System Requirements

- **Java 17+** - Already installed ✓
- **Maven 3.8.1+** - Installed at `C:\Maven\maven-3.10.0-rc-1`
- **PostgreSQL 12+** - Or Docker for database
- **Node.js/npm** - For frontend (separate from backend)

## Setup Options

Choose ONE of the setup methods below:

---

## OPTION 1: Docker (Easiest - Recommended)

### Prerequisites
- Install Docker Desktop from https://www.docker.com/products/docker-desktop

### Steps

1. **Start PostgreSQL in Docker**
   ```powershell
   cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend
   docker-compose up -d postgres
   ```

2. **Verify Database is Running**
   ```powershell
   docker-compose logs postgres
   ```
   Look for "database system is ready to accept connections"

3. **Build & Run Backend**
   ```powershell
   cd backend
   .\run-backend.ps1
   ```

### Stop Services
```powershell
docker-compose down
```

### Troubleshooting Docker
```powershell
# View all containers
docker ps -a

# View PostgreSQL logs
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres

# Remove everything (WARNING: Deletes data)
docker-compose down -v
```

---

## OPTION 2: Local PostgreSQL Installation

### Prerequisites
- Install PostgreSQL from https://www.postgresql.org/download/windows/
- During installation, remember the password you set for the `postgres` user

### Steps

1. **Create Database**
   
   Option A: Using PowerShell script (Easiest)
   ```powershell
   cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend
   .\setup-postgres.ps1
   ```
   
   Option B: Using Command Line
   ```powershell
   psql -U postgres -c "CREATE DATABASE cloudcostai;"
   ```

2. **Update Backend Configuration** (if PostgreSQL password is different)
   
   Edit: `backend/src/main/resources/application.yml`
   
   Change the password if you used a different one during PostgreSQL installation:
   ```yaml
   spring:
     datasource:
       username: postgres
       password: YOUR_PASSWORD_HERE  # Change this
   ```

3. **Build & Run Backend**
   ```powershell
   cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend
   .\run-backend.ps1
   ```

### Verify PostgreSQL is Running
```powershell
psql -U postgres -d cloudcostai -c "SELECT NOW();"
```

---

## OPTION 3: Manual Maven Commands

### Build Backend
```powershell
# Set Maven in PATH (one-time in current session)
$env:PATH += ";C:\Maven\maven-3.10.0-rc-1\bin"

# Navigate to backend
cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend\backend

# Clean and build
mvn clean package -DskipTests

# Or just build (faster if already built)
mvn package -DskipTests
```

### Run Backend
```powershell
# Set Maven in PATH (if not already set)
$env:PATH += ";C:\Maven\maven-3.10.0-rc-1\bin"

# Run Spring Boot
mvn spring-boot:run
```

---

## Testing the Backend

Once running, test the API endpoints:

### 1. Register a User
```powershell
$body = @{
    email = "testuser@example.com"
    password = "Test@1234"
    fullName = "Test User"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/api/auth/register" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

### 2. Login
```powershell
$body = @{
    email = "testuser@example.com"
    password = "Test@1234"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8081/api/auth/login" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body

$token = $response.token
Write-Host "Token: $token"
```

### 3. Use Token for Protected Endpoint
```powershell
$headers = @{
    "Authorization" = "Bearer $token"
}

Invoke-RestMethod -Uri "http://localhost:8081/api/auth/logout" `
  -Method Post `
  -Headers $headers
```

---

## Frontend Integration

### 1. Start Frontend
```powershell
cd c:\Users\LENOVO\Desktop\CloudCostAI\frontend
npm install
npm run dev
```

### 2. Open Browser
```
http://localhost:5173  # or whatever port Vite shows
```

### 3. Test Auth Flow
- Go to Register page → Create account
- Go to Login page → Login with credentials
- You should be redirected to Dashboard
- Token is automatically sent with all API requests

---

## Production Deployment

### Environment Variables

Create a `.env` file:
```env
DB_URL=jdbc:postgresql://your-db-host:5432/cloudcostai
DB_USER=your_db_user
DB_PASSWORD=your_secure_password
JWT_SECRET=your-very-secure-random-secret-at-least-32-chars
```

### Run with Production Config
```powershell
# Set environment variables
$env:DB_URL = "jdbc:postgresql://prod-db:5432/cloudcostai"
$env:DB_USER = "prod_user"
$env:DB_PASSWORD = "secure_password"
$env:JWT_SECRET = "your-secret-key"

# Run with production profile
mvn spring-boot:run -Dspring.profiles.active=prod
```

### Docker Deployment
```powershell
cd backend

# Build image
docker build -t cloudcostai-auth:latest .

# Run container
docker run -d `
  --name cloudcostai-auth `
  -p 8081:8081 `
  -e DB_URL="jdbc:postgresql://postgres:5432/cloudcostai" `
  -e DB_USER="postgres" `
  -e DB_PASSWORD="postgres" `
  -e JWT_SECRET="your-secret" `
  --network cloudcostai-network `
  cloudcostai-auth:latest
```

---

## Troubleshooting

### Problem: "mvn: The term 'mvn' is not recognized"

**Solution:** Set Maven in PATH for current session:
```powershell
$env:PATH += ";C:\Maven\maven-3.10.0-rc-1\bin"
```

Or make it permanent by adding to Environment Variables:
1. Win + X → Click "System"
2. "Advanced system settings" → "Environment Variables"
3. Under "System variables" find "Path"
4. Click "Edit" → "New" → Add `C:\Maven\maven-3.10.0-rc-1\bin`
5. Click OK, restart PowerShell/CMD

### Problem: "Connection to localhost:5432 refused"

**Solution:**
1. Check PostgreSQL is running:
   - Option A: `docker-compose ps postgres`
   - Option B: `psql -U postgres -c "SELECT 1;"`

2. Verify database exists:
   - `psql -U postgres -c "\l" | grep cloudcostai`

3. Check credentials in `application.yml` match your setup

### Problem: Port 8081 already in use

**Solution:** Change port in `application.yml`:
```yaml
server:
  port: 8082  # or another available port
```

### Problem: Build fails with "invalid signature file"

**Solution:** Clean Maven cache:
```powershell
rmdir %USERPROFILE%\.m2\repository -Force -Recurse
mvn clean
```

### Problem: JWT Secret too short

**Solution:** Update in `application.yml`:
```yaml
jwt:
  secret: "Generate-A-Long-Random-Secret-At-Least-32-Characters-Long-For-Security"
```

---

## File Structure

```
backend/
├── pom.xml                          # Maven configuration
├── Dockerfile                       # Docker image definition
├── README.md                        # Backend documentation
├── run-backend.ps1                  # PowerShell startup script
├── run-backend.bat                  # CMD startup script
├── setup-postgres.ps1               # PostgreSQL setup script
├── src/
│   ├── main/
│   │   ├── java/com/cloudcostai/auth/
│   │   │   ├── AuthApplication.java
│   │   │   ├── controller/AuthController.java
│   │   │   ├── entity/User.java
│   │   │   ├── repository/UserRepository.java
│   │   │   ├── service/UserService.java
│   │   │   ├── dto/AuthRequest.java
│   │   │   ├── dto/AuthResponse.java
│   │   │   └── security/
│   │   │       ├── SecurityConfig.java
│   │   │       ├── JwtUtil.java
│   │   │       └── JwtFilter.java
│   │   └── resources/
│   │       ├── application.yml      # Dev config
│   │       └── application-prod.yml # Prod config
│   └── test/                        # Unit tests
└── target/                          # Build output

../docker-compose.yml               # Services for Docker
```

---

## API Documentation

See `backend/README.md` for complete API documentation and examples.

---

## Quick Reference

| Command | Purpose |
|---------|---------|
| `.\run-backend.ps1` | Build and run backend (recommended) |
| `mvn clean package` | Build without running |
| `mvn spring-boot:run` | Run without building |
| `mvn test` | Run unit tests |
| `docker-compose up -d postgres` | Start PostgreSQL in Docker |
| `psql -U postgres -d cloudcostai` | Connect to database |

---

## Next Steps

1. ✅ Backend is running on `http://localhost:8081`
2. ⏭️ Start frontend: `npm run dev` in `frontend/`
3. ⏭️ Test auth flow by registering and logging in
4. ⏭️ Deploy to production when ready

---

## Support

- For backend issues, check `backend/README.md`
- For database issues, verify PostgreSQL connection
- For frontend issues, check `frontend/README.md` or network tab in browser DevTools

---

**Happy coding! 🚀**
