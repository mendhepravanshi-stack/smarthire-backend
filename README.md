# SmartHire – Recruitment Management System

SmartHire is a full-stack recruitment management system that connects job seekers and recruiters through a single platform. It provides role-based dashboards for Candidates, Recruiters, and Admin.

## Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- MySQL
- HTML
- CSS
- JavaScript
- REST APIs
- BCrypt Password Encryption

## Features

### Candidate
- User registration and login
- Browse and search jobs
- Apply for jobs
- Track application status
- Manage candidate profile
- Upload and download PDF resume

### Recruiter
- Recruiter registration and login
- Post job vacancies
- View applicants
- Update application status

### Admin
- Admin login
- View total registered users
- View total posted jobs
- Manage and view user information
- View posted jobs

## Project Structure

- `controller` – REST API controllers
- `entity` – Database entities
- `repository` – Data access layer
- `service` – Business logic
- `config` – Application configuration
- `static` – HTML, CSS and JavaScript files

## How to Run the Project

1. Clone or download this repository.
2. Create a MySQL database named `smarthire`.
3. Configure your MySQL credentials in `application.properties`.
4. Open the project in IntelliJ IDEA or Eclipse.
5. Run `SmarthireApplication.java`.
6. Open `http://localhost:8080/login.html` in your browser.

## Author

Developed as a Full-Stack Java Development Portfolio Project.