# Spring Security with JWT Authentication

A complete Spring Boot application implementing JWT-based authentication and role-based authorization.

## Project Overview

This project demonstrates a secure REST API using Spring Security with JWT (JSON Web Token) authentication. It includes user registration, login, token generation, and role-based access control.

## Technology Stack

- **Spring Boot**: 4.1.3
- **Java**: 21
- **Spring Security**: For authentication and authorization
- **Spring Data JPA**: For database operations
- **PostgreSQL**: Database
- **JWT (JJWT)**: For token generation and validation
- **Lombok**: For reducing boilerplate code
- **SpringDoc OpenAPI**: For API documentation

## Project Structure

```
src/main/java/com/example/spring_security_day1/
├── SpringSecurityDay1Application.java    # Main application class
├── config/
│   ├── SecurityConfig.java              # Security configuration
│   └── JwtAuthenticationFilter.java     # JWT filter for request interception
├── controller/
│   ├── AuthController.java              # Authentication endpoints (login)
│   └── UserController.java              # User management endpoints
├── entity/
│   ├── Users.java                       # User entity implementing UserDetails
│   └── Role.java                         # Role entity
├── repository/
│   ├── UserRepository.java              # User data access
│   └── RoleRepository.java              # Role data access
└── service/
    ├── UserService.java                 # User business logic
    ├── JwtService.java                  # JWT token operations
    └── CustomUserDetailsService.java    # Custom UserDetailsService implementation
```

## Database Schema

### Tables

1. **users**: Stores user information
   - id (Primary Key)
   - name
   - email (Unique)
   - password (BCrypt encrypted)

2. **roles**: Stores available roles
   - id (Primary Key)
   - name (Unique) - e.g., USER, ADMIN

3. **user_roles**: Many-to-many relationship between users and roles
   - user_id (Foreign Key)
   - role_id (Foreign Key)

## Configuration

### application.yaml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/security_db
    username: postgres
    password: root
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

security:
  jwt:
    secret-key: mySecretKeyForJWTTokenGenerationAndValidation123456789
    expiration-time: 86400000  # 24 hours in milliseconds
