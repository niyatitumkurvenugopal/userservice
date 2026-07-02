# OAuth2 & JWT Testing Guide for Postman

## 🎯 What You Have Set Up

Your application has:
1. **OAuth2 Authorization Server** on port 8181
2. **JWT Token-based authentication** 
3. **User Management** (Signup, Login, Logout, Validate Token)
4. **Role-based Authorization** (Roles model already exists)
5. **Database Integration** (MySQL with Hibernate)

---

## 📋 Step 1: Database Setup - Add Initial Roles

Before testing, you need to add roles to the database. Open MySQL and run:

```sql
-- Create roles
INSERT INTO role (id, name, created_at, deleted) VALUES 
(UUID(), 'ADMIN', NOW(), FALSE),
(UUID(), 'USER', NOW(), FALSE),
(UUID(), 'MENTOR', NOW(), FALSE),
(UUID(), 'STUDENT', NOW(), FALSE);

-- Verify roles were created
SELECT * FROM role;
```

**Note**: Copy the UUID values of these roles - you'll need them later!

---

## 🔐 Step 2: Test 1 - User Signup (Without Roles)

### Request:
- **Method**: POST
- **URL**: `http://localhost:8181/users/signup`
- **Headers**: 
  - `Content-Type: application/json`

### Body (JSON):
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
```

### Expected Response (200 OK):
```json
{
  "id": "some-uuid",
  "name": "John Doe",
  "email": "john@example.com",
  "emailVerified": false
}
```

---

## 🔑 Step 3: Test 2 - User Login & Get JWT Token

### Request:
- **Method**: POST
- **URL**: `http://localhost:8181/users/login`
- **Headers**: 
  - `Content-Type: application/json`

### Body (JSON):
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

### Expected Response (200 OK):
```json
{
  "id": "some-uuid",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "BEARER"
}
```

**⚠️ IMPORTANT**: Copy the `token` value - you'll use it for the next test!

---

## ✅ Step 4: Test 3 - Validate Token

### Request:
- **Method**: POST
- **URL**: `http://localhost:8181/users/validate/YOUR_TOKEN_HERE`
  - Replace `YOUR_TOKEN_HERE` with the token from Step 3

### Expected Response (200 OK):
```json
{
  "id": "some-uuid",
  "name": "John Doe",
  "email": "john@example.com",
  "emailVerified": false
}
```

---

## 🚪 Step 5: Test 4 - User Logout

### Request:
- **Method**: POST
- **URL**: `http://localhost:8181/users/logout`
- **Headers**: 
  - `Content-Type: application/json`

### Body (JSON):
```json
{
  "token": "YOUR_TOKEN_HERE"
}
```

### Expected Response (200 OK):
```
(No body, just 200 status)
```

---

## 👤 Step 6: Add Roles to User (Database)

Once a user is created, assign roles via database:

```sql
-- First, get the user ID and role IDs
SELECT id FROM user WHERE email = 'john@example.com';
SELECT id FROM role WHERE name = 'USER';

-- Link user to role (replace UUIDs)
INSERT INTO user_role (user_id, role_id) VALUES 
('USER_UUID_HERE', 'ROLE_UUID_HERE');

-- Verify user has role
SELECT u.email, r.name FROM user u
JOIN user_role ur ON u.id = ur.user_id
JOIN role r ON ur.role_id = r.id
WHERE u.email = 'john@example.com';
```

---

## 🔐 Step 7: OAuth2 Authorization Endpoint (Advanced)

### Request:
- **Method**: GET
- **URL**: 
```
http://localhost:8181/oauth2/authorize?
  client_id=CLIENT_ID&
  response_type=code&
  scope=openid%20profile&
  redirect_uri=http://localhost:3000/callback
```

**Note**: You need to have a registered OAuth2 client first (see Step 9)

### Expected Response:
Redirects to login page, then to your redirect_uri with an authorization code

---

## 📝 Step 8: Register an OAuth2 Client (Database)

Before testing OAuth2 endpoints, register a client:

```sql
-- Insert OAuth2 Client
INSERT INTO client (
  id,
  client_id,
  client_secret,
  client_name,
  client_authentication_methods,
  authorization_grant_types,
  redirect_uris,
  post_logout_redirect_uris,
  scopes,
  require_authorization_consent,
  client_settings,
  token_settings,
  created_at,
  deleted
) VALUES (
  UUID(),
  'postman-client',
  '{noop}secret123',  -- {noop} means no password encoding for testing
  'Postman Client',
  'client_secret_basic',
  'authorization_code,refresh_token',
  'http://localhost:3000/callback,https://oauth.pstmn.io/v1/callback',
  'http://localhost:3000/logout',
  'openid,profile,email',
  TRUE,
  '{}',
  '{}',
  NOW(),
  FALSE
);

-- Verify client was created
SELECT client_id, client_name FROM client;
```

