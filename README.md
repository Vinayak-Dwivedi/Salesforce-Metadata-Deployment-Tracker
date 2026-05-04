# Salesforce Metadata Deployment Tracker

A full-stack DevSecOps deployment tracker built with **Spring Boot 3**, **React.js**, **PostgreSQL**, **Docker**, and **Jenkins**. Mirrors AutoRABIT's metadata-deployment domain with microservices architecture.

## Architecture

| Service              | Port | Description                                |
|----------------------|------|--------------------------------------------|
| API Gateway          | 8080 | Spring Cloud Gateway — routing & JWT       |
| Auth Service         | 8081 | JWT authentication, RBAC (Admin/Dev/Viewer)|
| Deployment Service   | 8082 | Metadata deployments, versioning, rollback |
| Audit Service        | 8083 | Audit logging for all system events        |
| Notification Service | 8084 | User notifications with read/unread        |
| React Frontend       | 3000 | Premium dark-themed SPA                    |

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Security 6, Spring Data JPA
- **Frontend:** React 18, Vite, Chart.js, Axios
- **Database:** PostgreSQL 15 (database-per-service)
- **DevOps:** Docker, Docker Compose, Jenkins
- **Security:** JWT (access + refresh tokens), BCrypt, RBAC
- **Docs:** OpenAPI 3.0 / Swagger UI

## Quick Start

```bash
# Clone the repository
git clone <repo-url> && cd salesforce-deployment-tracker

# Start all services with Docker Compose
docker-compose up --build

# Access the application
# Frontend:  http://localhost:3000
# Gateway:   http://localhost:8080
# Swagger:   http://localhost:8082/swagger-ui.html
```

## API Endpoints

### Auth Service
| Method | Path                 | Description            |
|--------|----------------------|------------------------|
| POST   | /api/auth/register   | Register new user      |
| POST   | /api/auth/login      | Login & get JWT        |
| POST   | /api/auth/refresh    | Refresh access token   |
| GET    | /api/auth/me         | Current user profile   |

### Deployment Service
| Method | Path                              | Description              |
|--------|-----------------------------------|--------------------------|
| POST   | /api/deployments                  | Create deployment        |
| GET    | /api/deployments                  | List deployments         |
| GET    | /api/deployments/{id}             | Get deployment detail    |
| PUT    | /api/deployments/{id}/status      | Update status            |
| POST   | /api/deployments/{id}/rollback    | Trigger rollback         |
| GET    | /api/deployments/{id}/versions    | Get metadata versions    |

### Audit Service
| Method | Path             | Description        |
|--------|------------------|--------------------|
| POST   | /api/audit/logs  | Create audit log   |
| GET    | /api/audit/logs  | List audit logs    |

### Notification Service
| Method | Path                           | Description          |
|--------|--------------------------------|----------------------|
| POST   | /api/notifications             | Create notification  |
| GET    | /api/notifications             | Get notifications    |
| PATCH  | /api/notifications/{id}/read   | Mark as read         |

## Git Flow

- `main` — Production-ready code
- `develop` — Integration branch
- `feature/*` — Feature branches
- `release/*` — Release candidates
- `hotfix/*` — Production fixes

## License

MIT
