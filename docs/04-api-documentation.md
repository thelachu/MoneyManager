# API Documentation

Base URL: `http://localhost:8080/api/v1`

## Overview

| Method    | URL              | Auth         | Description                                  |
| --------- | ---------------- | ------------ | -------------------------------------------- |
| POST      | /register        | Public       | Register a profile and send activation email |
| GET       | /activate?token= | Public       | Activate a profile                           |
| POST      | /login           | Public       | Log in and receive a JWT token               |
| Any other | /...             | Bearer token | Protected endpoints                          |

---

## 1. Register Profile

Creates a profile with `isActive = false` and sends an activation email.

- **Method:** POST
- **URL:** `/register`
- **Auth:** None
- **Content-Type:** `application/json`

**Request body**

| Field           | Type   | Required | Notes                       |
| --------------- | ------ | -------- | --------------------------- |
| name            | String | No       | Full name                   |
| email           | String | Yes      | Valid email, must be unique |
| password        | String | Yes      | Stored as a BCrypt hash     |
| profileImageUrl | String | No       | Image link                  |

```json
{
  "name": "Lakshmi Narayana",
  "email": "user@example.com",
  "password": "secret123",
  "profileImageUrl": "https://example.com/image.png"
}
```

**Success: 201 Created**

```json
{
  "id": 1,
  "name": "Lakshmi Narayana",
  "email": "user@example.com",
  "profileImageUrl": "https://example.com/image.png",
  "createdAt": "2026-12-20T22:30:00",
  "updatedAt": "2026-12-20T22:30:00",
  "isActive": false
}
```

The password is never returned.

**Errors**

| Status | Reason                    |
| ------ | ------------------------- |
| 400    | Invalid or missing fields |
| 409    | Email already registered  |
| 500    | Email sending failed      |

**Process**

1. Check that the email is not already registered.
2. Hash the password and save the profile with a random activation token.
3. Send the activation link by email through Brevo.
4. Return the profile data.

---

## 2. Activate Profile

Activates a profile using the token from the email link.

- **Method:** GET
- **URL:** `/activate?token={activationToken}`
- **Auth:** None

**Example**

```
GET http://localhost:8080/api/v1/activate?token=3f2b8c1e-5a4d-4c7e-9b1a-8d6f2e0a1c77
```

**Success: 200 OK**

```
Profile activated successfully
```

**Errors**

| Status | Reason                          |
| ------ | ------------------------------- |
| 404    | Token not found or already used |
| 400    | Token parameter missing         |

The token is cleared after activation, so a link works only once.

---

## 3. Login

Verifies email and password and returns a JWT token. The account must be activated first.

- **Method:** POST
- **URL:** `/login`
- **Auth:** None
- **Content-Type:** `application/json`

**Request body**

```json
{
  "email": "user@example.com",
  "password": "secret123"
}
```

**Success: 200 OK**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "user@example.com"
}
```

**Errors**

| Status    | Reason                                     |
| --------- | ------------------------------------------ |
| 400       | Email or password missing                  |
| 401 / 403 | Wrong credentials or account not activated |

---

## Using the Token

Send the token in the header for every protected endpoint:

```
Authorization: Bearer <token>
```

Postman: Authorization tab, type Bearer Token, paste the token. Tokens are valid for 24 hours. A missing, invalid or expired token returns 403.

---

## Flow

```
POST /register -> profile saved (isActive=false) -> activation email sent
-> GET /activate?token=... -> isActive=true
-> POST /login -> JWT token
-> protected APIs with Authorization: Bearer <token>
```

## Status Codes

| Code | Meaning                                     |
| ---- | ------------------------------------------- |
| 200  | Success                                     |
| 201  | Created                                     |
| 400  | Validation failed                           |
| 403  | Missing or invalid token on a protected URL |
| 404  | Activation token not found                  |
| 409  | Email already registered                    |
| 500  | Server error                                |