---

## 🎫 Step 9: OAuth2 Token Endpoint (Advanced)

### Request:
- **Method**: POST
- **URL**: `http://localhost:8181/oauth2/token`
- **Auth**: Basic Auth
  - Username: `postman-client`
  - Password: `secret123`
- **Headers**: 
  - `Content-Type: application/x-www-form-urlencoded`

### Body (form-data):
```
grant_type=authorization_code
code=AUTHORIZATION_CODE_FROM_STEP_7
redirect_uri=https://oauth.pstmn.io/v1/callback
```

### Expected Response (200 OK):
```json
{
  "access_token": "eyJ...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "scope": "openid profile email",
  "id_token": "eyJ..."
}
```

---

## 🛣️ Step 10: Check OpenID Configuration

### Request:
- **Method**: GET
- **URL**: `http://localhost:8181/.well-known/openid-configuration`

### Expected Response (200 OK):
```json
{
  "issuer": "http://localhost:8181",
  "authorization_endpoint": "http://localhost:8181/oauth2/authorize",
  "token_endpoint": "http://localhost:8181/oauth2/token",
  "token_endpoint_auth_methods_supported": [...],
  "jwks_uri": "http://localhost:8181/oauth2/jwks",
  ...
}
```

---

## 🔄 Working with Roles - Complete Flow

### 1. Create a Signup Request with Roles
**To be implemented in your UserController** (see code below)

### 2. Modify Signup DTO to include roles:

```java
// In SignupRequestDto.java
private String name;
private String email;
private String password;
private List<String> roleNames; // Add this
```

### 3. Modify signup service to assign roles:

```java
// In UserService.signUp()
User user = new User();
user.setName(name);
user.setEmail(email);
user.setHashPassword(encoder.encode(password));

// Assign roles
List<Role> roles = roleRepository.findByNameIn(roleNames);
user.setRole(roles);

return userRepository.save(user);
```

### 4. Roles will be included in JWT token claims (already configured in SecurityConfig.java)

---

## 📊 Architecture Overview

```
┌─────────────────┐
│    Postman      │
└────────┬────────┘
         │
    ┌────▼──────────────────┐
    │   Spring Boot App     │
    │   (Port 8181)         │
    │                       │
    ├─ /users/signup       │
    ├─ /users/login        │
    ├─ /users/logout       │
    ├─ /users/validate     │
    ├─ /oauth2/authorize   │
    ├─ /oauth2/token       │
    └────────┬─────────────┘
             │
    ┌────────▼──────────────┐
    │    MySQL Database     │
    │                       │
    ├─ user table          │
    ├─ role table          │
    ├─ user_role (junction)│
    ├─ client table        │
    └───────────────────────┘
```

---

## 🎯 Quick Postman Checklist

- [ ] Start MySQL (make sure userservice database exists)
- [ ] Start Spring Boot app: `./mvnw spring-boot:run`
- [ ] Add roles to database (Step 1)
- [ ] Test Signup (Step 2)
- [ ] Test Login & get token (Step 3)
- [ ] Test Validate Token (Step 4)
- [ ] Test Logout (Step 5)
- [ ] Register OAuth2 Client (Step 8)
- [ ] Test OAuth2 endpoints (Steps 9-10)

---

## 🆘 Common Issues & Solutions

### Issue: "Invalid credentials" on login
**Solution**: 
1. Verify user exists: `SELECT * FROM user WHERE email = 'your-email';`
2. Check password is correct (plain text in DB for now)
3. Make sure you're using exact email/password from signup

### Issue: "Token not found" on validate
**Solution**: 
1. Use the exact token from login response
2. Token shouldn't have extra spaces
3. Make sure token was issued recently (tokens can expire)

### Issue: Port 8181 already in use
**Solution**: 
```bash
# Kill process using port 8181
lsof -i :8181
kill -9 PID_HERE

# Or change port in application.properties
server.port=8182
```

### Issue: OAuth2 client not found
**Solution**:
1. Register client in database (Step 8)
2. Use exact `client_id` and `client_secret` from database
3. Ensure `{noop}` prefix for plain text passwords

---

## 📚 Next Steps (Optional Enhancements)

1. **Create API endpoint to manage roles** (POST /roles, etc.)
2. **Add role-based authorization** (@PreAuthorize, @Secured annotations)
3. **Implement email verification** (send email links)
4. **Add refresh token endpoint** (token renewal)
5. **Add user profile updates** (PATCH /users/{id})
6. **Create admin endpoints** (user management dashboard)

---

## ✨ You're All Set!

Your OAuth2 + JWT setup is complete. Follow the steps above to test everything in Postman. Good luck! 🚀

