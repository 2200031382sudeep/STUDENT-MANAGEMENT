# Student Management System

A production-style university ERP for managing students, teachers, departments, courses, attendance, marks, performance analytics, and CSV reporting.

## Live features

- Admin, HOD, teacher, and student JWT authentication
- Student registration and profile records
- Department and course management
- Student enrollment with course capacity validation
- Attendance recording and attendance summaries
- Internal and final mark recording with grade totals
- Role-based API authorization
- Search, filtering, and pagination
- Dashboard analytics
- CSV student report export
- Professional responsive dashboard

## Original project preservation

The repository previously contained a Spring Boot/MySQL university ERP with:

- Login and password-reset flows
- Department, student, teacher, and HOD management
- Course and timetable administration
- Attendance and internal marks
- Certificate requests
- Role-specific HTML dashboards

The Python implementation preserves these useful domain concepts while replacing plaintext authentication and unauthorized endpoints with FastAPI, JWT, password hashing, and role checks. The original Java application remains under `university-erp/` as a legacy reference and is not used by the Python deployment.

## Technology stack

- Python 3.11
- FastAPI
- SQLAlchemy 2.0
- Pydantic 2
- JWT authentication
- SQLite for local development
- MySQL and PostgreSQL-compatible SQLAlchemy configuration
- Alembic migrations
- Bootstrap 5 and vanilla JavaScript
- Pytest
- Docker and Docker Compose
- GitHub Actions
- Render

## Architecture

```text
app/
  main.py              FastAPI application and lifespan setup
  config.py            Environment configuration
  database.py          SQLAlchemy engine and session factory
  models.py            User, department, student, teacher, course entities
  schemas.py           Pydantic request and response models
  security.py          Password hashing and JWT functions
  dependencies.py      Authentication and RBAC dependencies
  seed.py              Development demo data
  routes/
    auth.py            Login, registration, current user
    admin.py           Dashboard and administration
    academics.py       Courses, enrollment, attendance, marks
    reports.py         CSV and analytics reports
  static/              Responsive SPA frontend
tests/
alembic/
university-erp/        Existing Java legacy implementation
```

## Quick start

### Local Python

```powershell
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
copy .env.example .env
uvicorn app.main:app --reload
```

Open:

- Application: http://127.0.0.1:8000
- Swagger: http://127.0.0.1:8000/docs

Development accounts are seeded automatically:

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin123 |
| HOD | hod | hod123 |
| Teacher | teacher | teacher123 |
| Student | student | student123 |

Change or disable these credentials before exposing the application publicly.

### Docker Compose with MySQL

```powershell
docker compose up --build
```

The Compose MySQL service is exposed on `3306`, and the application is exposed on `8000`.

### Database configuration

Set `DATABASE_URL` using SQLAlchemy URL syntax:

```ini
# SQLite
DATABASE_URL=sqlite:///./student_management.db

# MySQL
DATABASE_URL=mysql+pymysql://user:password@host:3306/student_management

# PostgreSQL
DATABASE_URL=postgresql://user:password@host:5432/student_management
```

MySQL and PostgreSQL URLs are supported. `postgres://` is normalized automatically.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/login` | JWT login |
| POST | `/api/auth/register` | Public student registration |
| GET | `/api/auth/me` | Current authenticated user |
| GET | `/api/dashboard` | Dashboard counts |
| GET/POST | `/api/departments` | List/create departments |
| GET/POST | `/api/students` | Search/paginate/create students |
| DELETE | `/api/students/{student_id}` | Delete a student |
| POST | `/api/teachers` | Create a teacher |
| GET/POST | `/api/courses` | List/create courses |
| POST | `/api/enrollments` | Enroll a student |
| GET/POST | `/api/attendance` | Read or record attendance |
| GET/POST | `/api/marks` | Read or record marks |
| GET | `/api/reports/students.csv` | Export student CSV |
| GET | `/api/reports/performance` | Course and attendance analytics |

## Testing

```powershell
pytest -q
```

Tests cover login, invalid credentials, JWT `/me`, department validation, student registration, search/pagination, role authorization, attendance, marks, and CSV output.

## Render deployment

1. Push this repository to GitHub.
2. Create a Render Web Service from the repository.
3. Render reads `render.yaml`, or use:
   - Build: `pip install -r requirements.txt`
   - Start: `uvicorn app.main:app --host 0.0.0.0 --port $PORT`
4. Set `DATABASE_URL` to an available PostgreSQL/MySQL connection URL.
5. Set a strong `SECRET_KEY`.
6. Set `CORS_ORIGINS` to the deployed frontend origin if cross-origin access is needed.

## Security notes

- Passwords are stored using PBKDF2-SHA256 with a unique salt.
- JWTs are signed and expire.
- Protected routes require bearer authentication.
- Admin/HOD/teacher/student actions use role checks.
- Database credentials must come from environment variables.
- Production CORS and demo accounts should be restricted.

## Remaining work

- Run an initial Alembic revision against each target database.
- Add PDF report generation if required beyond CSV.
- Add password-reset delivery through an external email provider.
- Add assignment and timetable models from the legacy ERP.
- Add persistent production logging and monitoring.
