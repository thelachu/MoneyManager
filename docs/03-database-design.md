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

## Table: category

| Column                 | Description                     |
| ---------------------- | ------------------------------- |
| id                     | Primary key                     |
| name                   | Category name                   |
| type                   | income or expense               |
| icon                   | Icon                            |
| profile_id             | Owner (foreign key to profiles) |
| created_at, updated_at | Timestamps                      |

## Tables: expense and income

Both tables have the same columns.

| Column                 | Description             |
| ---------------------- | ----------------------- |
| id                     | Primary key             |
| name                   | Title                   |
| icon                   | Icon                    |
| amount                 | Amount                  |
| date                   | Transaction date        |
| category_id            | Foreign key to category |
| profile_id             | Foreign key to profiles |
| created_at, updated_at | Timestamps              |

## Relationships

- One profile has many categories, expenses and incomes.
- One category can be used by many expenses or incomes.
