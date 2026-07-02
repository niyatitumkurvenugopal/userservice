# 🔐 Complete Guide - OAuth2 Headers & Authentication in Postman

## 📚 Table of Contents
1. Bearer Token (JWT) in Headers
2. Basic Auth for OAuth2 Clients
3. Different OAuth2 Flows
4. Common Header Configurations

---

## 1️⃣ Using Bearer Token (JWT) in Headers

### What is it?
After login, you get a JWT token. Use it in the `Authorization` header as a Bearer token.

### How to Add in Postman:

**Option A: Add Manually in Headers Tab**
1. Click **Headers** tab
2. Add new header:
   - **Key**: `Authorization`
   - **Value**: `Bearer YOUR_TOKEN_HERE`

Example:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiY2xhaW0iOiJ2YWx1ZSJ9.signature...
```

---

**Option B: Use Authorization Tab (Recommended)**

1. Click the **Authorization** tab (next to Headers)
2. Select `Bearer Token` from the dropdown
3. Paste your token in the **Token** field

![Postman Bearer Token Setup]
```
Type: Bearer Token
Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Advantage**: Postman automatically adds `Authorization: Bearer <token>` to every request

---

## 2️⃣ Basic Auth for OAuth2 Client Authentication

### When to Use?
When getting a token from OAuth2 endpoints, you need to authenticate your client (postman-client).

### How to Add in Postman:

**Step 1: Click Authorization Tab**
1. Select `Basic Auth` from dropdown

**Step 2: Enter Credentials**
```
Username: postman-client
Password: secret123
```

**Postman will automatically:**
- Encode credentials to Base64
- Add header: `Authorization: Basic cG9zdG1hbi1jbGllbnQ6c2VjcmV0MTIz`

---

## 📋 Real-World Examples

### Example 1: Using JWT Token for API Call

**Scenario**: After login, use the token to call validate endpoint

**Setup:**
1. **Method**: POST
2. **URL**: `http://localhost:8181/users/validate/TOKEN_VALUE_HERE`
3. **Authorization Tab**:
   - Type: `Bearer Token`
   - Token: `<paste token from login response>`
4. **Headers Tab**: (Already handled by Authorization tab)
   ```
   Content-Type: application/json
   ```

**Result**: Postman sends:
```
POST /users/validate/... HTTP/1.1
Authorization: Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...
Content-Type: application/json
```

---

### Example 2: Login to Get JWT Token

**Setup:**
1. **Method**: POST
2. **URL**: `http://localhost:8181/users/login`
3. **Authorization Tab**: `(Inherit from parent)` or `No Auth`
4. **Headers Tab**:
   ```
   Content-Type: application/json
   ```
5. **Body (Raw JSON)**:
   ```json
   {
     "email": "john@example.com",
     "password": "password123"
   }
   ```

**Response** (Save the token!):
```json
{
  "id": "uuid-here",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "BEARER"
}
```

---

### Example 3: OAuth2 Token Endpoint (Client Credentials)

**Scenario**: Get OAuth2 access token using client credentials

**Setup:**
1. **Method**: POST
2. **URL**: `http://localhost:8181/oauth2/token`
3. **Authorization Tab**:
   - Type: `Basic Auth`
   - Username: `postman-client`
   - Password: `secret123`
4. **Headers Tab**:
   ```
   Content-Type: application/x-www-form-urlencoded
   ```
5. **Body (form-data)**:
   ```
   grant_type=client_credentials
   scope=openid profile email
   ```

**Result**: Postman adds header:
```
Authorization: Basic cG9zdG1hbi1jbGllbnQ6c2VjcmV0MTIz
```

---

### Example 4: OAuth2 Authorization Code Flow

**Step 1: Get Authorization Code**
1. **Method**: GET
2. **URL**: 
```
http://localhost:8181/oauth2/authorize?
  client_id=postman-client&
  response_type=code&
  scope=openid%20profile&
  redirect_uri=https://oauth.pstmn.io/v1/callback
```
3. **Authorization Tab**: `No Auth`
4. **No Headers needed**

**Result**: Redirects to login, then back to `https://oauth.pstmn.io/v1/callback?code=AUTH_CODE_HERE`

---

**Step 2: Exchange Code for Token**
1. **Method**: POST
2. **URL**: `http://localhost:8181/oauth2/token`
3. **Authorization Tab**:
   - Type: `Basic Auth`
   - Username: `postman-client`
   - Password: `secret123`
4. **Headers Tab**:
   ```
   Content-Type: application/x-www-form-urlencoded
   ```
5. **Body (form-data)**:
   ```
   grant_type=authorization_code
   code=AUTH_CODE_FROM_STEP_1
   redirect_uri=https://oauth.pstmn.io/v1/callback
   ```

