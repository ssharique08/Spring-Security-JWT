# Line-by-Line Code Explanation

This document provides detailed line-by-line explanations for all key components of the Spring Security JWT application.

---

## 1. SecurityConfig.java

```java
package com.example.spring_security_day1.config;
```
**Line 1**: Package declaration. This class belongs to the `config` package.

```java
import com.example.spring_security_day1.service.CustomUserDetailsService;
```
**Line 3**: Imports the `CustomUserDetailsService` which loads user data from the database.

```java
import org.springframework.beans.factory.annotation.Autowired;
```
**Line 4**: Enables dependency injection using `@Autowired` annotation.

```java
import org.springframework.context.annotation.Bean;
```
**Line 5**: Allows creating Spring beans (managed objects) using `@Bean` annotation.

```java
import org.springframework.context.annotation.Configuration;
```
**Line 6**: Marks this class as a configuration class for Spring context.

```java
import org.springframework.security.authentication.AuthenticationManager;
```
**Line 7**: Imports AuthenticationManager interface for handling authentication requests.

```java
import org.springframework.security.authentication.AuthenticationProvider;
```
**Line 8**: Imports AuthenticationProvider interface for authentication strategy.

```java
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
```
**Line 9**: Imports DaoAuthenticationProvider which uses UserDetailsService for authentication.

```java
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
```
**Line 10**: Configuration class for setting up AuthenticationManager.

```java
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
```
**Line 11**: Builder class for configuring HTTP security settings.

```java
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
```
**Line 12**: Enables Spring Security web security support.

```java
import org.springframework.security.config.http.SessionCreationPolicy;
```
**Line 13**: Enum for session creation policies (STATELESS, ALWAYS, NEVER, etc.).

```java
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
```
**Line 14**: BCrypt password encoder for secure password hashing.

```java
import org.springframework.security.crypto.password.PasswordEncoder;
```
**Line 15**: Interface for password encoding.

```java
import org.springframework.security.web.SecurityFilterChain;
```
**Line 16**: Interface for security filter chain configuration.

```java
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
```
**Line 17**: Filter for username/password authentication.

```java
@Configuration
```
**Line 19**: Tells Spring this is a configuration class containing bean definitions.

```java
@EnableWebSecurity
```
**Line 20**: Enables Spring Security web security features.

```java
public class SecurityConfig {
```
**Line 21**: Class declaration for security configuration.

```java
@Autowired
```
**Line 23**: Injects CustomUserDetailsService bean.

```java
private CustomUserDetailsService customUserDetailsService;
```
**Line 24**: Field to hold the injected CustomUserDetailsService.

```java
@Autowired
```
**Line 26**: Injects JwtAuthenticationFilter bean.

```java
private JwtAuthenticationFilter jwtAuthenticationFilter;
```
**Line 27**: Field to hold the injected JWT filter.

```java
@Bean
```
**Line 29**: Defines a bean that Spring will manage.

```java
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
```
**Line 30**: Method to configure the security filter chain. Receives HttpSecurity builder and returns SecurityFilterChain.

```java
http
```
**Line 31**: Starts building the HTTP security configuration.

```java
.csrf(csrf -> csrf.disable())
```
**Line 32**: Disables CSRF protection. Required for stateless REST APIs that don't use sessions.

```java
.authorizeHttpRequests(auth -> auth
```
**Line 33**: Starts configuring authorization rules for HTTP requests.

```java
.requestMatchers("/api/register", "/api/hello", "/auth/login").permitAll()
```
**Line 34**: Allows public access (no authentication) to register, hello, and login endpoints.

```java
.requestMatchers("/api/admin/**").hasRole("ADMIN")
```
**Line 35**: Requires ADMIN role for any URL starting with /api/admin/

```java
.requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
```
**Line 36**: Requires USER or ADMIN role for any URL starting with /api/user/

```java
.anyRequest().authenticated()
```
**Line 37**: All other requests require authentication (valid JWT token).

```java
)
```
**Line 38**: Closes the authorizeHttpRequests configuration.

```java
.sessionManagement(session -> session
```
**Line 39**: Starts configuring session management.

```java
.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
```
**Line 40**: Sets session creation to STATELESS. Spring won't create or use HTTP sessions. Authentication is token-based only.

```java
)
```
**Line 41**: Closes the sessionManagement configuration.

```java
.authenticationProvider(authenticationProvider())
```
**Line 42**: Sets the custom AuthenticationProvider that uses our UserDetailsService and password encoder.

```java
.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
```
**Line 43**: Adds our JWT filter before the standard username/password filter. This ensures JWT validation happens before Spring's default authentication.

```java
return http.build();
```
**Line 44**: Builds and returns the SecurityFilterChain.

```java
}
```
**Line 45**: Closes the securityFilterChain method.

```java
@Bean
```
**Line 47**: Defines a PasswordEncoder bean.

```java
public PasswordEncoder passwordEncoder() {
```
**Line 48**: Method that returns a PasswordEncoder implementation.

```java
return new BCryptPasswordEncoder();
```
**Line 49**: Returns BCryptPasswordEncoder instance. BCrypt is a strong password hashing algorithm.

```java
}
```
**Line 50**: Closes the passwordEncoder method.

```java
@Bean
```
**Line 52**: Defines an AuthenticationProvider bean.

```java
public AuthenticationProvider authenticationProvider() {
```
**Line 53**: Method that returns an AuthenticationProvider.

```java
DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(customUserDetailsService);
```
**Line 54**: Creates DaoAuthenticationProvider with our CustomUserDetailsService. This provider will load users from the database.

