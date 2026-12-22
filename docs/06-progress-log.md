# Progress Log

## 1. Initial Setup

- Created folders: backend, frontend, docs
- Created Spring Boot and Vite React projects
- Added .gitignore and pushed to GitHub
- Configured MySQL database `money_manager`
- Moved secrets to environment variables

## 2. Profile Module

- Created Profile entity, repository, DTO, service and controller
- Register API: saves profile with isActive=false and sends activation email
- Activate API: activates profile using the emailed token
- Email sending through Brevo REST API
- Added global exception handler and EmailAlreadyExistsException

## 3. Authentication Setup (JWT)

- Added `AppUserDetailsService` to load users from the database for Spring Security
- Added `isAccountActive`, `getCurrentProfile`, `getPublicProfile` in `ProfileService`
- Added `findByEmail` to `ProfileRepository`
- Added password hashing with BCrypt
- Added JJWT dependencies (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`)
- Created `JwtUtil` (generate token, extract email, validate token)
- Created `JwtRequestFilter` (reads the Bearer token on every request)
- Updated `SecurityConfig`: JWT filter, `AuthenticationManager`, `PasswordEncoder`, CORS

## 4. Category, Expense and Income Module

- Created Category entity, DTO, repository, service and controller
- Create Category API: saves a category for the logged-in user
- Added `ExpenseService` and `IncomeService`: add, current month list, latest 5, total, delete
- Added ownership checks for categories, expenses and incomes

## 5. Next

- Expense and Income controllers
- Category list and update APIs
- Dashboard
- React frontend pages
