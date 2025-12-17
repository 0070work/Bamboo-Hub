# 3D Printing Material Management System

This is a 3D printing material management system built with Spring Boot and Vue.js.

## Features

- User authentication and authorization (RBAC)
- Material inventory management
- Supplier management
- Project tracking
- Material application and approval workflow
- Password reset functionality

## Tech Stack

### Backend
- Spring Boot 3.1.0
- Java 17
- Maven 3
- MySQL 8.0+
- MyBatis-Plus 3.5.3.1
- Spring Security
- Spring Data JPA
- JWT for authentication

### Frontend
- Vue 3.2.13
- Element Plus 2.3.0
- Vue Router 4.0.3
- Axios
- ECharts

## Prerequisites

- JDK 17
- MySQL 8.0+
- Node.js 16+
- Maven 3.8+

## Setup Instructions

### 1. Database Setup

1. Create a MySQL database:
   ```sql
   CREATE DATABASE material_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Import the database schema from `db/material-management.sql`:
   ```bash
   mysql -u root -p material_management < db/material-management.sql
   ```

### 2. Backend Setup

1. Navigate to the project root directory
2. Update database credentials in `src/main/resources/application.yml` if needed
3. Build the project:
   ```bash
   mvn clean package
   ```
4. Run the backend:
   ```bash
   java -jar target/3d-printing-material-management-system-0.0.1-SNAPSHOT.jar
   ```

### 3. Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm run serve
   ```

## Default Accounts

- Admin:
  - Username: admin
  - Password: admin123

- Regular User:
  - Username: user1
  - Password: user123

## API Documentation

The backend exposes RESTful APIs under `/api` endpoints. Check the controller classes in `src/main/java/com/example/material/controller/` for details.

## Ports

- Backend: http://localhost:8081
- Frontend: http://localhost:3000

## License

This project is for educational purposes only.