```java
authenticationProvider.setPasswordEncoder(passwordEncoder());
```
**Line 55**: Sets the password encoder. The provider will use this to verify passwords during authentication.

```java
return authenticationProvider;
```
**Line 56**: Returns the configured authentication provider.

```java
}
```
**Line 57**: Closes the authenticationProvider method.

```java
@Bean
```
**Line 59**: Defines an AuthenticationManager bean.

```java
public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
```
**Line 60**: Method that receives AuthenticationConfiguration and returns AuthenticationManager.

```java
return config.getAuthenticationManager();
```
**Line 61**: Gets the AuthenticationManager from the configuration. This manager will be used to authenticate users.

```java
}
```
**Line 62**: Closes the authenticationManager method.

```java
}
```
**Line 63**: Closes the SecurityConfig class.

---

## 2. JwtAuthenticationFilter.java

```java
package com.example.spring_security_day1.config;
```
**Line 1**: Package declaration.

```java
import com.example.spring_security_day1.service.CustomUserDetailsService;
```
**Line 3**: Imports CustomUserDetailsService to load user data.

```java
import com.example.spring_security_day1.service.JwtService;
```
**Line 4**: Imports JwtService for token operations.

```java
import jakarta.servlet.FilterChain;
```
**Line 5**: FilterChain interface for filter chaining.

```java
import jakarta.servlet.ServletException;
```
**Line 6**: ServletException for servlet-related errors.

```java
import jakarta.servlet.http.HttpServletRequest;
```
**Line 7**: HttpServletRequest for HTTP request information.

```java
import jakarta.servlet.http.HttpServletResponse;
```
**Line 8**: HttpServletResponse for HTTP response information.

```java
import org.springframework.beans.factory.annotation.Autowired;
```
**Line 9**: Enables dependency injection.

```java
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
```
**Line 10**: Authentication token for username/password authentication.

```java
import org.springframework.security.core.context.SecurityContextHolder;
```
**Line 11**: Holds security context (authentication information) for the current request.

```java
import org.springframework.security.core.userdetails.UserDetails;
```
**Line 12**: UserDetails interface for user information.

```java
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
```
**Line 13**: Source for web authentication details (IP address, session ID, etc.).

```java
import org.springframework.stereotype.Component;
```
**Line 14**: Marks this class as a Spring component (bean).

```java
import org.springframework.web.filter.OncePerRequestFilter;
```
**Line 15**: Base filter class that guarantees execution once per request.

```java
import java.io.IOException;
```
**Line 17**: IOException for I/O errors.

```java
@Component
```
**Line 19**: Registers this class as a Spring bean.

```java
public class JwtAuthenticationFilter extends OncePerRequestFilter {
```
**Line 20**: Class declaration extending OncePerRequestFilter. This ensures the filter runs exactly once per request.

```java
@Autowired
```
**Line 22**: Injects JwtService.

```java
private JwtService jwtService;
```
**Line 23**: Field for JWT operations.

```java
@Autowired
```
**Line 25**: Injects CustomUserDetailsService.

```java
private CustomUserDetailsService customUserDetailsService;
```
**Line 26**: Field for loading user data.

```java
@Override
```
**Line 28**: Indicates this method overrides the parent class method.

```java
protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
```
**Line 29**: Main filter method. Called for each request. Receives request, response, and filter chain.

```java
throws ServletException, IOException {
```
**Line 30**: Declares exceptions that can be thrown.

```java
final String authorizationHeader = request.getHeader("Authorization");
```
**Line 32**: Extracts the Authorization header from the HTTP request.

```java
String email = null;
```
**Line 34**: Declares variable to store email extracted from token.

```java
String jwt = null;
```
**Line 35**: Declares variable to store the JWT token.

```java
if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
```
**Line 37**: Checks if Authorization header exists and starts with "Bearer " (standard JWT format).

```java
jwt = authorizationHeader.substring(7);
```
**Line 38**: Extracts the JWT token by removing "Bearer " prefix (7 characters).

```java
email = jwtService.extractEmail(jwt);
```
**Line 39**: Extracts email from the JWT token using JwtService.

```java
}
```
**Line 40**: Closes the if block.

```java
if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
```
**Line 42**: Checks if email was extracted AND user is not already authenticated (no authentication in security context).

```java
UserDetails userDetails = this.customUserDetailsService.loadUserByUsername(email);
```
**Line 43**: Loads user details from database using the email.

```java
if (jwtService.validateToken(jwt, userDetails.getUsername())) {
```
**Line 45**: Validates the JWT token (checks signature and expiration) against the user's username.

```java
UsernamePasswordAuthenticationToken authenticationToken = 
```
**Line 46**: Creates an authentication token.

```java
new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
```
**Line 47**: Instantiates the token with: user details, null credentials (not needed for JWT), and user's authorities (roles).

```java
authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
```
**Line 48**: Sets additional authentication details (IP address, session ID) from the request.

```java
SecurityContextHolder.getContext().setAuthentication(authenticationToken);
```
**Line 49**: Sets the authentication in the security context. This makes the user authenticated for the rest of the request processing.

```java
}
```
**Line 50**: Closes the validation if block.

```java
}
```
**Line 51**: Closes the authentication if block.

```java
filterChain.doFilter(request, response);
```
**Line 53**: Continues the filter chain. Passes request and response to the next filter in the chain.

```java
}
```
**Line 54**: Closes the doFilterInternal method.

```java
}
```
**Line 55**: Closes the JwtAuthenticationFilter class.

