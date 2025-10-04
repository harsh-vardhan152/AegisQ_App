# AegisQ — Authentication & Admin API Reference

This reference documents the Authentication, Role Management, and Admin Notification APIs in the Authentication module.
It lists each endpoint, required request body/path/query params, example responses, common error responses, and notes about access and roles.

Base URL (relative):
```
/api/v1
```

Summary of modules covered:
- Authentication (signup/login/refresh)
- Role Management (update roles, list available roles)
- Admin Notifications (pending notifications, mark read)
- Debug (whoami)

------------------------------------

## Common response format
Most endpoints respond with the project's `ApiResponse` wrapper:
```json
{
  "timestamp": "2025-10-04 12:00:00",
  "status": 200,
  "message": "Success",
  "data": { /* endpoint-specific payload */ }
}
```
Errors use the `ErrorResponse` format (see docs) with `status`, `error`, `message`, `path`, and `errorCode`.

------------------------------------

# Authentication Endpoints

## 1) Signup (Register) — create new user
- Method: POST
- Path: `/api/v1/auth/signup`
- Auth: public

Request body (JSON):
```json
{
  "email": "user@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe"
}
```
Notes: new users are assigned the `USER` role by default. The system will create an admin notification so admins can assign roles later.

Success response (200):
```json
{
  "timestamp": "...",
  "status": 200,
  "message": "Success",
  "data": {
    "userId": "<uuid>",
    "email": "user@example.com",
    "accessToken": "<jwt>",
    "refreshToken": "<jwt>",
    "tokenType": "Bearer"
  }
}
```
Errors:
- 409 Conflict — Email already registered
- 400 Bad Request — Validation errors (missing fields)

-------------------------------------------------

## 2) Login — get JWT access token
- Method: POST
- Path: `/api/v1/auth/login`
- Auth: public

Request body (JSON):
```json
{
  "email": "user@example.com",
  "password": "SecurePass123!"
}
```

Success response (200):
```json
{
  "timestamp": "...",
  "status": 200,
  "message": "Login successful",
  "data": {
    "userId": "<uuid>",
    "email": "user@example.com",
    "accessToken": "<jwt>",
    "refreshToken": "<jwt>",
    "tokenType": "Bearer"
  }
}
```
Errors:
- 401 Unauthorized — Invalid credentials
- 423 Locked — Account locked (if accountNonLocked=false)

-------------------------------------------------

## 3) Refresh token — renew access token
- Method: POST
- Path: `/api/v1/auth/refresh`
- Auth: public (requires refresh token value)

Request body (JSON):
```json
{
  "refreshToken": "<refresh_jwt>"
}
```
Response (200):
```json
{
  "timestamp": "...",
  "status": 200,
  "message": "Success",
  "data": {
    "accessToken": "<new_jwt>",
    "tokenType": "Bearer"
  }
}
```
Errors:
- 401 Unauthorized — invalid/expired refresh token

------------------------------------

# Role Management (Admin) — requires `ADMIN` or `SUPER_ADMIN`

> All `/api/v1/admin/**` endpoints require a valid `Authorization: Bearer <accessToken>` header and an account with roles allowed by the endpoint.

## 4) Update user roles
- Method: PUT
- Path: `/api/v1/admin/roles/{userId}`
- Auth: ADMIN, SUPER_ADMIN

Path params:
- `userId` — ID of the user whose roles you want to update

Request body example:
```json
{
  "roles": ["ADMIN", "USER"]
}
```
Notes:
- `SUPER_ADMIN` can assign any role
- `ADMIN` cannot assign `SUPER_ADMIN` and cannot modify SUPER_ADMIN users
- System prevents removing the last SUPER_ADMIN

Success response (200):
```json
{
  "timestamp": "...",
  "status": 200,
  "message": "Success",
  "data": {
    "userId": "<uuid>",
    "email": "user@example.com",
    "roles": ["ADMIN","USER"],
    "updatedAt": "..."
  }
}
```
Errors:
- 403 Forbidden — insufficient privileges
- 404 Not Found — user not found
- 400 Bad Request — invalid role

-------------------------------------------------

