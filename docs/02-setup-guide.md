# Setup Guide

## Prerequisites

- JDK 17 or higher
- Maven
- Node.js
- MySQL 8
- Git

## 1. Clone

```bash
git clone https://github.com/thelachu/MoneyManager.git
cd MoneyManager
```

## 2. Database

```sql
CREATE DATABASE money_manager;
```

## 3. Environment Variables (Backend)

| Variable      | Description    |
| ------------- | -------------- |
| DB_USERNAME   | MySQL username |
| DB_PASSWORD   | MySQL password |
| BREVO_API_KEY | Brevo API key  |

IntelliJ: Run > Edit Configurations > Environment variables.

## 4. Application Properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/money_manager
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.servlet.context-path=/api/v1

brevo.api-key=${BREVO_API_KEY}
brevo.sender=your_verified_sender_email
brevo.sender-name=Money Manager
app.activation.url=http://localhost:8080/api/v1/activate?token=
```

## 5. Brevo Email Setup

1. Create a free Brevo account (300 emails per day).
2. Verify your sender email under Senders.
3. Generate an API key with Transactional email access.

## 6. Run Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs at `http://localhost:8080/api/v1`.

## 7. Run Frontend

```bash
cd frontend
npm install
npm run dev
```
