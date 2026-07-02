# 🖥️ Postman UI Setup - Step by Step with Screenshots

## 🎯 Quick Visual Guide

### Step 1: Login Request (Get JWT Token)

#### Part A: Setup the Request
```
1. Click "+" to create new request
2. Name it: "Login"
3. Method: POST (dropdown on left)
4. URL: http://localhost:8181/users/login
```

#### Part B: Add Headers
```
Click "Headers" tab:
┌─────────────────────────────────┐
│ Headers | Authorization | Cookies│
├─────────────────────────────────┤
│ KEY            │ VALUE           │
├─────────────────────────────────┤
│ Content-Type   │ application/json│
└─────────────────────────────────┘
```

#### Part C: Add Body
```
Click "Body" tab:
1. Select "Raw" radio button
2. Select "JSON" from dropdown
3. Paste JSON:

{
  "email": "john@example.com",
  "password": "password123"
}
```

#### Part D: Send & Get Token
```
Click Blue "Send" button
Response:
{
  "id": "abc123",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "BEARER"
}

⭐ COPY THE LONG TOKEN VALUE!
```

---

### Step 2: Validate Token Request (Use JWT)

#### Part A: Setup the Request
```
1. Click "+" to create new request
2. Name it: "Validate Token"
3. Method: POST
4. URL: http://localhost:8181/users/validate/PASTE_TOKEN_HERE
   (Replace PASTE_TOKEN_HERE with token from Step 1)
```

#### Part B: Add Bearer Token
**Option 1: Using Authorization Tab (RECOMMENDED)**
```
Click "Authorization" tab:

┌──────────────────────────────────┐
│ Type: [Bearer Token ▼]           │
├──────────────────────────────────┤
│ Token: [paste token here]        │
│        [xxxxxxxxxxxxxxx........  │
└──────────────────────────────────┘
```

**Option 2: Using Headers Tab**
```
Click "Headers" tab:
┌─────────────────────────────────┐
│ KEY           │ VALUE           │
├─────────────────────────────────┤
│ Authorization │ Bearer eyJ...   │
│ Content-Type  │ application/json│
└─────────────────────────────────┘
```

#### Part C: Send
```
Click Blue "Send" button
Response:
{
  "id": "abc123",
  "name": "John Doe",
  "email": "john@example.com",
  "isEmailVerified": false
}
```

---

### Step 3: OAuth2 Token Endpoint (Use Basic Auth)

#### Part A: Setup the Request
```
1. Click "+" to create new request
2. Name it: "OAuth2 Token"
3. Method: POST
4. URL: http://localhost:8181/oauth2/token
```

#### Part B: Add Basic Auth
```
Click "Authorization" tab:

┌──────────────────────────────────┐
│ Type: [Basic Auth ▼]             │
├──────────────────────────────────┤
│ Username: postman-client         │
│ Password: secret123              │
│ [✓] Password will be encoded    │
└──────────────────────────────────┘

Behind the scenes, Postman creates:
Authorization: Basic cG9zdG1hbi1jbGllbnQ6c2VjcmV0MTIz
```

#### Part C: Add Headers
```
Click "Headers" tab:
┌─────────────────────────────────┐
│ KEY           │ VALUE           │
├─────────────────────────────────┤
│ Content-Type  │ application/x-www-form-urlencoded│
└─────────────────────────────────┘
```

#### Part D: Add Body
```
Click "Body" tab:
1. Select "form-data" radio button
2. Add fields:

KEY              │ VALUE
─────────────────┼────────────────────
grant_type       │ authorization_code
code             │ AUTH_CODE_FROM_STEP_7
redirect_uri     │ https://oauth.pstmn.io/v1/callback

Or select "x-www-form-urlencoded":
grant_type=authorization_code&code=ABC123&redirect_uri=https://...
```

#### Part E: Send
```
Click Blue "Send" button
Response:
{
  "access_token": "eyJ...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "scope": "openid profile email"
}
```

---

## 📋 Complete Request Templates

### Template 1: Signup (No Auth)
```
POST http://localhost:8181/users/signup

Authorization: [No Auth]

Headers:
Content-Type: application/json

Body (Raw JSON):
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "pass123",
  "roleNames": ["USER", "STUDENT"]
}
```

---

### Template 2: Login (No Auth, Get Token)
```
POST http://localhost:8181/users/login

Authorization: [No Auth]

Headers:
Content-Type: application/json

Body (Raw JSON):
{
  "email": "jane@example.com",
  "password": "pass123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiI..." ⭐ SAVE THIS!
}
```

---

### Template 3: Validate Token (Bearer)
```
POST http://localhost:8181/users/validate/TOKEN_VALUE_HERE

Authorization:
  Type: Bearer Token
  Token: [paste token here]

Headers:
Content-Type: application/json

Body: (empty)
```

---

### Template 4: Logout (No Auth)
```
POST http://localhost:8181/users/logout

Authorization: [No Auth]

Headers:
Content-Type: application/json

Body (Raw JSON):
{
  "token": "eyJhbGciOiJIUzI1NiI..."
}
```

---

