# Academia-Industry Collaboration Portal
### Smart India Hackathon — Problem Statement SIH26044

A production-ready full-stack platform bridging Students, Industry, Academicians, Institutions, and Admins to close the skill gap, accelerate placements, and foster research collaboration.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 18, Vite, React Router DOM v6, Axios, Bootstrap 5, Recharts |
| Backend | Java 17, Spring Boot 3.2, Spring Security 6, JWT |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL 8 |
| Auth | JWT (Access + Refresh tokens), BCrypt |
| Docs | SpringDoc OpenAPI (Swagger UI) |

---

## Project Structure

```
Industry-X/
├── backend/                    # Spring Boot application
│   ├── src/main/java/com/industryx/portal/
│   │   ├── config/             # Security, Swagger, DataSeeder
│   │   ├── controller/         # REST controllers
│   │   ├── dto/                # Request/Response DTOs
│   │   ├── entity/             # JPA entities
│   │   ├── enums/              # Enum types
│   │   ├── exception/          # Custom exceptions + GlobalExceptionHandler
│   │   ├── repository/         # Spring Data JPA repositories
│   │   ├── security/           # JWT filter, utils
│   │   └── service/            # Service interfaces + implementations
│   └── src/main/resources/
│       └── application.yml
├── frontend/                   # React Vite app
│   ├── src/
│   │   ├── api/                # Axios API modules
│   │   ├── components/         # Reusable components
│   │   ├── context/            # AuthContext, NotificationContext
│   │   ├── hooks/              # useFetch, usePagination
│   │   └── pages/              # auth, student, industry, institution, admin, shared
│   └── package.json
└── database/
    └── schema.sql              # Complete MySQL schema
```

---

## Setup Instructions

### Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8+

---

### Database Setup

```sql
CREATE DATABASE academia_industry_portal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Or run the full schema:
```bash
mysql -u root -p academia_industry_portal < database/schema.sql
```

---

### Backend Setup

1. Configure database in `backend/src/main/resources/application.yml`:
   ```yaml
   spring.datasource.url: jdbc:mysql://localhost:3306/academia_industry_portal
   spring.datasource.username: root
   spring.datasource.password: your_password
   ```

2. Build and run:
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

The backend starts on **http://localhost:8080**  
Swagger UI: **http://localhost:8080/api/swagger-ui.html**

The DataSeeder automatically creates:
- All 5 roles
- 30 skills across categories
- 5 default users (see credentials below)
- Sample assessments with questions
- Sample company with job and internship
- Sample learning programs

---

### Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

The frontend starts on **http://localhost:5173**

---

### Demo Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@portal.com | Admin@123 |
| Student | student@portal.com | Student@123 |
| Industry | industry@portal.com | Industry@123 |
| Academician | faculty@portal.com | Faculty@123 |
| Institution | institution@portal.com | Inst@123 |

---

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Refresh JWT |
| POST | `/api/auth/forgot-password` | Forgot password |
| POST | `/api/auth/reset-password` | Reset password |
| POST | `/api/auth/change-password` | Change password |

### Student
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/student/profile` | Get profile |
| PUT | `/api/student/profile` | Update profile |
| POST | `/api/student/apply/{jobId}` | Apply for job |
| GET | `/api/student/applications` | My applications |
| GET | `/api/student/skill-gap` | Skill gap analysis |
| GET | `/api/student/skill-gap/{jobId}` | Match for specific job |
| GET | `/api/student/public/{token}` | Public portfolio |

### Jobs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/jobs` | All active jobs |
| GET | `/api/jobs/{id}` | Job details |

### Industry
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/industry/jobs` | Post job |
| PUT | `/api/industry/jobs/{id}` | Update job |
| GET | `/api/industry/jobs` | My jobs |
| GET | `/api/industry/applications` | Received applications |
| PATCH | `/api/industry/applications/{id}/status` | Update application status |
| GET | `/api/industry/students` | Search students |

### Assessments
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/assessments` | All assessments |
| GET | `/api/assessments/{id}` | Assessment with questions |
| POST | `/api/assessments/{id}/submit` | Submit answers |
| GET | `/api/assessments/my-results` | My results |

### Analytics
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/analytics/dashboard` | Full analytics data |

### Admin
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/users` | All users |
| PATCH | `/api/admin/users/{id}/toggle` | Enable/disable user |
| PATCH | `/api/admin/companies/{id}/approve` | Approve company |
| GET | `/api/admin/stats` | Platform stats |

---

## Skill Mapping Formula

```
Match % = (Skill Match × 50%) + (Assessment Score × 20%) + (Project Score × 20%) + (Certifications × 10%)
```

| Component | Weight | Calculation |
|-----------|--------|-------------|
| Skill Match | 50% | matched skills / required skills × 100 |
| Assessment Score | 20% | average across all assessment results |
| Project Score | 20% | min(project count × 20, 100) |
| Certification Score | 10% | min(cert count × 25, 100) |

---

