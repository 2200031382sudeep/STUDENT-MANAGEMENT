import pytest
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

from app.database import Base, get_db
from app.main import app


@pytest.fixture()
def client():
    engine = create_engine(
        "sqlite://",
        connect_args={"check_same_thread": False},
        poolclass=StaticPool,
    )
    TestingSession = sessionmaker(bind=engine, expire_on_commit=False)
    Base.metadata.create_all(bind=engine)

    def override_db():
        with TestingSession() as db:
            yield db

    app.dependency_overrides[get_db] = override_db
    with TestingSession() as db:
        from app.seed import seed_database
        seed_database(db)
    with TestClient(app) as test_client:
        yield test_client
    app.dependency_overrides.clear()


def login(client, username="admin", password="admin123"):
    response = client.post("/api/auth/login", json={"username": username, "password": password})
    assert response.status_code == 200
    return response.json()["access_token"]


def auth(token):
    return {"Authorization": f"Bearer {token}"}


def test_login_success(client):
    response = client.post("/api/auth/login", json={"username": "admin", "password": "admin123"})
    assert response.status_code == 200
    assert response.json()["role"] == "ADMIN"
    assert response.json()["access_token"]


def test_login_rejects_invalid_password(client):
    response = client.post("/api/auth/login", json={"username": "admin", "password": "wrong-password"})
    assert response.status_code == 401


def test_me_requires_valid_token(client):
    assert client.get("/api/auth/me").status_code == 401
    token = login(client)
    response = client.get("/api/auth/me", headers=auth(token))
    assert response.status_code == 200
    assert response.json()["username"] == "admin"


def test_department_crud_and_duplicate_validation(client):
    token = login(client)
    response = client.post("/api/departments", headers=auth(token), json={"code": "ME", "name": "Mechanical Engineering"})
    assert response.status_code == 201
    duplicate = client.post("/api/departments", headers=auth(token), json={"code": "ME", "name": "Mechanical Engineering"})
    assert duplicate.status_code == 409


def test_student_registration_and_invalid_department(client):
    token = login(client)
    payload = {
        "username": "student2",
        "email": "student2@example.com",
        "password": "secure123",
        "first_name": "Pat",
        "last_name": "Lee",
        "enrollment_number": "STU-2026-002",
        "department_id": 1,
    }
    response = client.post("/api/students", headers=auth(token), json=payload)
    assert response.status_code == 201
    bad = client.post("/api/students", headers=auth(token), json={**payload, "username": "student3", "email": "student3@example.com", "department_id": 999})
    assert bad.status_code == 404


def test_student_search_pagination(client):
    token = login(client)
    response = client.get("/api/students?search=Sam&page=1&size=10", headers=auth(token))
    assert response.status_code == 200
    assert response.json()["total"] >= 1


def test_teacher_cannot_create_department(client):
    token = login(client, "teacher", "teacher123")
    response = client.post("/api/departments", headers=auth(token), json={"code": "ME", "name": "Mechanical Engineering"})
    assert response.status_code == 403


def test_attendance_marks_and_csv_report(client):
    token = login(client)
    attendance = client.post("/api/attendance", headers=auth(token), json={
        "student_id": 1,
        "course_id": 1,
        "attendance_date": "2026-12-18",
        "status": "PRESENT",
    })
    assert attendance.status_code == 201
    marks = client.post("/api/marks", headers=auth(token), json={
        "student_id": 1,
        "course_id": 1,
        "internal_marks": 36,
        "final_marks": 52,
    })
    assert marks.status_code == 201
    report = client.get("/api/reports/students.csv", headers=auth(token))
    assert report.status_code == 200
    assert "text/csv" in report.headers["content-type"]