**Response**:
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiJ9...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "scope": "openid profile email",
  "id_token": "eyJhbGciOiJSUzI1NiJ9..."
}
```

---

## 🎯 Complete Header Reference

### For JWT Token Validation
```
POST /users/validate/token HTTP/1.1
Host: localhost:8181
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json
```

### For Login (Get Token)
```
POST /users/login HTTP/1.1
Host: localhost:8181
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}
```

### For OAuth2 Token Endpoint
```
POST /oauth2/token HTTP/1.1
Host: localhost:8181
Authorization: Basic cG9zdG1hbi1jbGllbnQ6c2VjcmV0MTIz
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&code=AUTH_CODE&redirect_uri=https://oauth.pstmn.io/v1/callback
```

### For Signup (Add Roles)
```
POST /users/signup HTTP/1.1
Host: localhost:8181
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "roleNames": ["USER", "STUDENT"]
}
```

---

## 🔄 Step-by-Step Postman Collection Setup

### Request 1: Signup
```
Method: POST
URL: http://localhost:8181/users/signup
Auth: No Auth
Headers: Content-Type: application/json
Body:
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "test123",
  "roleNames": ["USER"]
}
```

### Request 2: Login (Get Token)
```
Method: POST
URL: http://localhost:8181/users/login
Auth: No Auth
Headers: Content-Type: application/json
Body:
{
  "email": "test@example.com",
  "password": "test123"
}
```

**⚠️ Save the token from response!**

### Request 3: Validate Token
```
Method: POST
URL: http://localhost:8181/users/validate/TOKEN_FROM_LOGIN
Auth: Bearer Token → Paste token here
Headers: Content-Type: application/json
Body: (empty)
```

### Request 4: Logout
```
Method: POST
URL: http://localhost:8181/users/logout
Auth: No Auth
Headers: Content-Type: application/json
Body:
{
  "token": "TOKEN_FROM_LOGIN"
}
```

---

## 💡 Postman Pro Tips

### Tip 1: Save Token as Variable
After login, instead of copying token manually:

1. Go to **Tests** tab in login request
2. Add this script:
```javascript
var jsonData = pm.response.json();
pm.environment.set("jwt_token", jsonData.token);
```

3. Then use `{{jwt_token}}` in other requests
4. Postman auto-updates it after each login

### Tip 2: Inherit Auth from Parent
In a Postman Collection:
1. Set auth at Collection level (Bearer Token)
2. All requests inherit it automatically
3. Override per-request if needed

### Tip 3: Pre-request Scripts
Before each request, validate you have a token:
```javascript
var token = pm.environment.get("jwt_token");
if (!token) {
    console.error("No JWT token found! Run login first.");
}
```

### Tip 4: Headers Pre-fill
Use Pre-request script to auto-add headers:
```javascript
pm.request.headers.add({
    key: "X-Custom-Header",
    value: "my-value"
});
```

---

## ⚠️ Common Mistakes

### ❌ Mistake 1: Using `Bearer` instead of full token
```
Wrong: Authorization: Bearer
Right: Authorization: Bearer eyJhbGciOiJIUzI1NiI...
```

### ❌ Mistake 2: No Bearer prefix in Bearer Token
```
Wrong: eyJhbGciOiJIUzI1NiI...
Right: Bearer eyJhbGciOiJIUzI1NiI...
```

### ❌ Mistake 3: Putting token in URL instead of header
```
Wrong: http://localhost:8181/users/validate?token=eyJ...
Right: Header: Authorization: Bearer eyJ...
```

### ❌ Mistake 4: Forgetting Basic Auth for OAuth2
```
Wrong: POST /oauth2/token (no auth)
Right: POST /oauth2/token (Basic Auth: client_id:client_secret)
```

### ❌ Mistake 5: Wrong Content-Type
```
Wrong: Content-Type: application/json for token endpoint
Right: Content-Type: application/x-www-form-urlencoded
```

---

## 🧪 Testing Flow (Copy-Paste Ready)

### 1. Signup
```
POST http://localhost:8181/users/signup
Content-Type: application/json

{
  "name": "Alice Smith",
  "email": "alice@example.com",
  "password": "pass123456",
  "roleNames": ["USER", "ADMIN"]
}
```

**Response**: ✅ 200 OK with user details

---

### 2. Login
```
POST http://localhost:8181/users/login
Content-Type: application/json

{
  "email": "alice@example.com",
  "password": "pass123456"
}
```

**Response**: ✅ 200 OK
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhbGljZUBleGFtcGxlLmNvbSJ9...",
  "tokenType": "BEARER",
  "id": "uuid"
}
```

**Copy the token!**

---

### 3. Validate Token
```
POST http://localhost:8181/users/validate/PASTE_TOKEN_HERE
Authorization: Bearer PASTE_TOKEN_HERE
Content-Type: application/json
```

**Response**: ✅ 200 OK with user info

---

### 4. Logout
```
POST http://localhost:8181/users/logout
Content-Type: application/json

{
  "token": "PASTE_TOKEN_HERE"
}
```

**Response**: ✅ 200 OK (empty)

---

## ✨ Summary Checklist

- [ ] Understand Bearer Token (for JWT)
- [ ] Understand Basic Auth (for OAuth2 clients)
- [ ] Know when to use each auth type
- [ ] Can set Authorization in Postman correctly
- [ ] Can extract and reuse tokens
- [ ] Can handle all 4 main endpoints

---

**🚀 You're ready to master OAuth2 in Postman!**

