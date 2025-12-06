# 🚀 RideShare Backend

A mini Ride Sharing backend application built with **Spring Boot**, **MongoDB**, and **JWT Authentication**.

## 📋 Features

- ✅ User Registration & Login with JWT Authentication
- ✅ Role-based Access Control (USER & DRIVER)
- ✅ Request a Ride (Passenger)
- ✅ View Pending Ride Requests (Driver)
- ✅ Accept Ride (Driver)
- ✅ Complete Ride (User/Driver)
- ✅ View User's Own Rides
- ✅ Input Validation with Jakarta Validation
- ✅ Global Exception Handling
- ✅ Clean Architecture (Controller → Service → Repository)

## 🏗️ System Architecture

### High-Level Architecture

The RideShare application follows a **layered architecture** pattern with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                     Client (REST API)                        │
│                  (cURL, Postman, Frontend)                   │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                    Security Layer                            │
│  ┌────────────────┐          ┌──────────────────┐          │
│  │ JWT Filter     │  -----→  │ Security Config  │          │
│  └────────────────┘          └──────────────────┘          │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                   Controller Layer                           │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐        │
│  │ Auth         │ │ Ride         │ │ Driver       │        │
│  │ Controller   │ │ Controller   │ │ Controller   │        │
│  └──────────────┘ └──────────────┘ └──────────────┘        │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                    Service Layer                             │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐        │
│  │ User         │ │ Ride         │ │ Custom       │        │
│  │ Service      │ │ Service      │ │ UserDetails  │        │
│  └──────────────┘ └──────────────┘ └──────────────┘        │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                  Repository Layer                            │
│  ┌──────────────┐          ┌──────────────────┐            │
│  │ User         │          │ Ride             │            │
│  │ Repository   │          │ Repository       │            │
│  └──────────────┘          └──────────────────┘            │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                      MongoDB                                 │
│         ┌─────────────┐    ┌─────────────┐                 │
│         │   Users     │    │   Rides     │                 │
│         │ Collection  │    │ Collection  │                 │
│         └─────────────┘    └─────────────┘                 │
└─────────────────────────────────────────────────────────────┘
```

### Component Details

#### 1. **Security Layer**
- **JwtRequestFilter**: Intercepts incoming requests and validates JWT tokens
- **SecurityConfig**: Configures HTTP security, defines protected/public endpoints
- **JwtUtil**: Utility for token generation, validation, and extraction

#### 2. **Controller Layer**
- **AuthController**: Handles registration and login (`/api/auth/*`)
- **RideController**: Manages ride operations for users (`/api/v1/rides/*`)
- **DriverController**: Handles driver-specific operations (`/api/v1/driver/*`)
- **UserController**: Manages user-related endpoints (`/api/v1/user/*`)

#### 3. **Service Layer**
- **UserService**: Business logic for user registration and management
- **RideService**: Core ride-sharing logic (create, accept, complete rides)
- **CustomUserDetailsService**: Integrates with Spring Security for authentication

#### 4. **Repository Layer**
- **UserRepository**: MongoDB CRUD operations for User entities
- **RideRepository**: MongoDB CRUD operations for Ride entities

#### 5. **Data Models**
- **User**: `{ id, username, password, role }`
- **Ride**: `{ id, userId, driverId, pickupLocation, dropLocation, status, createdAt }`

### Authentication Flow

```
1. User Registration/Login
   ↓
2. Password hashed with BCrypt
   ↓
3. JWT Token generated (24-hour expiry)
   ↓
4. Token returned to client
   ↓
5. Client includes token in Authorization header
   ↓
6. JwtRequestFilter validates token
   ↓
7. SecurityContext populated with user details
   ↓
8. Request forwarded to controller
```

### Ride Request Flow

```
User (ROLE_USER)                  Driver (ROLE_DRIVER)
      │                                  │
      ├─ POST /api/v1/rides              │
      │  (Create Ride)                   │
      │  Status: REQUESTED               │
      │                                  │
      │                                  ├─ GET /api/v1/driver/rides/requests
      │                                  │  (View pending rides)
      │                                  │
      │                                  ├─ POST /api/v1/driver/rides/{id}/accept
      │                                  │  Status: ACCEPTED
      │                                  │
      ├─ POST /api/v1/rides/{id}/complete
      │  Status: COMPLETED               │
      │                                  │
      ├─ GET /api/v1/user/rides          │
      │  (View all rides)                │
```

### Security Features

1. **Password Encryption**: BCrypt hashing algorithm
2. **Stateless Authentication**: JWT tokens (no server-side sessions)
3. **Role-Based Access Control**: 
   - `ROLE_USER`: Create rides, view own rides, complete rides
   - `ROLE_DRIVER`: View pending rides, accept rides, view accepted rides
4. **CORS Configuration**: Configured for cross-origin requests
5. **Exception Handling**: Global exception handler with standardized error responses

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** with JWT
- **MongoDB** for database
- **Maven** for dependency management
- **Lombok** for reducing boilerplate code
- **Jakarta Validation** for input validation

## 📦 Project Structure

```
rideshare/
├── src/main/java/com/assignments/rideshare/
│   ├── config/           # Security & JWT configuration
│   ├── controller/       # REST API endpoints
│   ├── dto/              # Data Transfer Objects
│   ├── exception/        # Custom exceptions & global handler
│   ├── model/            # Entity models (User, Ride)
│   ├── repository/       # MongoDB repositories
│   ├── service/          # Business logic
│   ├── util/             # Utility classes (JwtUtil)
│   └── RideShareApplication.java
├── src/main/resources/
│   └── application.properties
└── pom.xml
```

## ⚙️ Prerequisites

1. **Java 17** or higher
2. **Maven 3.6+**
3. **MongoDB** running on `localhost:27017`

### Installing MongoDB

**macOS (using Homebrew):**
```bash
brew tap mongodb/brew
brew install mongodb-community
brew services start mongodb-community
```

**Windows:**
Download from [MongoDB Official Website](https://www.mongodb.com/try/download/community)

**Linux (Ubuntu):**
```bash
sudo apt-get install -y mongodb
sudo systemctl start mongodb
```

## 🚀 Getting Started

### 1. Clone or Navigate to Project Directory

```bash
cd /path/to/rideshare
```

### 2. Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
server.port=8080

# MongoDB Configuration
spring.data.mongodb.uri=mongodb://localhost:27017/rideshare
spring.data.mongodb.database=rideshare

# JWT Configuration
jwt.secret=your-secret-key-here-make-it-at-least-256-bits-long-for-security-purposes
jwt.expiration=86400000
```

**Important:** Change the `jwt.secret` to a strong, unique secret key for production!

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📡 API Endpoints

### Authentication Endpoints (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT token |

### Ride Endpoints (Authenticated)

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| POST | `/api/v1/rides` | Create a new ride | USER |
| POST | `/api/v1/rides/{id}/complete` | Complete a ride | USER/DRIVER |
| GET | `/api/v1/user/rides` | Get user's rides | USER |

### Driver Endpoints (ROLE_DRIVER)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/driver/rides/requests` | View pending rides |
| POST | `/api/v1/driver/rides/{id}/accept` | Accept a ride |
| GET | `/api/v1/driver/rides` | View driver's rides |

## 🧪 Testing with cURL

### 1. Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "john",
  "password": "1234",
  "role": "ROLE_USER"
}'
```

### 2. Register a Driver

```bash
curl -X POST http://localhost:8080/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "username": "driver1",
  "password": "abcd",
  "role": "ROLE_DRIVER"
}'
```

### 3. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d '{
  "username": "john",
  "password": "1234"
}'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john",
  "role": "ROLE_USER",
  "message": "Login successful"
}
```

**Save the token for subsequent requests!**

### 4. Create a Ride (User)

```bash
curl -X POST http://localhost:8080/api/v1/rides \
-H "Authorization: Bearer YOUR_JWT_TOKEN_HERE" \
-H "Content-Type: application/json" \
-d '{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}'
```

### 5. View Pending Rides (Driver)

```bash
curl -X GET http://localhost:8080/api/v1/driver/rides/requests \
-H "Authorization: Bearer DRIVER_JWT_TOKEN_HERE"
```

### 6. Accept a Ride (Driver)

```bash
curl -X POST http://localhost:8080/api/v1/driver/rides/{rideId}/accept \
-H "Authorization: Bearer DRIVER_JWT_TOKEN_HERE"
```

### 7. Complete a Ride

```bash
curl -X POST http://localhost:8080/api/v1/rides/{rideId}/complete \
-H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

### 8. Get User's Rides

```bash
curl -X GET http://localhost:8080/api/v1/user/rides \
-H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## 📝 Request/Response Examples

### Register Request

```json
{
  "username": "john",
  "password": "1234",
  "role": "ROLE_USER"
}
```

### Create Ride Request

```json
{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}
```

### Ride Response

```json
{
  "id": "6581f9a3b2e1c45a3d123456",
  "userId": "6581f8a3b2e1c45a3d123455",
  "driverId": null,
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar",
  "status": "REQUESTED",
  "createdAt": "2025-12-06T10:30:00.000+00:00"
}
```

## 🛡️ Security Features

- **BCrypt Password Encoding** - Passwords are securely hashed
- **JWT Authentication** - Stateless authentication using tokens
- **Role-based Authorization** - Separate permissions for users and drivers
- **Security Filter Chain** - Protects endpoints based on roles

## ❌ Error Handling

The application uses global exception handling with consistent error responses:

```json
{
  "error": "VALIDATION_ERROR",
  "message": "Pickup location is required",
  "timestamp": "2025-12-06T10:30:00"
}
```

**Error Types:**
- `NOT_FOUND` - Resource not found (404)
- `BAD_REQUEST` - Invalid request (400)
- `UNAUTHORIZED` - Authentication failed (401)
- `ACCESS_DENIED` - Insufficient permissions (403)
- `VALIDATION_ERROR` - Input validation failed (400)

## 🔍 Validation Rules

### Registration:
- Username: 3-20 characters, required
- Password: minimum 4 characters, required
- Role: must be "ROLE_USER" or "ROLE_DRIVER"

### Create Ride:
- Pickup Location: required, not blank
- Drop Location: required, not blank

## 🗄️ Database Schema

### Users Collection
```javascript
{
  "_id": ObjectId,
  "username": String (unique),
  "password": String (encrypted),
  "role": String ("ROLE_USER" | "ROLE_DRIVER")
}
```

### Rides Collection
```javascript
{
  "_id": ObjectId,
  "userId": String,
  "driverId": String (nullable),
  "pickupLocation": String,
  "dropLocation": String,
  "status": String ("REQUESTED" | "ACCEPTED" | "COMPLETED"),
  "createdAt": Date
}
```

## 🐛 Troubleshooting

### MongoDB Connection Error
```
Error: MongoSocketOpenException: Exception opening socket
```
**Solution:** Make sure MongoDB is running:
```bash
# macOS
brew services start mongodb-community

# Linux
sudo systemctl start mongodb
```

### JWT Token Expired
**Solution:** Login again to get a new token. Token expiry is set to 24 hours by default.

### Port Already in Use
```
Web server failed to start. Port 8080 was already in use
```
**Solution:** Change the port in `application.properties` or stop the process using port 8080:
```bash
# macOS/Linux
lsof -ti:8080 | xargs kill -9
```

## 📚 Dependencies (from pom.xml)

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Data MongoDB -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-mongodb</artifactId>
    </dependency>
    
    <!-- Spring Boot Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- Spring Boot Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- JWT (io.jsonwebtoken) -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.12.3</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

## 📄 License

This is a student project created for educational purposes.

## 👨‍💻 Author

Created as part of Spring Boot in-class mini project assignment.

## 🎯 Learning Outcomes

This project demonstrates:
- REST API design
- MongoDB integration with Spring Data
- JWT authentication & authorization
- Role-based access control
- Input validation
- Exception handling
- Clean code architecture
- Security best practices

---

**Happy Coding! 🚀**
