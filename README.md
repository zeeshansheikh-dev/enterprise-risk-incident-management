# Enterprise Risk & Incident Management System (ERIMS)

[![ERIMS Backend CI](https://github.com/zeeshansheikh-dev/enterprise-risk-incident-management/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/zeeshansheikh-dev/enterprise-risk-incident-management/actions/workflows/backend-ci.yml)

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Security](https://img.shields.io/badge/Security-JWT-red)
![API](https://img.shields.io/badge/API-REST-blue)
![Tests](https://img.shields.io/badge/Unit%20Tests-15%20Passed-brightgreen)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

## Project Overview

ERIMS is an enterprise web application designed to help organizations
identify, assess, monitor and mitigate operational risks, manage incidents,
track compliance controls and maintain audit records through a centralized
platform.

The application follows a layered architecture with RESTful APIs,
JWT-based authentication and role-based access control.

## Key Features

| Module | Functionality |
|---|---|
| Dashboard | Centralized risk and incident monitoring |
| Risk Management | Risk assessment, scoring and 5x5 risk heatmap |
| Incident Management | Incident reporting, assignment and lifecycle tracking |
| Mitigation Tasks | Task assignment, prioritization and progress tracking |
| Compliance | Compliance control monitoring and review |
| Audit Logs | User activity and system action tracking |
| User Management | User administration and role-based permissions |
| Authentication | JWT-based authentication and authorization |

## Technology Stack

### Backend

- Java 17
- Spring Boot 3.3.5
- Spring Security
- Spring Data JPA
- Hibernate
- Maven
- JWT Authentication
- Swagger / OpenAPI

### Frontend

- HTML5
- CSS3
- JavaScript
- REST API Integration

### Database

- MySQL

### Testing and Development

- JUnit 5
- Git and GitHub
- MySQL Workbench
- Swagger UI

## System Architecture

ERIMS follows a layered architecture with containerized services,
JWT authentication and role-based access control.

```mermaid
flowchart TD
    U["Admin / Manager / Employee"]

    subgraph Docker["Docker Compose Environment"]
        N["Nginx Reverse Proxy"]
        F["HTML / CSS / JavaScript Frontend"]
        S["Spring Security - JWT and RBAC"]
        C["REST API Controllers"]
        B["Business Logic Services"]
        R["Spring Data JPA Repositories"]
        D[("MySQL 8.4")]
        V[("Persistent Docker Volume")]

        N --> F
        N -->|REST API| S
        S --> C
        C --> B
        B --> R
        R --> D
        D --- V
    end

    U -->|HTTP Port 5501| N

    classDef frontend fill:#dbeafe,stroke:#2563eb,color:#111827
    classDef backend fill:#dcfce7,stroke:#16a34a,color:#111827
    classDef database fill:#fef3c7,stroke:#d97706,color:#111827

    class F,N frontend
    class S,C,B,R backend
    class D,V database
```

### Architecture Layers

| Layer | Responsibility |
|---|---|
| Presentation | Web interface |
| Reverse Proxy | Frontend hosting and API routing |
| Security | JWT authentication and RBAC |
| Controller | REST API request handling |
| Service | Business logic and validation |
| Repository | Database access using Spring Data JPA |
| Database | Persistent relational data storage |


## Risk Assessment Model

Risk Score = Probability x Impact

Both probability and impact are measured on a scale of 1 to 5.

The resulting risk score ranges from 1 to 25 and is used
to determine the risk level and visualize risks through a heatmap.

## Incident Lifecycle

```mermaid
flowchart LR
    A[Open] --> B[Investigating]
    B --> C[Resolved]
    C --> D[Closed]
```

## Security

- JWT-based authentication
- Role-based access control
- Password hashing
- Protected REST endpoints
- Environment-based credential configuration
- Audit logging
- Centralized exception handling

## Project Structure

```text
enterprise-risk-incident-management/
|-- erims-backend/
|   |-- erims/
|       |-- src/main/java/
|       |-- src/main/resources/
|       |-- src/test/java/
|       |-- pom.xml
|-- erims-frontend/
|   |-- css/
|   |-- js/
|   |-- pages/
|   |-- index.html
|-- .gitignore
|-- README.md
```

## Getting Started

### Prerequisites

- JDK 17 or compatible version
- Apache Maven
- MySQL Server
- Python 3
- Git

### Clone the Repository

```bash
git clone https://github.com/zeeshansheikh-dev/enterprise-risk-incident-management.git
cd enterprise-risk-incident-management
```

### Environment Variables

Configure the following environment variables before starting the backend.

| Variable | Description |
|---|---|
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| DB_URL | Optional custom database connection URL |
| JWT_SECRET | Secure JWT signing secret |
| ADMIN_USERNAME | Initial administrator username |
| ADMIN_EMAIL | Initial administrator email |
| ADMIN_PASSWORD | Initial administrator password |

Never commit actual credentials to version control.

### Start the Backend

```bash
cd erims-backend/erims
mvn spring-boot:run
```

Backend URL: http://localhost:8080

### Start the Frontend

Open a separate terminal from the repository root.

```bash
cd erims-frontend
python -m http.server 5500 --bind 127.0.0.1
```

Frontend URL: http://localhost:5500

## API Documentation

Swagger UI is available after starting the backend.

http://localhost:8080/swagger-ui.html

Protected endpoints require a valid JWT authentication token.

## Automated Testing

```bash
cd erims-backend/erims
mvn test
```

Latest verified unit test results:

| Test Suite | Tests | Status |
|---|---:|---|
| Risk Scoring | 13 | Passed |
| Status Transitions | 2 | Passed |
| Total | 15 | Passed |

## Future Enhancements

- Email notifications
- Advanced reporting and analytics
- Docker containerization
- Cloud deployment
- CI/CD integration
- Expanded integration testing

## Academic Context

Developed as a Master of Computer Applications (MCA)
major project at St Joseph Engineering College, Mangaluru.

## Developer

Zeeshan Sheikh

- GitHub: https://github.com/zeeshansheikh-dev
- LinkedIn: https://www.linkedin.com/in/zeeshan-sheikh-1a57b5282

---

Enterprise Risk & Incident Management System

## Application Screenshots

### Dashboard
Centralized monitoring with risk indicators, a 5x5 risk heatmap and recent activities.

![Dashboard](screenshots/dashboard.png)

### Risk Management
Risk registration, assessment, scoring and severity classification.

![Risk Management](screenshots/risks.png)

### Incident Management
Incident reporting, investigator assignment and lifecycle tracking.

![Incident Management](screenshots/incidents.png)

### Mitigation Tasks
Risk-linked tasks, priorities, deadlines and progress tracking.

![Mitigation Tasks](screenshots/tasks.png)

### Compliance Management
Organizational policy monitoring and compliance control tracking.

![Compliance Management](screenshots/compliance.png)

### User Management
User administration and role-based access management.

![User Management](screenshots/users.png)

### Audit Logs
Activity monitoring, filtering and CSV export.

![Audit Logs](screenshots/audit.png)

### Secure Login

![Login](screenshots/login.png)

### Swagger API Documentation

![Swagger](screenshots/swagger.png)



## Docker Deployment

ERIMS supports containerized deployment using Docker Compose.

### Architecture

| Service | Technology | Port |
|---|---|---|
| Frontend | Nginx, HTML, CSS, JavaScript | 5501 |
| Backend | Java 17, Spring Boot | 8080 (internal) |
| Database | MySQL 8.4 | 3306 (internal) |

### Prerequisites

- Docker Desktop
- Docker Compose
- Git

### Quick Start

Clone the repository:

```bash
git clone https://github.com/zeeshansheikh-dev/enterprise-risk-incident-management.git
cd enterprise-risk-incident-management
```

Create the environment configuration:

```bash
cp .env.example .env
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Edit the `.env` file and replace all placeholder credentials with strong, unique values.

Build and start the application:

```bash
docker compose up -d --build
```

Access the application:

- Web application: http://localhost:5501
- Administrator email: admin@erims.local
- Password: Administrator password configured in `.env` during initial database setup.

### Container Management

```bash
docker compose ps
docker compose logs -f backend
docker compose restart
docker compose down
```

Database records are retained in a persistent Docker volume when containers are stopped normally.

### Security

- JWT-based authentication
- BCrypt password hashing
- Role-based access control
- Environment-based credential configuration
- Restricted CORS configuration
- Internal backend and database networking
- Nginx reverse proxy

The actual `.env` file must never be committed to version control.

This Docker configuration is intended for local development and demonstration. Production deployment requires additional security hardening and HTTPS.

