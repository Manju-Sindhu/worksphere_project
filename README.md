# WorkSphere
Enterprise Project and Task Management System

## Built so far
- GET and POST /api/tasks (Spring Boot)
- Kanban board with task counts
- Login page (design only)

## Tech Stack
Java, Spring Boot, Maven, HTML, CSS, JavaScript

## How to run
.\mvnw.cmd spring-boot:run

Then open http://localhost:8080/login.html
# WorkSphere
Enterprise Project and Task Management System

**Live Demo:** https://worksphere-project-y6x8.onrender.com

> Free hosting: the first load may take about a minute.

## Features
- Login and register
- Role-based dashboards (Admin, Manager, Employee)
- User management (Admin)
- Project management and task assignment with priority and deadline
- Kanban board (To Do, In Progress, Done)
- Reports

## Demo Logins (practice data only)
| Role | Email | Password |
|---|---|---|
| Admin | admin@test.com | test12345 |
| Manager | manager@test.com | test12345 |
| Employee | employee@test.com | test12345 |

## Tech Stack
Java 17, Spring Boot, Maven, HTML, CSS, JavaScript, Docker, Render

## How to Run
```
.\mvnw.cmd spring-boot:run
```
Then open http://localhost:8080/login.html

## Documents
- [Project Planning](PLANNING.md)
- [Database Design](DESIGN.md)
- [Wireframes](wireframes)
- [Postman Screenshots](postman)

## Note
Data is stored in memory and resets when the server restarts. Database integration is planned next.
