# Money Manager

A full-stack personal finance application that helps users record income and expenses, organize them into categories, and view a summary of their finances on a dashboard.

## 1. Purpose

Many people struggle to track where their money goes. Money Manager provides a simple way to log every transaction and instantly see total income, total expenses, and the remaining balance.

## 2. Tech Stack

| Layer                     | Technology                              |
| ------------------------- | --------------------------------------- |
| Backend                   | Spring Boot 3, Java 17, Spring Data JPA |
| Frontend                  | React (Vite)                            |
| Database                  | MySQL                                   |
| API Testing               | Postman                                 |
| Build and Version Control | Maven, Git, GitHub                      |

## 3. Features

- [ ] Add, edit, and delete income and expense transactions
- [ ] Manage categories (for example Food, Rent, Salary)
- [ ] Dashboard showing total income, total expense, and balance
- [ ] Filter transactions by date and category
- [ ] User login with JWT authentication (optional)

## 4. System Architecture

```
React (Vite)  --HTTP/JSON-->  Spring Boot REST API  --JPA-->  MySQL
  Frontend                        Backend                    Database
```

The React frontend sends requests to the Spring Boot REST API. The API applies business logic and stores or retrieves data from MySQL using JPA.

## 5. Project Structure

```
Money Manager/
├── backend/    Spring Boot REST API
├── frontend/   React (Vite) user interface
└── docs/       Project documentation
```

## 6. Documentation Index

| Document                                     | Description                                      |
| -------------------------------------------- | ------------------------------------------------ |
| [Setup Guide](02-setup-guide.md)             | How to install and run the project               |
| [Database Design](03-database-design.md)     | Tables, columns, and relationships               |
| [API Documentation](04-api-documentation.md) | All endpoints with request and response examples |
| [Frontend Guide](05-frontend-guide.md)       | Pages, components, and folder structure          |
| [Progress Log](06-progress-log.md)           | Step-by-step development history                 |

## 7. Author

**thelachu**
GitHub: https://github.com/thelachu/MoneyManager
