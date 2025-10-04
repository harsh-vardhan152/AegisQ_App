# API Examples & How-to (Authentication Module)

This document provides concrete examples (curl and Postman) for calling the Authentication, Role Management and Admin Notification endpoints, how to obtain and use tokens, how to get IDs (userId, notificationId), and troubleshooting tips.

Pre-requisites
- Server running at: `http://localhost:8080`
- If running elsewhere, replace `http://localhost:8080` with your base URL
- Default SUPER_ADMIN (created at first run if none exists):
  - Email: `superadmin@aegisq.com`
  - Password: `Admin@123`

Quick notes
- All protected endpoints require header: `Authorization: Bearer <ACCESS_TOKEN>`
- Tokens are JWTs signed with `jwt.secret` from `application.properties`

---

Section A — Signup / Login / Refresh

1) Signup (new user)

- Endpoint: `POST /api/v1/auth/signup`
- Example (curl, Windows cmd.exe):
```cmd
curl -X POST -H "Content-Type: application/json" -d "{
  \"email\": \"newuser@example.com\", 
  \"password\": \"UserPass123!\", 
  \"firstName\": \"New\", 
  \"lastName\": \"User\" 
}" http://localhost:8080/api/v1/auth/signup
```

- Example response (success):
```json
{
  "timestamp": "2025-10-04 12:00:00",
  "status": 200,
  "message": "Success",
  "data": {
    "userId": "11111111-1111-1111-1111-111111111111",
    "email": "newuser@example.com",
    "accessToken": "<ACCESS_JWT>",
    "refreshToken": "<REFRESH_JWT>",
    "tokenType": "Bearer"
  }
}
```

Notes: Save `data.userId` for later (role updates). The same response contains `accessToken` (use immediately) and `refreshToken` (store safely).

2) Login (get tokens)

- Endpoint: `POST /api/v1/auth/login`

- curl (Windows cmd.exe):
```cmd
curl -X POST -H "Content-Type: application/json" -d "{\"email\":\"superadmin@aegisq.com\",\"password\":\"Admin@123\"}" http://localhost:8080/api/v1/auth/login
```

- Example response (success):
```json
{
  "timestamp": "2025-10-04 12:05:00",
  "status": 200,
  "message": "Login successful",
  "data": {
    "userId": "22222222-2222-2222-2222-222222222222",
    "email": "superadmin@aegisq.com",
    "accessToken": "<ACCESS_JWT>",
    "refreshToken": "<REFRESH_JWT>",
    "tokenType": "Bearer"
  }
}
```

Important: copy `accessToken` exactly (no surrounding quotes) — you'll use it in Authorization header.

3) Refresh token

- Endpoint: `POST /api/v1/auth/refresh`
- Body: `{ "refreshToken": "<REFRESH_JWT>" }`

Example curl:
```cmd
curl -X POST -H "Content-Type: application/json" -d "{\"refreshToken\":\"<REFRESH_JWT>\"}" http://localhost:8080/api/v1/auth/refresh
```

Response contains a new `accessToken`.

---

Section B — Quick token verification (debug)

1) WhoAmI — verify token is accepted
- Endpoint: `GET /api/v1/debug/whoami`
- Requires `Authorization: Bearer <ACCESS_JWT>`

curl example:
```cmd
curl -H "Authorization: Bearer <ACCESS_JWT>" http://localhost:8080/api/v1/debug/whoami
```

Expected success:
```json
{
  "username": "superadmin@aegisq.com",
  "authorities": ["ROLE_SUPER_ADMIN"]
}
```

If this returns `401` or `Unauthenticated`, the JWT filter did not set the SecurityContext. See Troubleshooting below.

---

Section C — Admin endpoints (role management & notifications)

Pre-step: Login as an admin (SUPER_ADMIN or ADMIN) and obtain `accessToken`.

1) Get pending admin notifications
- Endpoint: `GET /api/v1/admin/notifications/pending`
- curl:
```cmd
curl -H "Authorization: Bearer <ACCESS_JWT>" http://localhost:8080/api/v1/admin/notifications/pending
```

- Sample response (success): `data` is an array of notifications. Note the `id` field (notificationId) and `targetUserId`.

2) Mark a notification as read (manual)
- Endpoint: `PUT /api/v1/admin/notifications/{notificationId}/mark-read`
- curl:
```cmd
curl -X PUT -H "Authorization: Bearer <ACCESS_JWT>" http://localhost:8080/api/v1/admin/notifications/<notificationId>/mark-read
```

Response: 200 OK with message.

