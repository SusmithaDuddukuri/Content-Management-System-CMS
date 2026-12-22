# Content Management System (CMS)

- **Task ID:** Task 3 – Java Full Stack Development
- **Student Code:** DAS015278
- **Company:** Data Alcott Systems
- **Task Link:** www.freeinternships.in/blog/content-management-system
- **GitHub:** https://github.com/SusmithaDuddukuri/Content-Management-System-CMS.git
- **YouTube Demo:** https://youtu.be/Ani0rQeJN4Y?si=DmZQgaapfD7V3uG-
- **Live URL:** https://content-management-system-cms-1850.onrender.com

---

## Project Overview

A complete **Content Management System (CMS)** developed using **Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate, Thymeleaf, and H2/MySQL database support**.

The application provides an organized platform for managing website content, users, categories, tags, media files, comments, and publishing workflows. It includes a responsive dashboard and content management interface for handling different stages of the publishing process.

### Features Implemented

| **Feature**                                 | **Status** |
| ------------------------------------------- | ---------- |
| User Login and Authentication               | ✅          |
| Role-based Access Control                   | ✅          |
| Admin, Editor, Author and Contributor Roles | ✅          |
| Dashboard and Content Statistics            | ✅          |
| Content Creation and Editing                | ✅          |
| Content Listing and Management              | ✅          |
| Category Management (Create, Edit, Delete)  | ✅          |
| Tag Management (Create and Delete)          | ✅          |
| Media Library                               | ✅          |
| Image, PDF and Video File Handling          | ✅          |
| Media Preview and View Functionality        | ✅          |
| Comments Management and Moderation          | ✅          |
| Content Publishing Workflow                 | ✅          |
| Draft Content Management                    | ✅          |
| Pending Review Status                       | ✅          |
| Published Content Management                | ✅          |
| Scheduled Publishing                        | ✅          |
| SEO Management                              | ✅          |
| Responsive User Interface                   | ✅          |

---

## Technology Stack

- **Backend:** Java 17, Spring Boot 3.2.0, Spring MVC
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Database:** H2 (local testing) / MySQL (configuration support)
- **ORM:** Hibernate, Spring Data JPA
- **Security:** Spring Security, Password Encoding, Role-based Authorization
- **Build:** Apache Maven
- **File Handling:** Spring Multipart File Upload, Java NIO
- **Testing:** JUnit 5, Spring Boot Test

---

## Prerequisites

- Java 17+
- Apache Maven 3.8+
- MySQL 8.x (optional – H2 is configured for local testing)
- Git

---

## Quick Start (H2 – No MySQL Needed)

### 1. Clone the repository

```bash
git clone https://github.com/SusmithaDuddukuri/Content-Management-System-CMS-.git
cd Content-Management-System-CMS-
```

### 2. Run the application

```bash
mvn clean install
mvn spring-boot:run
```

### 3. Open the application

[**http://localhost:8080**](http://localhost:8080)

The application uses the configured H2 database for local testing. Sample users and application data are initialized through the DataInitializer.

### Demo Accounts

The application initializes sample user accounts for different roles.

| **Role**    | **Account**                            |
| ----------- | -------------------------------------- |
| Admin       | [admin@cms.com](mailto\:admin@cms.com) |
| Editor      | Check DataInitializer.java             |
| Author      | Check DataInitializer.java             |
| Contributor | Check DataInitializer.java             |

Refer to `DataInitializer.java` for the configured sample account credentials.

---

## MySQL Setup (Optional)

1. Create the database:

```sql
CREATE DATABASE cms_db;
```

2. Open `src/main/resources/application.properties`.

3. Configure your MySQL connection details:

   - Database URL
   - Username
   - Password
   - MySQL JDBC driver

4. Configure Hibernate schema generation as required.

5. Run the application:

```bash
mvn spring-boot:run
```

Note: The project is currently configured for local H2 testing. MySQL must be configured separately before using it as the active database.

---

## Project Structure

```text
src/main/java/com/cms/
├── CmsApplication.java
├── config/
│   ├── SecurityConfig.java
│   └── DataInitializer.java
├── controller/
│   ├── CategoryController.java
│   ├── ContentController.java
│   ├── MediaController.java
│   ├── TagController.java
│   └── UserController.java
├── model/
│   ├── User.java
│   ├── Content.java
│   ├── Category.java
│   ├── Tag.java
│   ├── Media.java
│   └── Comment.java
├── repository/
│   ├── UserRepository.java
│   ├── ContentRepository.java
│   ├── CategoryRepository.java
│   ├── TagRepository.java
│   ├── MediaRepository.java
│   └── CommentRepository.java
└── service/
    ├── CategoryService.java
    ├── TagService.java
    └── MediaService.java

src/main/resources/
├── application.properties
├── templates/
│   ├── categories/
│   ├── contents/
│   ├── media/
│   ├── tags/
│   └── users/
└── static/
    └── css/

src/test/
└── java/com/cms/

Screenshots/
```

---

## How to Run Tests

Run the following command from the project directory:

```bash
mvn clean test
```

This executes the configured automated tests and verifies that the application builds successfully.

---

## Screenshots

Screenshots demonstrating the application's functionality are available in the `Screenshots/` directory.

1. Dashboard
2. Content List
3. Content Editor
4. Categories Management
5. Tags Management
6. Media Library
7. Comments Management
8. SEO Management
9. Publishing Workflow

---

## Learning Outcomes

- Understanding Spring Boot application architecture and MVC design.
- Implementing authentication and role-based access using Spring Security.
- Developing CRUD operations using Spring Data JPA and Hibernate.
- Managing database entities and relationships.
- Building dynamic web pages using Thymeleaf.
- Implementing file upload, storage, and media preview functionality.
- Developing content publishing workflows and status management.
- Debugging application errors and validating backend functionality.
- Writing and executing automated tests using Maven and JUnit.
- Managing project versions and changes using Git and GitHub.

---

## Submission Checklist

- [x] Spring Boot project with controllers, services, repositories and models
- [x] User authentication and role-based access
- [x] Dashboard and content management
- [x] Category and tag management
- [x] Media library and file handling
- [x] Comments management
- [x] SEO management
- [x] Content publishing workflow
- [x] Sample data initializer
- [x] Automated test execution
- [x] README with setup instructions
- [x] Project screenshots
- [x] GitHub push verification
- [x] Demo video link
- [x] Blog post on freeinternships.in
- [x] Live deployment (optional)

---

**Task Link (add in YouTube description and this README):**

https://www.freeinternships.in/java-full-stack-internship/free-java-internship-online-content-management-system-jv-mc-001.php

---

## Project Completion

**Content Management System (CMS) development, feature implementation, debugging, and testing completed as part of Task 3 of the Java Full Stack Development Internship.**
