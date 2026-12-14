# TaskManager

A team task and project management API built with **Java 21** and **Spring Boot** as a hands-on learning project.

> **Status:** In development (domain model, business rules, and exception handling structured; web layer and security planned).

---

## Core Ideas

- **Projects & Teams:** Users can create projects and manage members with role-based permissions (`OWNER`, `ADMIN`, and `MEMBER`).
- **Tasks:** Task tracking linked to projects and members, with a status workflow (`TODO`, `DOING`, `DONE`).
- **Comments:** Project members can comment on tasks to track progress and discussions.
- **Service-Layer Authorization:** Rules defining who can edit projects, add/remove members, and update or delete tasks and comments.
- **Clean Layering:** Separation between JPA entities, validated `record` DTOs, mappers, repositories, services, and global exception handling (`@RestControllerAdvice`).

---

## Tech Stack

- Java 21
- Spring Boot 3.5 (Web, Data JPA, Validation)
- PostgreSQL
- Lombok
- SpringDoc OpenAPI (Swagger)

---

## Upcoming Features (Roadmap)

- [ ] **REST Controllers & Docs:** Expose HTTP endpoints and interactive documentation via Swagger/OpenAPI.
- [ ] **Authentication & Security:** Add Spring Security with JWT authentication and password hashing (`BCrypt`).
- [ ] **Transactions & Data Integrity:** Apply `@Transactional` to multi-step operations and handle cascading deletes properly.
- [ ] **Pagination & Filtering:** Paginated responses and filtering for projects and tasks by user/member.
- [ ] **Automated Tests:** Unit tests for service/permission rules and integration tests for API endpoints.
- [ ] **Database Migrations:** Version-controlled schema management with Flyway or Liquibase.
