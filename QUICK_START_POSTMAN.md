# ⚡ Quick Start - Testing in Postman (5 Minutes)

## 🚀 Start Your Application

```bash
cd /Users/niyatitv/Downloads/userservice
./mvnw spring-boot:run
```

Wait until you see: `Started UserserviceApplication in X seconds`

---

## 📝 Step 1: Create Test User (Signup)

**Postman Setup:**
- **Method**: `POST`
- **URL**: `http://localhost:8181/users/signup`
- **Headers**: `Content-Type: application/json`

**Body:**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "roleNames": ["USER", "STUDENT"]
}
```

**Click Send** → You should get 200 OK with response:
```json
{
  "id": "some-uuid",
  "name": "John Doe",
  "email": "john@example.com",
  "isEmailVerified": false,
  "roles": []
}
```

**⚠️ Note**: `roles` will be empty until you add them to the database manually (see advanced section)

---

## 🔑 Step 2: Login & Get JWT Token

**Postman Setup:**
- **Method**: `POST`
- **URL**: `http://localhost:8181/users/login`
- **Headers**: `Content-Type: application/json`

**Body:**
```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Click Send** → You should get 200 OK with response:
```json
{
  "id": "some-uuid",
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "BEARER"
}
```

**🔴 IMPORTANT**: 
- Copy the full `token` value
- Paste it somewhere safe - you'll use it in the next step

---

## ✅ Step 3: Validate Token

**Postman Setup:**
- **Method**: `POST`
- **URL**: `http://localhost:8181/users/validate/PASTE_TOKEN_HERE`
  - Replace `PASTE_TOKEN_HERE` with the token from Step 2

**No body needed**

**Click Send** → You should get 200 OK with the user info:
```json
{
  "id": "some-uuid",
  "name": "John Doe",
  "email": "john@example.com",
  "isEmailVerified": false,
  "roles": null
}
```

---

## 🚪 Step 4: Logout

**Postman Setup:**
- **Method**: `POST`
- **URL**: `http://localhost:8181/users/logout`
- **Headers**: `Content-Type: application/json`

**Body:**
```json
{
  "token": "PASTE_TOKEN_HERE"
}
```

**Click Send** → You should get 200 OK (empty response body)

---

## 🎯 Test Checklist ✓

- [ ] Signup successful
- [ ] Login successful and got token
- [ ] Validate token successful
- [ ] Logout successful

---

## 🔥 Common Errors & Fixes

### Error: "500 Internal Server Error"
**Fix**: Make sure you updated UserDto and User files (should be done now)

### Error: "Invalid email or password"
**Cause**: Email doesn't exist or password is wrong
**Fix**: Make sure you're using exact email/password from signup

### Error: "Port already in use"
**Cause**: Application already running
**Fix**: Kill old process
```bash
lsof -i :8181
kill -9 PID_HERE
```

---

## 📚 Next Steps

Once you've tested these 4 endpoints, you're ready for the advanced features in the full guide (`OAUTH2_TESTING_GUIDE.md`)

---

## 💡 Pro Tips

1. **Save requests in Postman**: Click "Save" after each request for reuse
2. **Use variables**: Store token in a Postman variable for easy reuse
3. **Create a Postman Collection**: Group all endpoints together
4. **Test error cases**: Try invalid passwords, non-existent emails, etc.

---

🎉 **You got this!** Once these 4 tests pass, your OAuth2 setup is working!

