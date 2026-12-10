# Event Management & Registration Platform

A multi-tenant full-stack web application built with **Java 17, Spring Boot 3.4.5, Spring Data JPA, MySQL, Thymeleaf, and Bootstrap 5** that enables organizations to create events, customize no-code landing pages, build dynamic registration forms, manage free ticket categories, and track participant registrations.

---

## Tech Stack
- **Backend:** Java 17, Spring Boot (Spring Web, Spring Data JPA, JavaMailSender)
- **Frontend:** Thymeleaf, HTML5, CSS3, Bootstrap 5
- **Database:** MySQL 8
- **Authentication & Security:** Session-based authentication (`HttpSession`), SHA-256 password hashing, and strict server-side multi-tenant ownership checks (`event.organization.id == session.orgId`).

---

## Database Schema (ER Overview)