---

## 3. JwtService.java

```java
package com.example.spring_security_day1.service;
```
**Line 1**: Package declaration.

```java
import io.jsonwebtoken.Claims;
```
**Line 3**: Imports Claims class from JJWT library for JWT claims.

```java
import io.jsonwebtoken.Jwts;
```
**Line 4**: Imports Jwts class for building and parsing JWTs.

```java
import io.jsonwebtoken.SignatureAlgorithm;
```
**Line 5**: Imports signature algorithm enum (HS256, RS256, etc.).

```java
import io.jsonwebtoken.security.Keys;
```
**Line 6**: Imports Keys class for generating signing keys.

```java
import org.springframework.beans.factory.annotation.Value;
```
**Line 7**: Enables @Value annotation for injecting properties from configuration files.

```java
import org.springframework.security.core.userdetails.UserDetails;
```
**Line 8**: Imports UserDetails interface.

```java
import org.springframework.stereotype.Component;
```
**Line 9**: Marks this class as a Spring component.

```java
import java.security.Key;
```
**Line 11**: Imports Key interface for cryptographic keys.

```java
import java.util.Date;
```
**Line 12**: Imports Date class for handling dates.

```java
import java.util.HashMap;
```
**Line 13**: Imports HashMap for storing claims.

```java
import java.util.Map;
```
**Line 14**: Imports Map interface.

```java
@Component
```
**Line 16**: Registers this class as a Spring bean.

```java
public class JwtService{
```
**Line 17**: Class declaration for JWT service.

```java
@Value("${security.jwt.secret-key}")
```
**Line 19**: Injects the secret-key value from application.yaml.

```java
private String secretKey;
```
**Line 20**: Field to store the JWT secret key.

```java
@Value("${security.jwt.expiration-time}")
```
**Line 22**: Injects the expiration-time value from application.yaml.

```java
private long jwtExpiration;
```
**Line 23**: Field to store JWT expiration time in milliseconds.

```java
private Key getSigningKey() {
```
**Line 25**: Private method to generate the signing key from the secret string.

```java
return Keys.hmacShaKeyFor(secretKey.getBytes());
```
**Line 26**: Converts the secret key string to bytes and creates an HMAC-SHA key for signing JWTs.

```java
}
```
**Line 27**: Closes getSigningKey method.

```java
public String generateToken(UserDetails userDetails) {
```
**Line 29**: Public method to generate a JWT token for a user.

```java
Map<String, Object> claims = new HashMap<>();
```
**Line 30**: Creates an empty map for custom claims (can be extended with additional data).

```java
return createToken(claims, userDetails.getUsername());
```
**Line 31**: Calls createToken method with empty claims and user's username (email) as subject.

```java
}
```
**Line 32**: Closes generateToken method.

```java
private String createToken(Map<String, Object> claims, String subject) {
```
**Line 34**: Private method to actually build and sign the JWT token.

```java
Date now = new Date();
```
**Line 35**: Gets current date/time for token issuance.

```java
Date expiryDate = new Date(now.getTime() + jwtExpiration);
```
**Line 36**: Calculates expiration date by adding jwtExpiration milliseconds to current time.

```java
return Jwts.builder()
```
**Line 38**: Starts building the JWT token.

```java
.setClaims(claims)
```
**Line 39**: Sets custom claims in the token.