### Template 5: OAuth2 Token (Basic Auth)
```
POST http://localhost:8181/oauth2/token

Authorization:
  Type: Basic Auth
  Username: postman-client
  Password: secret123

Headers:
Content-Type: application/x-www-form-urlencoded

Body (form-data or x-www-form-urlencoded):
grant_type=client_credentials&scope=openid profile email

Or Body (form-data):
grant_type: client_credentials
scope: openid profile email
```

---

## 🎮 Where to Click in Postman

### Authorization Tab Location
```
┌─────────────────────────────────────┐
│  Postman Window                     │
├─────────────────────────────────────┤
│  Method [POST▼] URL [http://...]    │
├─────────────────────────────────────┤
│  Params │ Authorization │ Headers │ Body
│         ↑
│    CLICK HERE for Bearer Token
│    CLICK HERE for Basic Auth
│
└─────────────────────────────────────┘
```

### Headers Tab Location
```
┌─────────────────────────────────────┐
│  Postman Window                     │
├─────────────────────────────────────┤
│  Method [POST▼] URL [http://...]    │
├─────────────────────────────────────┤
│  Params │ Authorization │ Headers │ Body
│                          ↑
│                    CLICK HERE for Headers
│
│  Then add:
│  KEY: Content-Type
│  VALUE: application/json
│
└─────────────────────────────────────┘
```

### Body Tab Location
```
┌─────────────────────────────────────┐
│  Postman Window                     │
├─────────────────────────────────────┤
│  Method [POST▼] URL [http://...]    │
├─────────────────────────────────────┤
│  Params │ Authorization │ Headers │ Body
│                                      ↑
│                                CLICK HERE for Body
│
│  Then select:
│  ⭕ form-data
│  ⭕ urlencoded
│  ⭕ Raw ← SELECT THIS
│      JSON ← SELECT THIS TOO
│
│  Paste your JSON/data
│
└─────────────────────────────────────┘
```

---

## 🔍 Authorization Type Comparison

### Bearer Token
```
USE FOR: JWT tokens from your API
POSTMAN SETUP:
  Type: Bearer Token
  Token: <paste JWT here>

RESULT IN HEADER:
  Authorization: Bearer eyJhbGciOiJIUzI1NiI...
```

### Basic Auth
```
USE FOR: OAuth2 endpoints with client credentials
POSTMAN SETUP:
  Type: Basic Auth
  Username: postman-client
  Password: secret123

RESULT IN HEADER:
  Authorization: Basic cG9zdG1hbi1jbGllbnQ6c2VjcmV0MTIz
  (This is base64 encoded: postman-client:secret123)
```

### No Auth
```
USE FOR: Public endpoints like signup, login
POSTMAN SETUP:
  Type: No Auth

RESULT IN HEADER:
  (No Authorization header)
```

---

## 📊 Quick Decision Tree

```
Which Authorization to use?

┌─ Is it for login/signup?
│  └─ YES → Use "No Auth"
│  └─ NO → Continue
│
├─ Do you have a JWT token from login?
│  └─ YES → Use "Bearer Token"
│  └─ NO → Continue
│
└─ Is it OAuth2 endpoint (client credentials)?
   └─ YES → Use "Basic Auth" (client_id:client_secret)
   └─ NO → You probably don't need auth
```

---

## ✅ Testing Checklist (with Postman)

**Request 1: Signup**
- [ ] Method: POST
- [ ] URL: http://localhost:8181/users/signup
- [ ] Authorization: No Auth
- [ ] Headers: Content-Type: application/json
- [ ] Body: JSON with name, email, password, roleNames
- [ ] Response: 200 OK ✅

**Request 2: Login**
- [ ] Method: POST
- [ ] URL: http://localhost:8181/users/login
- [ ] Authorization: No Auth
- [ ] Headers: Content-Type: application/json
- [ ] Body: JSON with email, password
- [ ] Response: 200 OK with token ✅
- [ ] **Copy token for next step!**

**Request 3: Validate Token**
- [ ] Method: POST
- [ ] URL: http://localhost:8181/users/validate/TOKEN_HERE
- [ ] Authorization: Bearer Token → paste token
- [ ] Headers: Content-Type: application/json
- [ ] Body: (empty)
- [ ] Response: 200 OK ✅

**Request 4: Logout**
- [ ] Method: POST
- [ ] URL: http://localhost:8181/users/logout
- [ ] Authorization: No Auth
- [ ] Headers: Content-Type: application/json
- [ ] Body: JSON with token
- [ ] Response: 200 OK ✅

---

## 🚀 Final Test Flow (Copy This)

1. **Signup First:**
```json
POST http://localhost:8181/users/signup
Content-Type: application/json

{
  "name": "Test User",
  "email": "test@test.com",
  "password": "test123",
  "roleNames": ["USER"]
}
```

2. **Then Login:**
```json
POST http://localhost:8181/users/login
Content-Type: application/json

{
  "email": "test@test.com",
  "password": "test123"
}
```
Copy token from response!

3. **Then Validate:**
```
POST http://localhost:8181/users/validate/PASTE_TOKEN_HERE
Authorization: Bearer PASTE_TOKEN_HERE
Content-Type: application/json
```

4. **Then Logout:**
```json
POST http://localhost:8181/users/logout
Content-Type: application/json

{
  "token": "PASTE_TOKEN_HERE"
}
```

---

**🎉 Now you know everything about OAuth2 headers in Postman!**

