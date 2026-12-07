# API Documentation

Base URL: `http://localhost:8080/api/v1`

## Profile APIs

### 1. Register Profile

Creates a profile with `isActive = false` and sends an activation email.

- **Method:** POST
- **URL:** `/register`
- **Auth:** None

**Request body**

```json
{
  "name": "Lakshmi Narayana",
  "email": "lachu@gmail.com",
  "password": "lachu@123",
  "profileImageUrl": "https://lachu.com/image.png"
}
```

**Success: 201 Created**

```json
{
  "id": 1,
  "name": "Lakshmi Narayana",
  "email": "lachu@gmail.com",
  "profileImageUrl": "https://lachu.com/image.png",
  "createdAt": "2026-12-07T15:30:00",
  "updatedAt": "2026-12-07T15:30:00",
  "isActive": false
}
```

**Errors**
| Status | Reason |
|--------|--------|
| 400 | Invalid or missing fields |
| 409 | Email already registered |
| 500 | Email sending failed |

**Process**

1. Check that the email is not already registered.
2. Save the profile with a random activation token.
3. Send the activation link by email through Brevo.
4. Return the profile data.

---

### 2. Activate Profile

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
| Status | Reason |
|--------|--------|
| 404 | Token not found or already used |
| 400 | Token parameter missing |

---

## Flow

```
POST /register -> profile saved (isActive=false) -> email sent
-> user clicks link -> GET /activate?token=... -> isActive=true
```