```

## Key Components Explained

### 1. SecurityConfig.java

**Purpose**: Configures Spring Security filter chain and authentication rules.

**Key Features**:
- Disables CSRF protection (stateless API)
- Configures URL-based authorization:
  - `/api/register`, `/api/hello`, `/auth/login` - Public access
  - `/api/admin/**` - ADMIN role only
  - `/api/user/**` - USER or ADMIN role
  - All other endpoints - Require authentication
- Sets session management to STATELESS (no HTTP sessions)
- Configures JWT filter before UsernamePasswordAuthenticationFilter
- Sets up AuthenticationProvider with BCrypt password encoder

**Important Code**:
```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/register", "/api/hello", "/auth/login").permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
            .anyRequest().authenticated()
        )
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .authenticationProvider(authenticationProvider())
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
}
```

### 2. JwtAuthenticationFilter.java

**Purpose**: Intercepts incoming requests, extracts JWT from Authorization header, validates it, and sets authentication in SecurityContext.

**Flow**:
1. Extracts Authorization header from request
2. Checks if header starts with "Bearer "
3. Extracts JWT token and email from token
4. Loads UserDetails from database using email
5. Validates token
6. If valid, creates Authentication object and sets it in SecurityContextHolder
7. Continues filter chain

**Important Code**:
```java
@Override
protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {
    final String authorizationHeader = request.getHeader("Authorization");
    
    String email = null;
    String jwt = null;
    
    if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
        jwt = authorizationHeader.substring(7);
        email = jwtService.extractEmail(jwt);
    }
    
    if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
        UserDetails userDetails = this.customUserDetailsService.loadUserByUsername(email);
        
        if (jwtService.validateToken(jwt, userDetails.getUsername())) {
            UsernamePasswordAuthenticationToken authenticationToken = 
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
    }
    
    filterChain.doFilter(request, response);
}
```

### 3. JwtService.java

**Purpose**: Handles JWT token generation, validation, and claims extraction.

**Key Methods**:
- `generateToken(UserDetails userDetails)`: Generates JWT token with user details
- `extractEmail(String token)`: Extracts email (subject) from token
- `extractExpiration(String token)`: Extracts expiration date from token
- `validateToken(String token, String email)`: Validates token signature and expiration

**Token Structure**:
- Subject: User email
- Claims: Custom claims (can be extended)
- Issued At: Current timestamp
- Expiration: Current timestamp + configured expiration time
- Signature: HMAC-SHA256 with secret key

### 4. CustomUserDetailsService.java

**Purpose**: Implements Spring Security's UserDetailsService to load user-specific data.

**Flow**:
1. Receives username (email) from authentication process
2. Queries UserRepository to find user by email
3. Returns UserDetails object (Users entity implements UserDetails)
4. Throws UsernameNotFoundException if user doesn't exist

**Important Code**:
```java
@Override
public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    Users user = userRepository.findByEmail(email);
    if (user == null) {
        throw new UsernameNotFoundException("User not found with email: " + email);
    }
    return user;
}
```

### 5. Users.java (Entity)

**Purpose**: Represents user in database and implements UserDetails interface for Spring Security integration.

**Key Features**:
- Implements UserDetails interface
- Maps roles to GrantedAuthority with "ROLE_" prefix
- Returns email as username
- All account status methods return true (active account)

**Important Code**:
```java
@Override
public Collection<? extends GrantedAuthority> getAuthorities() {
    return roles.stream()
        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
        .collect(Collectors.toList());
}

@Override
public String getUsername() {
    return email;
}
```

### 6. Role.java (Entity)

**Purpose**: Represents user roles (USER, ADMIN, etc.) for authorization.

**Features**:
- Simple entity with id and name
- Used in many-to-many relationship with Users
- Role names are converted to "ROLE_NAME" format for Spring Security

### 7. UserService.java

**Purpose**: Handles user registration with role assignment.

**Key Features**:
- Validates email uniqueness
- Encrypts password using BCrypt
- Assigns default USER role if no roles provided
- Creates roles if they don't exist
- Transactional operation for data consistency

**Important Code**:
```java
@Transactional
public Users registerUser(String name, String email, String password, List<String> roleNames) {
    // Check if user exists
    if (userRepository.findByEmail(email) != null) {
        throw new RuntimeException("User with email " + email + " already exists");
    }
    
    // Create user with encoded password
    Users user = new Users();
    user.setName(name);
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(password));
    
    // Assign roles (default to USER if none provided)
    if (roleNames != null && !roleNames.isEmpty()) {
        // Create or find roles and assign to user
    } else {
        // Assign default USER role
    }
    
    return userRepository.save(user);
}
```

### 8. AuthController.java

**Purpose**: Handles authentication endpoint (login).

**Flow**:
1. Receives email and password
2. Authenticates using AuthenticationManager
3. Loads UserDetails from database
4. Generates JWT token
5. Returns token and email in response

**Important Code**:
```java
@PostMapping("/login")
public Map<String, String> login(@RequestParam String email, @RequestParam String password) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(email, password)
    );
    
    UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
    String token = jwtService.generateToken(userDetails);
    
    Map<String, String> response = new HashMap<>();
    response.put("token", token);
    response.put("email", email);
    return response;
}
```

### 9. UserController.java

**Purpose**: Handles user management and protected endpoints.

**Endpoints**:
- `GET /api/hello` - Public endpoint
- `POST /api/register` - Register new user (with optional roles)
- `POST /api/login` - Login endpoint (alternative to AuthController)
- `GET /api/home` - Protected endpoint (requires authentication)
- `GET /api/user/dashboard` - USER or ADMIN role required
- `GET /api/admin/dashboard` - ADMIN role only

## Authentication Flow

### Registration Flow

```
1. Client sends POST /api/register with name, email, password, (optional roles)
2. UserController receives request
3. UserService validates email uniqueness
4. UserService encrypts password with BCrypt
5. UserService assigns roles (default USER if none provided)
6. User saved to database
7. Returns user object (without password)
```

### Login Flow

```
1. Client sends POST /auth/login with email and password
2. AuthController receives request
3. AuthenticationManager authenticates credentials
4. CustomUserDetailsService loads user from database
5. DaoAuthenticationProvider verifies password using BCrypt
6. If successful, JwtService generates JWT token
7. Token returned to client with email
```

### Protected Resource Access Flow

```
1. Client sends request with Authorization: Bearer <token> header
2. JwtAuthenticationFilter intercepts request
3. Extracts JWT from Authorization header
4. JwtService validates token (signature, expiration)
5. CustomUserDetailsService loads user details
6. If valid, sets Authentication in SecurityContextHolder
7. SecurityConfig checks authorization (roles)
8. If authorized, controller processes request
9. Response returned to client
```

## API Endpoints

### Public Endpoints (No Authentication Required)

- **GET** `/api/hello` - Returns "Hello world!!"
- **POST** `/api/register` - Register new user
  - Parameters: `name`, `email`, `password`, `roles` (optional)
  - Example: `POST /api/register?name=John&email=john@example.com&password=pass123&roles=USER,ADMIN`
- **POST** `/auth/login` - Login and get JWT token
  - Parameters: `email`, `password`
  - Example: `POST /auth/login?email=john@example.com&password=pass123`
  - Response: `{"token": "jwt_token_here", "email": "john@example.com"}`

### Protected Endpoints (Authentication Required)

- **GET** `/api/home` - Returns "Welcome to the home page!"
  - Requires: Valid JWT token in Authorization header
  - Header: `Authorization: Bearer <token>`

### Role-Based Endpoints

- **GET** `/api/user/dashboard` - User dashboard
  - Requires: Valid JWT token + USER or ADMIN role
  - Header: `Authorization: Bearer <token>`

- **GET** `/api/admin/dashboard` - Admin dashboard
  - Requires: Valid JWT token + ADMIN role
  - Header: `Authorization: Bearer <token>`

## How to Use

### 1. Setup Database

Ensure PostgreSQL is running and create database:
```sql
CREATE DATABASE security_db;
```

Update `application.yaml` with your database credentials if needed.

### 2. Run the Application

```bash
./mvnw spring-boot:run
```

Or run the main class `SpringSecurityDay1Application` from your IDE.

### 3. Register a User

```bash
curl -X POST "http://localhost:8080/api/register?name=John&email=john@example.com&password=pass123"
```

To register with specific roles:
```bash
curl -X POST "http://localhost:8080/api/register?name=Admin&email=admin@example.com&password=admin123&roles=ADMIN"
```

### 4. Login to Get Token

```bash
curl -X POST "http://localhost:8080/auth/login?email=john@example.com&password=pass123"
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "john@example.com"
}
```

### 5. Access Protected Endpoints

Use the token in Authorization header:
```bash
curl -X GET "http://localhost:8080/api/home" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

Access user dashboard:
```bash
curl -X GET "http://localhost:8080/api/user/dashboard" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

Access admin dashboard (requires ADMIN role):
```bash
curl -X GET "http://localhost:8080/api/admin/dashboard" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

## Security Best Practices Implemented

1. **Password Encryption**: BCrypt password encoder for secure password storage
2. **JWT Validation**: Token signature verification and expiration checking
3. **Stateless Authentication**: No HTTP sessions, token-based authentication
4. **Role-Based Access Control**: Fine-grained authorization using roles
5. **CSRF Protection**: Disabled for stateless API (appropriate for REST APIs)
6. **Secret Key Management**: Configurable secret key for JWT signing
7. **Token Expiration**: Configurable token expiration time
8. **Input Validation**: Email uniqueness check during registration

## Testing with Postman

### 1. Register User
- Method: POST
- URL: `http://localhost:8080/api/register`
- Params (x-www-form-urlencoded):
  - name: John Doe
  - email: john@example.com
  - password: password123
  - roles: USER (optional)

### 2. Login
- Method: POST
- URL: `http://localhost:8080/auth/login`
- Params (x-www-form-urlencoded):
  - email: john@example.com
  - password: password123
- Copy the token from response

### 3. Access Protected Endpoint
- Method: GET
- URL: `http://localhost:8080/api/user/dashboard`
- Headers:
  - Authorization: Bearer `<paste_token_here>`

## Common Issues and Solutions

### Issue: "User not found" error
**Solution**: Ensure user is registered before attempting login.

### Issue: "Bad credentials" error
**Solution**: Verify email and password are correct. Passwords are case-sensitive.

### Issue: "Access Denied" for protected endpoints
**Solution**: Ensure you have a valid JWT token in the Authorization header with "Bearer " prefix.

### Issue: "403 Forbidden" for role-based endpoints
**Solution**: Ensure your user has the required role (USER or ADMIN). Register with appropriate roles.

### Issue: Token expiration
**Solution**: The default token expiration is 24 hours. After expiration, login again to get a new token.

## Future Enhancements

1. **Refresh Tokens**: Implement refresh token mechanism for better user experience
2. **Email Verification**: Add email verification during registration
3. **Password Reset**: Implement forgot password functionality
4. **OAuth2 Integration**: Add social login (Google, GitHub, etc.)
5. **Rate Limiting**: Add rate limiting to prevent brute force attacks
6. **Audit Logging**: Log authentication and authorization events
7. **CORS Configuration**: Configure CORS for frontend integration
8. **DTOs**: Use Data Transfer Objects instead of exposing entities directly
9. **Validation**: Add input validation using @Valid annotations
10. **Exception Handling**: Implement global exception handling with @ControllerAdvice

## License

This project is for educational purposes.
