from sqlalchemy import select
from sqlalchemy.orm import Session

from app.models import Course, Department, Role, Student, Teacher, User
from app.security import hash_password


def seed_database(db: Session) -> None:
    if db.scalar(select(User).limit(1)):
        return

    cse = Department(code="CSE", name="Computer Science and Engineering")
    ece = Department(code="ECE", name="Electronics and Communication Engineering")
    db.add_all([cse, ece])
    db.flush()

    admin = User(username="admin", email="admin@student.local", password_hash=hash_password("admin123"), role=Role.ADMIN.value)
    hod = User(username="hod", email="hod@student.local", password_hash=hash_password("hod123"), role=Role.HOD.value)
    teacher = User(username="teacher", email="teacher@student.local", password_hash=hash_password("teacher123"), role=Role.TEACHER.value)
    student = User(username="student", email="student@student.local", password_hash=hash_password("student123"), role=Role.STUDENT.value)
    db.add_all([admin, hod, teacher, student])
    db.flush()

    teacher_profile = Teacher(
        user_id=teacher.id,
        department_id=cse.id,
        employee_id="EMP-001",
        first_name="Alex",
        last_name="Morgan",
    )
    student_profile = Student(
        user_id=student.id,
        department_id=cse.id,
        enrollment_number="STU-2026-001",
        first_name="Sam",
        last_name="Taylor",
    )
    db.add_all([teacher_profile, student_profile])
    db.flush()

    db.add_all([
        Course(code="CS101", name="Introduction to Programming", credits=4, capacity=60, department_id=cse.id, teacher_id=teacher_profile.id),
        Course(code="CS202", name="Database Management Systems", credits=4, capacity=45, department_id=cse.id, teacher_id=teacher_profile.id),
        Course(code="EC101", name="Digital Electronics", credits=3, capacity=40, department_id=ece.id),
    ])
    db.commit()
