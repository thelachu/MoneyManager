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

## Category, Expense and Income APIs

Base URL: `http://localhost:8080/api/v1`

All APIs below require the header `Authorization: Bearer <token>`.
The user is identified from the token, so `profileId` is not sent in requests.

### Overview

| Method | URL              | Description            | Status    |
| ------ | ---------------- | ---------------------- | --------- |
| POST   | /categories      | Create a category      | Available |
| POST   | /expenses        | Add an expense         | Planned   |
| GET    | /expenses        | Current month expenses | Planned   |
| GET    | /expenses/latest | Latest 5 expenses      | Planned   |
| GET    | /expenses/total  | Total of all expenses  | Planned   |
| DELETE | /expenses/{id}   | Delete an expense      | Planned   |
| POST   | /incomes         | Add an income          | Planned   |
| GET    | /incomes         | Current month incomes  | Planned   |
| GET    | /incomes/latest  | Latest 5 incomes       | Planned   |
| GET    | /incomes/total   | Total of all incomes   | Planned   |
| DELETE | /incomes/{id}    | Delete an income       | Planned   |

---

### Create Category

`POST /categories`

Request:

```json
{ "name": "Food", "type": "expense", "icon": "🍔" }
```

Response `201 Created`:

```json
{
  "id": 1,
  "name": "Food",
  "profileId": 1,
  "icon": "🍔",
  "type": "expense",
  "createdAt": "2026-12-22T10:00:00",
  "updatedAt": "2026-12-22T10:00:00"
}
```

Error: `409` if the category name already exists.

---

### Add Expense

`POST /expenses`

Request:

```json
{
  "name": "Lunch",
  "icon": "🍛",
  "categoryId": 1,
  "amount": 150.0,
  "date": "2026-12-22"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "name": "Lunch",
  "icon": "🍛",
  "categoryId": 1,
  "categoryName": "Food",
  "amount": 150.0,
  "date": "2026-12-22",
  "createdAt": "2026-12-22T13:00:00",
  "updatedAt": "2026-12-22T13:00:00"
}
```

Error: `404` if the category is not found for this user.

### Add Income

`POST /incomes`

Request:

```json
{
  "name": "December Salary",
  "icon": "💰",
  "categoryId": 2,
  "amount": 25000.0,
  "date": "2026-12-01"
}
```

Response `201 Created` has the same fields as Add Expense.
`categoryId` must be a category you created.

---

### List, Total and Delete

These work the same way for `/expenses` and `/incomes`.

| Request               | Success response                                   |
| --------------------- | -------------------------------------------------- |
| GET /expenses         | `200`, array of this month's records               |
| GET /expenses/latest  | `200`, array of up to 5 records, newest date first |
| GET /expenses/total   | `200`, a number, for example `150.00`              |
| DELETE /expenses/{id} | `204 No Content`                                   |

Delete errors: `404` record not found, `403` record belongs to another user.
