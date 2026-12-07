# Database Design

Database: `money_manager` (MySQL). Tables are created automatically by JPA.

## Table: profile

| Column            | Type              | Description                 |
| ----------------- | ----------------- | --------------------------- |
| id                | BIGINT (PK, auto) | Unique profile id           |
| name              | VARCHAR           | Full name                   |
| email             | VARCHAR (unique)  | Login email                 |
| password          | VARCHAR           | User password               |
| profile_image_url | VARCHAR           | Profile image link          |
| created_at        | DATETIME          | Created time                |
| updated_at        | DATETIME          | Last updated time           |
| is_active         | BOOLEAN           | true after email activation |
| active_token      | VARCHAR           | Activation token (UUID)     |

## Planned Tables

- category
- transaction (income and expense)