3) Update user roles
- Endpoint: `PUT /api/v1/admin/roles/{userId}`
- Body example: `{ "roles": ["ADMIN", "USER"] }`

curl example:
```cmd
curl -X PUT -H "Content-Type: application/json" -H "Authorization: Bearer <ACCESS_JWT>" -d "{\"roles\":[\"ADMIN\",\"USER\"]}" http://localhost:8080/api/v1/admin/roles/<userId>
```

Behavior:
- When successful the API returns the updated user information
- When you update roles for the `targetUserId` referenced by a NEW_USER_REGISTRATION notification, the system will automatically mark notifications for that user as read

---

Section D — How to obtain IDs (userId, notificationId)

- `userId` is returned in the `data.userId` field of signup/login responses
- `notificationId` is the `id` of each notification object returned by `/admin/notifications/pending`

Example: create a new user (signup), copy `data.userId`. In a second terminal run `GET /admin/notifications/pending` as an admin — find the notification that has `targetUserId` equal to the `userId` you copied.

---

Section E — Postman tips

- Use Authorization type "Bearer Token" and paste the `accessToken` (no quotes)
- Ensure the `Authorization` header is being sent (Postman shows headers in the request preview)
- If using Pre-request scripts, do not accidentally overwrite Authorization header
- For refresh behavior: store `refreshToken` in environment variable and call the refresh endpoint in a pre-request script when `accessToken` expires

---

Section F — Troubleshooting (most common issues and fixes)

1) Problem: `401 Unauthorized` even though you pasted token in Postman
- Verify header name `Authorization` exactly spelled
- Ensure header value: `Bearer <token>` (space after Bearer)
- No extra quotes around token
- Check server logs — the `JwtAuthenticationFilter` logs will show:
  - If header missing: `No Authorization header or not Bearer scheme for request ...`
  - If token empty: `Authorization header present but token is empty ...`
  - If username cannot be extracted: exceptions from `jwtUtils.extractUsername` or `getAllClaimsFromToken`
  - If user lookup failed: `Failed to load user details for ...`
  - If token invalid (signature/expiry): `Token validation result ...: false`

2) Problem: `403 Forbidden` (authenticated but insufficient role)
- Use `/api/v1/debug/whoami` to view authorities
- Confirm authority contains `ROLE_ADMIN` or `ROLE_SUPER_ADMIN` (role names map to `ROLE_<enum>`)

3) Problem: Tokens appear valid on jwt.io but backend rejects them
- Confirm `jwt.secret` in `application.properties` equals the secret used to sign tokens
- Confirm token algorithm and key size meet JJWT `Keys.hmacShaKeyFor` requirements (key length must be sufficient for HS256/HS512 depending on algorithm)

4) CORS / headers lost when using browser/front-end
- Test with `curl` from the same machine as backend to rule out browser/proxy issues
- Ensure server CORS configuration allows your origin and exposes `Authorization` header

5) Account locked / disabled during login
- Ensure the user account flags are true: `enabled`, `accountNonLocked`, `accountNonExpired`, `credentialsNonExpired` (the default SUPER_ADMIN created by the initializer sets these to true)

---

Section G — Quick testing checklist (copy-paste)

1) Signup a test user:
```cmd
curl -X POST -H "Content-Type: application/json" -d "{\"email\":\"testuser@example.com\",\"password\":\"TestPass123!\",\"firstName\":\"Test\",\"lastName\":\"User\"}" http://localhost:8080/api/v1/auth/signup
```
2) Login as superadmin:
```cmd
curl -X POST -H "Content-Type: application/json" -d "{\"email\":\"superadmin@aegisq.com\",\"password\":\"Admin@123\"}" http://localhost:8080/api/v1/auth/login
```
3) Verify token works:
```cmd
curl -H "Authorization: Bearer <ACCESS_JWT>" http://localhost:8080/api/v1/debug/whoami
```
4) Get pending notifications:
```cmd
curl -H "Authorization: Bearer <ACCESS_JWT>" http://localhost:8080/api/v1/admin/notifications/pending
```
5) Update the new user's roles (use `userId` from step 1):
```cmd
curl -X PUT -H "Content-Type: application/json" -H "Authorization: Bearer <ACCESS_JWT>" -d "{\"roles\":[\"ADMIN\",\"USER\"]}" http://localhost:8080/api/v1/admin/roles/<userId>
```

---

If you'd like, I can now:
- Generate a Postman collection (JSON) containing these requests
- Create a small OpenAPI (Swagger) spec for your API
- Add a secure endpoint to list users (helpful to find userIds)

Tell me which one you want next and I'll add it.
