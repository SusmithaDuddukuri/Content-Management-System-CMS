# Content Management System (CMS)

**Task ID:** JV-MC-001  
**Student Code:** DAS-JV-MC-001  
**Domain:** Media & Content CMS  
**Company:** Data Alcott Systems  
**Internship:** Free Java Full Stack Internship Online  

**Task Link:** https://www.freeinternships.in/java-full-stack-internship/free-java-internship-online-content-management-system-jv-mc-001.php

---

## Project Overview

A complete Content Management System built with **Spring Boot**, **Hibernate/JPA**, **MySQL (or H2 for demo)**, **Spring Security**, and **Thymeleaf**.  

Features content creation, media management, user roles & permissions, and a full publishing workflow (Draft → Pending → Published → Archived / Scheduled).

---

## Technology Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Backend      | Spring Boot 3.2, Spring Security    |
| ORM          | Hibernate / JPA                     |
| Database     | MySQL 8 (or H2 for local demo)      |
| Frontend     | Thymeleaf + custom CSS              |
| Build        | Maven                               |
| Java         | 17                                  |

---

## Features Implemented

### Core
- ✅ User Authentication (Admin, Editor, Author, Contributor)
- ✅ Content Creation (Posts) with rich text area
- ✅ Media Management (Upload, list, delete)
- ✅ Category & Tag Management
- ✅ Publishing Workflow (Draft → Pending → Published → Archived → Scheduled)
- ✅ User Roles & Permissions (Spring Security)
- ✅ Content Search & Filtering by status
- ✅ Dashboard & Analytics (counts by status, authors, comments, media)
- ✅ Content Version History
- ✅ Comment system with moderation (Approve / Spam / Delete)
- ✅ Responsive layout

### Bonus
- Content versioning on every save
- Content scheduling
- Role-based navigation (Users page for Admin only)

---

## Demo Accounts

| Role         | Email                 | Password    |
|--------------|-----------------------|-------------|
| Admin        | admin@cms.com         | admin123    |
| Editor       | editor@cms.com        | editor123   |
| Author       | author@cms.com        | author123   |
| Contributor  | contributor@cms.com   | contrib123  |

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.8+
- (Optional) MySQL 8 for production mode

### Quick Start (H2 in-memory — no MySQL required)

```bash
cd cms-system
mvn spring-boot:run
```

Open: **http://localhost:8080**

Login with any demo account above.

H2 Console (optional): http://localhost:8080/h2-console  
- JDBC URL: `jdbc:h2:mem:cms_db`  
- User: `sa`  
- Password: *(empty)*

### MySQL Mode

1. Create database:
   ```sql
   CREATE DATABASE cms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Edit `src/main/resources/application.properties`:
   - Comment out H2 section
   - Uncomment MySQL section and set username/password
3. Import sample data (optional):
   ```bash
   mysql -u root -p cms_db < cms_db.sql
   ```
4. Run:
   ```bash
   mvn spring-boot:run
   ```

---

## Project Structure

```
src/main/java/com/cms/
├── CmsApplication.java
├── config/          SecurityConfig, WebConfig, DataInitializer
├── controller/      Auth, Content, Category, Tag, Media, Comment, User, Dashboard
├── model/           User, Content, Category, Tag, Media, Comment, ContentVersion, SeoMetadata
├── repository/      JPA repositories
├── service/         Business logic
└── util/            UserRole, ContentStatus, SlugGenerator
src/main/resources/
├── templates/       Thymeleaf pages
├── static/css/      Styles
└── application.properties
```

---

## Publishing Workflow

```
DRAFT  →  PENDING  →  PUBLISHED  →  ARCHIVED
                ↘
              SCHEDULED
```

- **Contributor / Author**: create content as Draft, submit to Pending  
- **Editor / Admin**: review Pending → Publish or Archive  
- **Schedule**: set future publish date (status = SCHEDULED)

---

## Database Schema (main tables)

- `users` – accounts & roles  
- `categories`, `tags`  
- `contents` – posts/pages with status, author, category  
- `content_tags` – many-to-many  
- `media` – uploaded files  
- `comments` – with moderation status  
- `content_versions` – history  
- `seo_metadata`  

---

## Submission Checklist

- [x] Spring Boot project setup  
- [x] Entity classes with relationships  
- [x] Spring Security + 4 roles  
- [x] Content CRUD + workflow  
- [x] Category & Tag management  
- [x] Media upload & library  
- [x] Comment moderation  
- [x] Dashboard analytics  
- [x] Version history  
- [x] Responsive UI  
- [x] Sample data seeder  
- [x] README with setup instructions  

---

## Screenshots

Capture after running:
- Login page  
- Dashboard with stats  
- Content list & editor  
- Workflow page  
- Media library  
- Comments moderation  
- Users (Admin)  

---

## Author

Built as part of the **Free Java Full Stack Internship Online** by Data Alcott Systems / freeinternships.in.

---

*Content is king, but distribution is queen and she wears the pants.* — Jonathan Perelman
