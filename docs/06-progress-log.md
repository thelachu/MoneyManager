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

## 3. Next

- Password encoding
- Login with JWT
- Category and transaction APIs
- Dashboard

## 4. Authentication Setup (JWT)

- Added `AppUserDetailsService` to load users from the database for Spring Security
- Added `isAccountActive`, `getCurrentProfile`, `getPublicProfile` in `ProfileService`
- Added `findByEmail` to `ProfileRepository`
- Added JJWT dependencies (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`)
- Created `JwtUtil` (generate token, extract email, validate token)
- Created `JwtRequestFilter` (reads the Bearer token on every request)
- Updated `SecurityConfig`: JWT filter, `AuthenticationManager`, `PasswordEncoder`, CORS
- Moved all secrets to environment variables
