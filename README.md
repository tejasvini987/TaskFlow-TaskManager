
# TaskFlow - Task Manager

## Project Overview

TaskFlow is a full-stack Task Management application that allows users to create, view, update, delete, search and filter tasks through a user-friendly dashboard.

## Features

- Create, view, update and delete tasks
- Search tasks by title
- Filter tasks by status and priority
- Combined search and filtering
- Task status and priority management
- Due date management
- Dashboard with task statistics
- Delete confirmation
- Input validation and exception handling
- Persistent MySQL database storage
- Responsive Bootstrap interface

## Technologies Used

### Backend

- Java
- Spring Boot
- Spring JDBC
- JdbcTemplate
- REST API
- Maven

### Frontend

- HTML5
- CSS3
- JavaScript
- Bootstrap 5

### Database

- MySQL

### Development Tools

- Spring Tool Suite (STS)
- Postman
- Git and GitHub

## Project Architecture

Frontend → REST Controller → Service → Repository → MySQL

## Prerequisites

- JDK 21 (used for local development)
- MySQL Server
- Maven or Maven Wrapper
- Spring Tool Suite (optional)

## Database Setup

1. Install MySQL.
2. Execute the SQL script located at `database/schema.sql`.
3. Configure your MySQL username in `application.properties`.
4. Set the `DB_PASSWORD` environment variable using your MySQL password.

## How to Run

1. Clone the GitHub repository.
2. Import the project as a Maven project in STS.
3. Complete the database setup.
4. Run `TaskManagerApplication.java` as a Spring Boot App.
5. Open http://localhost:8080/ in your browser.

An internet connection is required to load Bootstrap and Bootstrap Icons from their CDN.

## REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/tasks | Create task |
| GET | /api/tasks | Get all tasks |
| GET | /api/tasks/{taskId} | Get task by ID |
| PUT | /api/tasks/{taskId} | Update task |
| DELETE | /api/tasks/{taskId} | Delete task |
| GET | /api/tasks/search?title=Java | Search tasks |
| GET | /api/tasks/filter?status=PENDING | Filter by status |
| GET | /api/tasks/filter?priority=HIGH | Filter by priority |
| GET | /api/tasks/filter?title=Java&status=PENDING&priority=HIGH | Combined filtering |

## Task Status

- PENDING
- IN_PROGRESS
- COMPLETED

## Task Priority

- LOW
- MEDIUM
- HIGH

## Screenshots

### 1. Task Dashboard

![Task Dashboard](screenshots/dashboard.png)

### 2. Add Task

![Add Task](screenshots/add-task.png)

### 3. Edit Task

![Edit Task](screenshots/edit-task.png)

### 4. Delete Confirmation

![Delete Confirmation](screenshots/delete-confirmation.png)

### 5. Search and Filter

![Search and Filter](screenshots/search-filter.png)

### 6. Responsive Mobile View

![Mobile View](screenshots/mobile-view.png)

## Developer

**Tejasvini Gudade**

Java Full Stack Developer

## Project Purpose

Developed as a full-stack technical assignment to demonstrate REST API development, database integration, frontend development and software development skills.