## 5) Get available roles for current user
- Method: GET
- Path: `/api/v1/admin/roles/available`
- Auth: ADMIN, SUPER_ADMIN

Response (200):
```json
{
  "timestamp": "...",
  "status": 200,
  "message": "Success",
  "data": ["ADMIN","USER","PUBLISHER","SOFTWARE_ENGINEER","SENIOR_PUBLISHER"]
}
```

------------------------------------

# Admin Notifications — requires ADMIN or SUPER_ADMIN

## 6) Get pending notifications
- Method: GET
- Path: `/api/v1/admin/notifications/pending`
- Auth: ADMIN, SUPER_ADMIN

Response (200):
```json
{
  "timestamp": "...",
  "status": 200,
  "message": "Success",
  "data": [
    {
      "id": "<uuid>",
      "message": "New user registration requires role review",
      "type": "NEW_USER_REGISTRATION",
      "targetUserId": "<user-uuid>",
      "read": false,
      "createdAt": "..."
    }
  ]
}
```

## 7) Mark notification as read
- Method: PUT
- Path: `/api/v1/admin/notifications/{notificationId}/mark-read`
- Auth: ADMIN, SUPER_ADMIN

No body required. Response 200 with message.

Notes: When an admin updates a user's roles through the role-management endpoint, the system will automatically mark related NEW_USER_REGISTRATION notifications as read.

------------------------------------

# Debug

## 8) Who am I (debug)
- Method: GET
- Path: `/api/v1/debug/whoami`
- Auth: any authenticated user

Response (200):
```json
{
  "username": "superadmin@aegisq.com",
  "authorities": ["ROLE_SUPER_ADMIN"]
}
```
Use this endpoint to verify that your Bearer token is being applied and the SecurityContext is populated.

------------------------------------

# How to get access / typical flow (step-by-step)

1. Signup or ensure an account exists (SYSTEM CREATES default SUPER_ADMIN on first run if none exist).
2. Login using `POST /api/v1/auth/login` with email/password to receive `accessToken` and `refreshToken`.
3. For protected endpoints, send HTTP header:
   - `Authorization: Bearer <accessToken>`
4. If the access token expires, call `POST /api/v1/auth/refresh` with the refresh token to obtain a new access token.

Important header/format:
- Header name must be exactly `Authorization`
- Header value must start with `Bearer ` (note trailing space) followed by token

------------------------------------

# IDs and using them

- `userId` — returned from signup/login (`data.userId`) and used for role updates
- `notificationId` — returned by `/admin/notifications/pending` and used to mark read

Keep track of these IDs in your client or tooling. If you need a list of users the module may provide endpoints (not in this module docs) or you can query the database.

------------------------------------

# Common error responses (examples)

- 401 Unauthorized — `AUTHENTICATION_REQUIRED` (missing/invalid/expired token)
- 403 Forbidden — `INSUFFICIENT_PERMISSIONS` (authenticated but lacks required role)
- 404 Not Found — resource not found
- 409 Conflict — `EMAIL_EXISTS` (on signup)
- 400 Bad Request — validation errors (returned as `ErrorResponse` with `VALIDATION_ERROR`)

------------------------------------

# Notes & Troubleshooting

- If you get `401` while sending a Bearer token:
  - Verify token not expired and token header is exactly `Authorization: Bearer <token>`
  - Check backend logs (JwtAuthenticationFilter logs when DEBUG enabled) for parsing/validation errors
  - Ensure `jwt.secret` in `application.properties` matches the secret used to generate tokens

- If you get `403` but token is valid:
  - Confirm token's user has the required `ROLE_...` authority (roles map to `ROLE_<ENUM>`)
  - Use `/api/v1/debug/whoami` to inspect current principal and authorities

------------------------------------

# Where these files live
- This file: `src/main/resources/docs/API-Reference.md` in the Authentication module
- Examples and how-to will be in `API-Examples.md` alongside this file

If you want, I can now:
- Add a quick user-list endpoint and document how to fetch `userId`s
- Add Postman collection JSON or OpenAPI (Swagger) spec generated from these routes
- Add more sample payloads for edge cases (expired tokens, locked accounts)

Tell me which of these you'd like next.