```java
.setSubject(subject)
```
**Line 40**: Sets the subject (user's email) in the token.

```java
.setIssuedAt(now)
```
**Line 41**: Sets the issuance time.

```java
.setExpiration(expiryDate)
```
**Line 42**: Sets the expiration time.

```java
.signWith(getSigningKey(), SignatureAlgorithm.HS256)
```
**Line 43**: Signs the token with our secret key using HMAC-SHA256 algorithm.

```java
.compact();
```
**Line 44**: Builds and returns the compact JWT string.

```java
}
```
**Line 45**: Closes createToken method.

```java
public String extractEmail(String token) {
```
**Line 47**: Public method to extract email (subject) from a JWT token.

```java
return extractClaim(token, Claims::getSubject);
```
**Line 48**: Uses extractClaim method with a function reference to get the subject (email).

```java
}
```
**Line 49**: Closes extractEmail method.

```java
public Date extractExpiration(String token) {
```
**Line 51**: Public method to extract expiration date from a JWT token.

```java
return extractClaim(token, Claims::getExpiration);
```
**Line 52**: Uses extractClaim method with a function reference to get the expiration date.

```java
}
```
**Line 53**: Closes extractExpiration method.

```java
public <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
```
**Line 55**: Generic method to extract any claim from the token. Accepts a function that extracts specific claim data.

```java
final Claims claims = extractAllClaims(token);
```
**Line 56**: Parses the token and extracts all claims.

```java
return claimsResolver.apply(claims);
```
**Line 57**: Applies the provided function to extract the specific claim value.

```java
}
```
**Line 58**: Closes extractClaim method.

```java
private Claims extractAllClaims(String token) {
```
**Line 60**: Private method to parse and extract all claims from the token.

```java
return Jwts.parser()
```
**Line 61**: Creates a JWT parser.

```java
.setSigningKey(getSigningKey())
```
**Line 62**: Sets the signing key for verification.

```java
.build()
```
**Line 63**: Builds the parser.

```java
.parseSignedClaims(token)
```
**Line 64**: Parses the signed claims from the token (verifies signature).

```java
.getPayload();
```
**Line 65**: Returns the claims payload.

```java
}
```
**Line 66**: Closes extractAllClaims method.

```java
public Boolean isTokenExpired(String token) {
```
**Line 68**: Public method to check if a token is expired.

```java
return extractExpiration(token).before(new Date());
```
**Line 69**: Returns true if expiration date is before current date (token is expired).

```java
}
```
**Line 70**: Closes isTokenExpired method.

```java
public Boolean validateToken(String token, String email) {
```
**Line 72**: Public method to validate a token against a user's email.

```java
final String extractedEmail = extractEmail(token);
```
**Line 73**: Extracts email from the token.

```java
return (extractedEmail.equals(email) && !isTokenExpired(token));
```
**Line 74**: Returns true if extracted email matches provided email AND token is not expired.

```java
}
```
**Line 75**: Closes validateToken method.

```java
}
```
**Line 76**: Closes JwtService class.

---

## 4. CustomUserDetailsService.java

```java
package com.example.spring_security_day1.service;
```
**Line 1**: Package declaration.

```java
import com.example.spring_security_day1.entity.Users;
```
**Line 3**: Imports Users entity.

```java
import com.example.spring_security_day1.repository.UserRepository;
```
**Line 4**: Imports UserRepository for database access.

```java
import org.springframework.beans.factory.annotation.Autowired;
```
**Line 5**: Enables dependency injection.

```java
import org.springframework.security.core.userdetails.UserDetails;
```
**Line 6**: Imports UserDetails interface.

```java
import org.springframework.security.core.userdetails.UserDetailsService;
```
**Line 7**: Imports UserDetailsService interface (Spring Security contract).

```java
import org.springframework.security.core.userdetails.UsernameNotFoundException;
```
**Line 8**: Imports exception for when user is not found.

```java
import org.springframework.stereotype.Service;
```
**Line 9**: Marks this class as a Spring service.

```java
@Service
```
**Line 11**: Registers this class as a Spring service bean.

```java
public class CustomUserDetailsService implements UserDetailsService {
```
**Line 12**: Class declaration implementing UserDetailsService. This is required by Spring Security for loading user data.

```java
@Autowired
```
**Line 14**: Injects UserRepository.

```java
private UserRepository userRepository;
```
**Line 15**: Field for database access.

```java
@Override
```
**Line 17**: Indicates this method implements the interface method.

```java
public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
```
**Line 18**: Method to load user by username (in our case, email). Spring Security calls this during authentication.

```java
Users user = userRepository.findByEmail(email);
```
**Line 19**: Queries the database for a user with the given email.

```java
if (user == null) {
```
**Line 20**: Checks if user was not found.

```java
throw new UsernameNotFoundException("User not found with email: " + email);
```
**Line 21**: Throws exception if user doesn't exist. Spring Security will handle this and return 401.

```java
}
```
**Line 22**: Closes the if block.

```java
return user;
```
**Line 23**: Returns the user object (which implements UserDetails). Spring Security will use this for authentication.

```java
}
```
**Line 24**: Closes loadUserByUsername method.

```java
}
```
**Line 25**: Closes CustomUserDetailsService class.

---

## 5. Users.java (Entity)

```java
package com.example.spring_security_day1.entity;
```
**Line 1**: Package declaration.

```java
import jakarta.persistence.*;
```
**Line 3**: Imports JPA annotations for database mapping.

```java
import org.springframework.security.core.GrantedAuthority;
```
**Line 4**: Imports GrantedAuthority interface for user authorities/roles.

```java
import org.springframework.security.core.authority.SimpleGrantedAuthority;
```
**Line 5**: Imports SimpleGrantedAuthority implementation.

```java
import org.springframework.security.core.userdetails.UserDetails;
```
**Line 6**: Imports UserDetails interface.

```java
import java.util.Collection;
```
**Line 8**: Imports Collection interface.

```java
import java.util.List;
```
**Line 9**: Imports List interface.

```java
import java.util.stream.Collectors;
```
**Line 10**: Imports Collectors for stream operations.

```java
@Entity
```
**Line 12**: Marks this class as a JPA entity (maps to database table).

```java
@Table(name = "users")
```
**Line 13**: Specifies the table name in the database.

```java
public class Users implements UserDetails {
```
**Line 14**: Class declaration implementing UserDetails. This allows the entity to be used directly by Spring Security.

```java
@Id
```
**Line 16**: Marks this field as the primary key.

```java
@GeneratedValue(strategy = GenerationType.IDENTITY)
```
**Line 17**: Configures auto-increment strategy for the primary key.

```java
private Long id;
```
**Line 18**: User ID field.

```java
private String name;
```
**Line 19**: User name field.

```java
@Column(unique = true, nullable = false)
```
**Line 20**: Configures email column as unique and not nullable.

```java
private String email;
```
**Line 21**: Email field (used as username).

```java
@Column(nullable = false)
```
**Line 22**: Configures password column as not nullable.

```java
private String password;
```
**Line 23**: Password field (will be BCrypt encrypted).

```java
@ManyToMany(fetch = FetchType.EAGER)
```
**Line 24**: Configures many-to-many relationship with roles. EAGER fetch means roles are loaded immediately with the user.

```java
@JoinTable(
```
**Line 25**: Specifies the join table for the many-to-many relationship.

```java
name = "user_roles",
```
**Line 26**: Name of the join table.

```java
joinColumns = @JoinColumn(name = "user_id"),
```
**Line 27**: Foreign key column in join table referencing users table.

```java
inverseJoinColumns = @JoinColumn(name = "role_id")
```
**Line 28**: Foreign key column in join table referencing roles table.

```java
)
```
**Line 29**: Closes @JoinTable annotation.

```java
private List<Role> roles;
```
**Line 30**: List of roles assigned to the user.

```java
public Long getId() {
```
**Line 32**: Getter for id.

```java
return id;
```
**Line 33**: Returns id.

```java
}
```
**Line 34**: Closes getId method.

```java
public void setId(Long id) {
```
**Line 35**: Setter for id.

```java
this.id = id;
```
**Line 36**: Sets id.

```java
}
```
**Line 37**: Closes setId method.

```java
public String getName() {
```
**Line 38**: Getter for name.

```java
return name;
```
**Line 39**: Returns name.

```java
}
```
**Line 40**: Closes getName method.

```java
public void setName(String name) {
```
**Line 41**: Setter for name.

```java
this.name = name;
```
**Line 42**: Sets name.

```java
}
```
**Line 43**: Closes setName method.

```java
public String getEmail() {
```
**Line 44**: Getter for email.

```java
return email;
```
**Line 45**: Returns email.

```java
}
```
**Line 46**: Closes getEmail method.

```java
public void setEmail(String email) {
```
**Line 47**: Setter for email.

```java
this.email = email;
```
**Line 48**: Sets email.

```java
}
```
**Line 49**: Closes setEmail method.

```java
public String getPassword() {
```
**Line 50**: Getter for password.

```java
return password;
```
**Line 51**: Returns password.

```java
}
```
**Line 52**: Closes getPassword method.

```java
public void setPassword(String password) {
```
**Line 53**: Setter for password.

```java
this.password = password;
```
**Line 54**: Sets password.

```java
}
```
**Line 55**: Closes setPassword method.

```java
public List<Role> getRoles() {
```
**Line 56**: Getter for roles.

```java
return roles;
```
**Line 57**: Returns roles.

```java
}
```
**Line 58**: Closes getRoles method.

```java
public void setRoles(List<Role> roles) {
```
**Line 59**: Setter for roles.

```java
this.roles = roles;
```
**Line 60**: Sets roles.

```java
}
```
**Line 61**: Closes setRoles method.

```java
@Override
```
**Line 62**: Indicates this method implements UserDetails interface.

```java
public Collection<? extends GrantedAuthority> getAuthorities() {
```
**Line 63**: Method to return user's authorities (roles). Spring Security uses this for authorization.

```java
return roles.stream()
```
**Line 64**: Creates a stream from the roles list.

```java
.map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
```
**Line 65**: Converts each Role to a SimpleGrantedAuthority with "ROLE_" prefix (Spring Security convention).

```java
.collect(Collectors.toList());
```
**Line 66**: Collects the stream into a List.

```java
}
```
**Line 67**: Closes getAuthorities method.

```java
@Override
```
**Line 68**: Indicates this method implements UserDetails interface.

```java
public String getUsername() {
```
**Line 69**: Method to return username. In our case, username is the email.

```java
return email;
```
**Line 70**: Returns email as username.

```java
}
```
**Line 71**: Closes getUsername method.

```java
@Override
```
**Line 72**: Indicates this method implements UserDetails interface.

```java
public boolean isAccountNonExpired() {
```
**Line 73**: Method to check if account is not expired.

```java
return true;
```
**Line 74**: Returns true (account never expires). Can be enhanced with actual logic.

```java
}
```
**Line 75**: Closes isAccountNonExpired method.

```java
@Override
```
**Line 76**: Indicates this method implements UserDetails interface.

```java
public boolean isAccountNonLocked() {
```
**Line 77**: Method to check if account is not locked.

```java
return true;
```
**Line 78**: Returns true (account never locked). Can be enhanced with actual logic.

```java
}
```
**Line 79**: Closes isAccountNonLocked method.

```java
@Override
```
**Line 80**: Indicates this method implements UserDetails interface.

```java
public boolean isCredentialsNonExpired() {
```
**Line 81**: Method to check if credentials (password) are not expired.

```java
return true;
```
**Line 82**: Returns true (credentials never expire). Can be enhanced with actual logic.

```java
}
```
**Line 83**: Closes isCredentialsNonExpired method.

```java
@Override
```
**Line 84**: Indicates this method implements UserDetails interface.

```java
public boolean isEnabled() {
```
**Line 85**: Method to check if account is enabled.

```java
return true;
```
**Line 86**: Returns true (account always enabled). Can be enhanced with actual logic.

```java
}
```
**Line 87**: Closes isEnabled method.

```java
}
```
**Line 88**: Closes Users class.

---

## 6. Role.java (Entity)

```java
package com.example.spring_security_day1.entity;
```
**Line 1**: Package declaration.

```java
import jakarta.persistence.*;
```
**Line 3**: Imports JPA annotations.

```java
@Entity
```
**Line 5**: Marks this class as a JPA entity.

```java
@Table(name = "roles")
```
**Line 6**: Specifies the table name.

```java
public class Role {
```
**Line 7**: Class declaration for Role entity.

```java
@Id
```
**Line 9**: Marks this field as primary key.

```java
@GeneratedValue(strategy = GenerationType.IDENTITY)
```
**Line 10**: Auto-increment strategy.

```java
private Long id;
```
**Line 11**: Role ID.

```java
@Column(unique = true, nullable = false)
```
**Line 12**: Configures role name as unique and not nullable.

```java
private String name;
```
**Line 13**: Role name (e.g., "USER", "ADMIN").

```java
public Long getId() {
```
**Line 15**: Getter for id.

```java
return id;
```
**Line 16**: Returns id.

```java
}
```
**Line 17**: Closes getId method.

```java
public void setId(Long id) {
```
**Line 18**: Setter for id.

```java
this.id = id;
```
**Line 19**: Sets id.

```java
}
```
**Line 20**: Closes setId method.

```java
public String getName() {
```
**Line 21**: Getter for name.

```java
return name;
```
**Line 22**: Returns name.

```java
}
```
**Line 23**: Closes getName method.

```java
public void setName(String name) {
```
**Line 24**: Setter for name.

```java
this.name = name;
```
**Line 25**: Sets name.

```java
}
```
**Line 26**: Closes setName method.

```java
}
```
**Line 27**: Closes Role class.

---

## 7. UserService.java

```java
package com.example.spring_security_day1.service;
```
**Line 1**: Package declaration.

```java
import com.example.spring_security_day1.entity.Role;
```
**Line 3**: Imports Role entity.

```java
import com.example.spring_security_day1.entity.Users;
```
**Line 4**: Imports Users entity.

```java
import com.example.spring_security_day1.repository.RoleRepository;
```
**Line 5**: Imports RoleRepository.

```java
import com.example.spring_security_day1.repository.UserRepository;
```
**Line 6**: Imports UserRepository.

```java
import org.springframework.beans.factory.annotation.Autowired;
```
**Line 7**: Enables dependency injection.

```java
import org.springframework.security.crypto.password.PasswordEncoder;
```
**Line 8**: Imports PasswordEncoder.

```java
import org.springframework.stereotype.Service;
```
**Line 9**: Marks this class as a Spring service.

```java
import org.springframework.transaction.annotation.Transactional;
```
**Line 10**: Enables transaction management.

```java
import java.util.List;
```
**Line 12**: Imports List interface.

```java
@Service
```
**Line 14**: Registers this class as a Spring service bean.

```java
public class UserService {
```
**Line 15**: Class declaration for user service.

```java
@Autowired
```
**Line 17**: Injects UserRepository.

```java
private UserRepository userRepository;
```
**Line 18**: Field for user database operations.

```java
@Autowired
```
**Line 20**: Injects RoleRepository.

```java
private RoleRepository roleRepository;
```
**Line 21**: Field for role database operations.

```java
@Autowired
```
**Line 23**: Injects PasswordEncoder.

```java
private PasswordEncoder passwordEncoder;
```
**Line 24**: Field for password encryption.

```java
@Transactional
```
**Line 26**: Ensures this method runs within a transaction. If anything fails, all changes are rolled back.

```java
public Users registerUser(String name, String email, String password, List<String> roleNames) {
```
**Line 27**: Method to register a new user with optional roles.

```java
if (userRepository.findByEmail(email) != null) {
```
**Line 28**: Checks if a user with this email already exists.

```java
throw new RuntimeException("User with email " + email + " already exists");
```
**Line 29**: Throws exception if user already exists (prevents duplicate registration).

```java
}
```
**Line 30**: Closes the if block.

```java
Users user = new Users();
```
**Line 31**: Creates a new Users entity.

```java
user.setName(name);
```
**Line 32**: Sets the user's name.

```java
user.setEmail(email);
```
**Line 33**: Sets the user's email.

```java
user.setPassword(passwordEncoder.encode(password));
```
**Line 34**: Encrypts the password using BCrypt and sets it.

```java
if (roleNames != null && !roleNames.isEmpty()) {
```
**Line 35**: Checks if roles were provided.

```java
List<Role> roles = roleNames.stream()
```
**Line 36**: Creates a stream from role names.

```java
.map(roleName -> {
```
**Line 37**: Maps each role name to a Role entity.

```java
Role role = roleRepository.findByName(roleName);
```
**Line 38**: Looks for existing role in database.

```java
if (role == null) {
```
**Line 39**: Checks if role doesn't exist.

```java
role = new Role();
```
**Line 40**: Creates new Role entity.

```java
role.setName(roleName);
```
**Line 41**: Sets role name.

```java
role = roleRepository.save(role);
```
**Line 42**: Saves the new role to database.

```java
}
```
**Line 43**: Closes the if block.

```java
return role;
```
**Line 44**: Returns the role.

```java
}
```
**Line 45**: Closes the map function.

```java
.toList();
```
**Line 46**: Collects to a List.

```java
user.setRoles(roles);
```
**Line 47**: Assigns the roles to the user.

```java
} else {
```
**Line 48**: Else block (no roles provided).

```java
Role defaultRole = roleRepository.findByName("USER");
```
**Line 49**: Looks for default USER role.

```java
if (defaultRole == null) {
```
**Line 50**: Checks if USER role doesn't exist.

```java
defaultRole = new Role();
```
**Line 51**: Creates new Role entity.

```java
defaultRole.setName("USER");
```
**Line 52**: Sets role name to "USER".

```java
defaultRole = roleRepository.save(defaultRole);
```
**Line 53**: Saves the USER role to database.

```java
}
```
**Line 54**: Closes the if block.

```java
user.setRoles(List.of(defaultRole));
```
**Line 55**: Assigns default USER role to the user.

```java
}
```
**Line 56**: Closes the else block.

```java
return userRepository.save(user);
```
**Line 57**: Saves the user to database and returns it.

```java
}
```
**Line 58**: Closes registerUser method.

```java
}
```
**Line 59**: Closes UserService class.

---

## 8. AuthController.java

```java
package com.example.spring_security_day1.controller;
```
**Line 1**: Package declaration.

```java
import com.example.spring_security_day1.service.CustomUserDetailsService;
```
**Line 3**: Imports CustomUserDetailsService.

```java
import com.example.spring_security_day1.service.JwtService;
```
**Line 4**: Imports JwtService.

```java
import org.springframework.beans.factory.annotation.Autowired;
```
**Line 5**: Enables dependency injection.

```java
import org.springframework.security.authentication.AuthenticationManager;
```
**Line 6**: Imports AuthenticationManager.

```java
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
```
**Line 7**: Imports authentication token class.

```java
import org.springframework.security.core.Authentication;
```
**Line 8**: Imports Authentication interface.

```java
import org.springframework.security.core.userdetails.UserDetails;
```
**Line 9**: Imports UserDetails interface.

```java
import org.springframework.web.bind.annotation.*;
```
**Line 10**: Imports web MVC annotations (@RestController, @RequestMapping, @PostMapping, etc.).

```java
import java.util.HashMap;
```
**Line 12**: Imports HashMap.

```java
import java.util.Map;
```
**Line 13**: Imports Map interface.

```java
@RestController
```
**Line 15**: Marks this class as a REST controller (automatically serializes responses to JSON).

```java
@RequestMapping("/auth")
```
**Line 16**: Base URL mapping for all endpoints in this controller (/auth).

```java
public class AuthController {
```
**Line 17**: Class declaration for authentication controller.

```java
@Autowired
```
**Line 19**: Injects JwtService.

```java
private JwtService jwtService;
```
**Line 20**: Field for JWT operations.

```java
@Autowired
```
**Line 22**: Injects AuthenticationManager.

```java
private AuthenticationManager authenticationManager;
```
**Line 23**: Field for authentication.

```java
@Autowired
```
**Line 25**: Injects CustomUserDetailsService.

```java
private CustomUserDetailsService customUserDetailsService;
```
**Line 26**: Field for loading user data.

```java
@PostMapping("/login")
```
**Line 28**: Maps POST requests to /auth/login to this method.

```java
public Map<String, String> login(@RequestParam String email, @RequestParam String password) {
```
**Line 29**: Login method accepting email and password as request parameters. Returns a Map with token and email.

```java
Authentication authentication = authenticationManager.authenticate(
```
**Line 30**: Authenticates the user using AuthenticationManager.

```java
new UsernamePasswordAuthenticationToken(email, password)
```
**Line 31**: Creates authentication token with email and password.

```java
);
```
**Line 32**: Closes the authenticate method call.

```java
UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
```
**Line 34**: Loads user details from database using email.

```java
String token = jwtService.generateToken(userDetails);
```
**Line 35**: Generates JWT token for the user.

```java
Map<String, String> response = new HashMap<>();
```
**Line 37**: Creates a HashMap for the response.

```java
response.put("token", token);
```
**Line 38**: Adds the JWT token to the response.

```java
response.put("email", email);
```
**Line 39**: Adds the email to the response.

```java
return response;
```
**Line 40**: Returns the response map (will be serialized to JSON).

```java
}
```
**Line 41**: Closes login method.

```java
}
```
**Line 42**: Closes AuthController class.

---

## 9. UserController.java

```java
package com.example.spring_security_day1.controller;
```
**Line 1**: Package declaration.

```java
import com.example.spring_security_day1.entity.Users;
```
**Line 3**: Imports Users entity.

```java
import com.example.spring_security_day1.service.JwtService;
```
**Line 4**: Imports JwtService.

```java
import com.example.spring_security_day1.service.UserService;
```
**Line 5**: Imports UserService.

```java
import org.springframework.beans.factory.annotation.Autowired;
```
**Line 6**: Enables dependency injection.

```java
import org.springframework.security.authentication.AuthenticationManager;
```
**Line 7**: Imports AuthenticationManager.

```java
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
```
**Line 8**: Imports authentication token class.

```java
import org.springframework.security.core.Authentication;
```
**Line 9**: Imports Authentication interface.

```java
import org.springframework.security.core.userdetails.User;
```
**Line 10**: Imports User class for creating UserDetails objects.

```java
import org.springframework.security.core.userdetails.UserDetails;
```
**Line 11**: Imports UserDetails interface.

```java
import org.springframework.web.bind.annotation.*;
```
**Line 12**: Imports web MVC annotations.

```java
import java.util.HashMap;
```
**Line 14**: Imports HashMap.

```java
import java.util.List;
```
**Line 15**: Imports List interface.

```java
import java.util.Map;
```
**Line 16**: Imports Map interface.

```java
@RestController
```
**Line 18**: Marks this class as a REST controller.

```java
@RequestMapping("/api")
```
**Line 19**: Base URL mapping (/api).

```java
public class UserController {
```
**Line 20**: Class declaration for user controller.

```java
@Autowired
```
**Line 22**: Injects UserService.

```java
private UserService userService;
```
**Line 23**: Field for user operations.

```java
@Autowired
```
**Line 25**: Injects JwtService.

```java
private JwtService jwtService;
```
**Line 26**: Field for JWT operations.

```java
@Autowired
```
**Line 28**: Injects AuthenticationManager.

```java
private AuthenticationManager authenticationManager;
```
**Line 29**: Field for authentication.

```java
@GetMapping("/hello")
```
**Line 31**: Maps GET requests to /api/hello.

```java
public String hello() {
```
**Line 32**: Method that returns a string.

```java
return "Hello world!!";
```
**Line 33**: Returns greeting message.

```java
}
```
**Line 34**: Closes hello method.

```java
@PostMapping("/register")
```
**Line 36**: Maps POST requests to /api/register.

```java
public Users registerUser(@RequestParam String name, @RequestParam String email, @RequestParam String password, @RequestParam(required = false) List<String> roles) {
```
**Line 37**: Registration method accepting name, email, password, and optional roles. Returns the created user.

```java
return userService.registerUser(name, email, password, roles);
```
**Line 38**: Delegates to UserService to register the user.

```java
}
```
**Line 39**: Closes registerUser method.

```java
@PostMapping("/login")
```
**Line 41**: Maps POST requests to /api/login (alternative login endpoint).

```java
public Map<String, String> login(@RequestParam String email, @RequestParam String password) {
```
**Line 42**: Login method accepting email and password.

```java
Authentication authentication = authenticationManager.authenticate(
```
**Line 43**: Authenticates the user.

```java
new UsernamePasswordAuthenticationToken(email, password)
```
**Line 44**: Creates authentication token.

```java
);
```
**Line 45**: Closes authenticate call.

```java
UserDetails userDetails = User.withUsername(email)
```
**Line 47**: Creates a UserDetails object using User builder.

```java
.password(password)
```
**Line 48**: Sets password.

```java
.roles("USER")
```
**Line 49**: Sets role to USER (hardcoded for this endpoint).

```java
.build();
```
**Line 50**: Builds the UserDetails object.

```java
String token = jwtService.generateToken(userDetails);
```
**Line 51**: Generates JWT token.

```java
Map<String, String> response = new HashMap<>();
```
**Line 52**: Creates response map.

```java
response.put("token", token);
```
**Line 53**: Adds token to response.

```java
response.put("email", email);
```
**Line 54**: Adds email to response.

```java
return response;
```
**Line 55**: Returns response.

```java
}
```
**Line 56**: Closes login method.

```java
@GetMapping("/home")
```
**Line 58**: Maps GET requests to /api/home (protected endpoint).

```java
public String home() {
```
**Line 59**: Method returning string.

```java
return "Welcome to the home page!";
```
**Line 60**: Returns welcome message.

```java
}
```
**Line 61**: Closes home method.

```java
@GetMapping("/user/dashboard")
```
**Line 63**: Maps GET requests to /api/user/dashboard (requires USER or ADMIN role).

```java
public String userDashboard() {
```
**Line 64**: Method returning string.

```java
return "Welcome to the user dashboard!";
```
**Line 65**: Returns user dashboard message.

```java
}
```
**Line 66**: Closes userDashboard method.

```java
@GetMapping("/admin/dashboard")
```
**Line 68**: Maps GET requests to /api/admin/dashboard (requires ADMIN role).

```java
public String adminDashboard() {
```
**Line 69**: Method returning string.

```java
return "Welcome to the admin dashboard!";
```
**Line 70**: Returns admin dashboard message.

```java
}
```
**Line 71**: Closes adminDashboard method.

```java
}
```
**Line 72**: Closes UserController class.

---

## 10. application.yaml

```yaml
spring:
```
**Line 1**: Spring configuration root.

```yaml
application:
```
**Line 2**: Application-specific configuration.

```yaml
name: spring-security-day1
```
**Line 3**: Application name.

```yaml
datasource:
```
**Line 4**: Database configuration.

```yaml
url: jdbc:postgresql://localhost:5432/security_db
```
**Line 5**: JDBC URL for PostgreSQL database.

```yaml
username: postgres
```
**Line 6**: Database username.

```yaml
password: root
```
**Line 7**: Database password.

```yaml
driver-class-name: org.postgresql.Driver
```
**Line 8**: PostgreSQL JDBC driver class.

```yaml
jpa:
```
**Line 9**: JPA (Hibernate) configuration.

```yaml
hibernate:
```
**Line 10**: Hibernate-specific configuration.

```yaml
ddl-auto: update
```
**Line 11**: Automatically updates database schema based on entity classes (creates/updates tables).

```yaml
show-sql: true
```
**Line 12**: Logs SQL statements to console (useful for debugging).

```yaml
properties:
```
**Line 13**: Additional Hibernate properties.

```yaml
hibernate:
```
**Line 14**: Hibernate properties.

```yaml
dialect: org.hibernate.dialect.PostgreSQLDialect
```
**Line 15**: Specifies PostgreSQL dialect for Hibernate.

```yaml
security:
```
**Line 17**: Custom security configuration.

```yaml
jwt:
```
**Line 18**: JWT-specific configuration.

```yaml
secret-key: mySecretKeyForJWTTokenGenerationAndValidation123456789
```
**Line 19**: Secret key for signing JWT tokens (should be kept secure in production).

```yaml
expiration-time: 86400000
```
**Line 20**: Token expiration time in milliseconds (86400000 = 24 hours).

---

## Summary

This document provides a comprehensive line-by-line explanation of all key components in the Spring Security JWT application. Each line is explained in the context of its purpose within the authentication and authorization flow.

### Key Takeaways:

1. **SecurityConfig** - Central configuration for security rules, filter chain, and authentication providers
2. **JwtAuthenticationFilter** - Intercepts requests to validate JWT tokens
3. **JwtService** - Handles token generation, validation, and claims extraction
4. **CustomUserDetailsService** - Loads user data from database for authentication
5. **Users Entity** - Represents user and implements UserDetails for Spring Security
6. **Role Entity** - Represents user roles for authorization
7. **UserService** - Business logic for user registration with role assignment
8. **AuthController** - Handles login endpoint and token generation
9. **UserController** - Handles user management and protected endpoints
10. **application.yaml** - Configuration for database and JWT settings
