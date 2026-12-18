from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import func, select
from sqlalchemy.orm import Session

from app.database import get_db
from app.dependencies import get_current_user, require_roles
from app.models import Attendance, Course, Department, Enrollment, Mark, Role, Student, Teacher, User
from app.schemas import CourseCreate, DepartmentCreate, StudentRegistration, TeacherCreate
from app.security import hash_password

router = APIRouter(prefix="/api", tags=["Administration"])
admin_only = require_roles(Role.ADMIN)
management_roles = require_roles(Role.ADMIN, Role.HOD)


@router.get("/dashboard")
def dashboard(db: Session = Depends(get_db), _: User = Depends(require_roles(Role.ADMIN, Role.HOD, Role.TEACHER, Role.STUDENT))):
    return {
        "students": db.scalar(select(func.count(Student.id))) or 0,
        "teachers": db.scalar(select(func.count(Teacher.id))) or 0,
        "departments": db.scalar(select(func.count(Department.id))) or 0,
        "courses": db.scalar(select(func.count(Course.id))) or 0,
        "enrollments": db.scalar(select(func.count(Enrollment.id))) or 0,
        "attendance_records": db.scalar(select(func.count(Attendance.id))) or 0,
        "average_marks": round(db.scalar(select(func.avg(Mark.internal_marks + Mark.final_marks))) or 0, 2),
    }


@router.get("/departments")
def list_departments(db: Session = Depends(get_db), _: User = Depends(get_current_user)):
    return db.scalars(select(Department).order_by(Department.name)).all()


@router.post("/departments", status_code=status.HTTP_201_CREATED)
def create_department(payload: DepartmentCreate, db: Session = Depends(get_db), _: User = Depends(management_roles)):
    if db.scalar(select(Department).where((Department.code == payload.code.upper()) | (Department.name == payload.name))):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Department code or name already exists")
    department = Department(code=payload.code.upper(), name=payload.name)
    db.add(department)
    db.commit()
    db.refresh(department)
    return department


@router.get("/students")
def list_students(search: str = "", page: int = 1, size: int = 20, department_id: int | None = None, db: Session = Depends(get_db), _: User = Depends(management_roles)):
    query = select(Student).join(User)
    if search:
        pattern = f"%{search}%"
        query = query.where(
            (Student.first_name.ilike(pattern))
            | (Student.last_name.ilike(pattern))
            | (Student.enrollment_number.ilike(pattern))
            | (User.username.ilike(pattern))
        )
    if department_id:
        query = query.where(Student.department_id == department_id)
    total = len(db.scalars(query).all())
    students = db.scalars(query.offset((page - 1) * size).limit(size)).all()
    items = [{
        "id": student.id,
        "user_id": student.user_id,
        "username": student.user.username,
        "email": student.user.email,
        "enrollment_number": student.enrollment_number,
        "first_name": student.first_name,
        "last_name": student.last_name,
        "department_id": student.department_id,
    } for student in students]
    return {"items": items, "total": total, "page": page, "size": size}


@router.post("/students", status_code=status.HTTP_201_CREATED)
def create_student(payload: StudentRegistration, db: Session = Depends(get_db), _: User = Depends(management_roles)):
    if db.scalar(select(User).where((User.username == payload.username) | (User.email == payload.email))):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Username or email already exists")
    if not db.get(Department, payload.department_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Department not found")
    user = User(username=payload.username, email=payload.email, password_hash=hash_password(payload.password), role=Role.STUDENT.value)
    db.add(user)
    db.flush()
    student = Student(
        user_id=user.id,
        department_id=payload.department_id,
        enrollment_number=payload.enrollment_number,
        first_name=payload.first_name,
        last_name=payload.last_name,
    )
    db.add(student)
    db.commit()
    db.refresh(student)
    return {"id": student.id, "username": user.username, "email": user.email, "enrollment_number": student.enrollment_number, "first_name": student.first_name, "last_name": student.last_name, "department_id": student.department_id}


@router.delete("/students/{student_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_student(student_id: int, db: Session = Depends(get_db), _: User = Depends(management_roles)):
    student = db.get(Student, student_id)
    if not student:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Student not found")
    db.delete(student.user)
    db.commit()
    return None


@router.post("/teachers", status_code=status.HTTP_201_CREATED)
def create_teacher(payload: TeacherCreate, db: Session = Depends(get_db), _: User = Depends(management_roles)):
    if db.scalar(select(User).where((User.username == payload.username) | (User.email == payload.email))):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Username or email already exists")
    if not db.get(Department, payload.department_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Department not found")
    user = User(username=payload.username, email=payload.email, password_hash=hash_password(payload.password), role=Role.TEACHER.value)
    db.add(user)
    db.flush()
    teacher = Teacher(user_id=user.id, department_id=payload.department_id, employee_id=payload.employee_id, first_name=payload.first_name, last_name=payload.last_name)
    db.add(teacher)
    db.commit()
    db.refresh(teacher)
    return {"id": teacher.id, "username": user.username, "email": user.email, "employee_id": teacher.employee_id, "first_name": teacher.first_name, "last_name": teacher.last_name, "department_id": teacher.department_id}