## Application Status Workflow

```
APPLIED → UNDER_REVIEW → SHORTLISTED → INTERVIEW_SCHEDULED → SELECTED → OFFER_RELEASED → ACCEPTED/REJECTED
```

---

## Features Implemented

### Backend
- [x] JWT Authentication with refresh tokens
- [x] Role-based access control (5 roles)
- [x] Student profile management
- [x] Skill mapping engine with weighted formula
- [x] MCQ assessment engine with auto-scoring
- [x] Job & internship management
- [x] Application lifecycle tracking
- [x] In-app notification system
- [x] Institution analytics dashboard
- [x] Research collaboration module
- [x] Learning programs & enrollment
- [x] Mentorship management
- [x] Admin panel
- [x] Global exception handling
- [x] Data seeder
- [x] Swagger documentation
- [x] Pagination on all list endpoints

### Frontend
- [x] Landing page
- [x] Login / Register / Forgot Password
- [x] Student Dashboard (stats, matches, applications, assessments)
- [x] Industry Dashboard (jobs, applications, pipeline)
- [x] Institution Dashboard + Analytics (Recharts: bar, line, pie charts)
- [x] Admin Dashboard
- [x] Job Listings (search, filter, apply)
- [x] Learning Programs (browse, enroll)
- [x] Research Collaboration (browse, join)
- [x] Skill Gap Analysis (visual breakdown)
- [x] MCQ Assessment engine (timer, auto-score, result screen)
- [x] Application tracking (status timeline)
- [x] Industry Application management (shortlist, schedule interview, offer)
- [x] Notification center (mark read, unread count)
- [x] JWT auto-refresh interceptor
- [x] Role-based routing & sidebar
- [x] Responsive Bootstrap 5 design

---

## Deployment

### Docker Compose (Production)

```yaml
# docker-compose.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: academia_industry_portal
      MYSQL_ROOT_PASSWORD: rootpass
    ports: ["3306:3306"]
    volumes: [mysql_data:/var/lib/mysql]

  backend:
    build: ./backend
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/academia_industry_portal
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: rootpass
      JWT_SECRET: your-super-secret-jwt-key-must-be-long-enough
    ports: ["8080:8080"]
    depends_on: [mysql]

  frontend:
    build: ./frontend
    ports: ["80:80"]
    depends_on: [backend]

volumes:
  mysql_data:
```

### Build Commands

**Backend:**
```bash
cd backend
mvn clean package -DskipTests
java -jar target/portal-1.0.0.jar
```

**Frontend:**
```bash
cd frontend
npm run build
# Serve dist/ with Nginx or any static server
```

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/academia_industry_portal` | MySQL URL |
| `SPRING_DATASOURCE_USERNAME` | `root` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `root` | DB password |
| `JWT_SECRET` | (see yml) | JWT signing key (min 256-bit) |
| `MAIL_USERNAME` | — | SMTP email for notifications |
| `MAIL_PASSWORD` | — | SMTP app password |
| `FRONTEND_URL` | `http://localhost:5173` | For CORS |
| `VITE_API_URL` | `http://localhost:8080/api` | Frontend API base URL |

---

## ERD Summary

```
users ──< user_roles >── roles
users ──── student_profiles ──< student_skills >── skills
                              ──< projects
                              ──< certificates
                              ──< applications >── job_openings >── company_profiles
                              ──< assessment_results >── assessments ──< questions ──< answers
                              ──< skill_mappings >── job_openings
                              ──< learning_enrollments >── learning_programs
                              ──< mentorships
users ──── academician_profiles
users ──── institution_profiles
users ──── company_profiles ──< job_openings ──< job_required_skills >── skills
users ──< notifications
users ──< research_collaborators >── research_projects
```

---

## SIH Evaluation Checklist

| Requirement | Status |
|-------------|--------|
| Skill Assessment Engine | ✅ MCQ, auto-score, 4 categories |
| Skill Mapping (formula) | ✅ Weighted formula implemented |
| Skill Gap Analysis | ✅ Per-job breakdown with recommendations |
| Internship Management | ✅ Full lifecycle tracking |
| Placement Management | ✅ 8-step application workflow |
| Faculty Development | ✅ FDP programs module |
| Research Collaboration | ✅ Research projects + join |
| Mentorship Programs | ✅ Request/accept workflow |
| Learning Programs | ✅ Training/workshops/hackathons |
| Institution Analytics | ✅ 5 Recharts visualizations |
| RBAC (5 roles) | ✅ JWT + Spring Security |
| Responsive UI | ✅ Bootstrap 5 mobile-first |
| Swagger Docs | ✅ SpringDoc OpenAPI |
| Exception Handling | ✅ GlobalExceptionHandler |
| Pagination | ✅ All list endpoints |
| Data Seeder | ✅ Auto-seeds on startup |
| MySQL Schema | ✅ Full ERD with indexes |

---

*Built for SIH26044 — Academia-Industry Collaboration Portal*
