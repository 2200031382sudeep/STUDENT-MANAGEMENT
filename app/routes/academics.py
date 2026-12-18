from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.database import get_db
from app.dependencies import get_current_user, require_roles
from app.models import Attendance, Course, Department, Enrollment, Mark, Role, Student, Teacher, User
from app.schemas import AttendanceCreate, CourseCreate, EnrollmentCreate, MarkCreate

router = APIRouter(prefix="/api", tags=["Academics"])


@router.get("/courses")
def list_courses(search: str = "", page: int = 1, size: int = 20, db: Session = Depends(get_db), _: User = Depends(get_current_user)):
    query = select(Course)
    if search:
        pattern = f"%{search}%"
        query = query.where((Course.code.ilike(pattern)) | (Course.name.ilike(pattern)))
    total = len(db.scalars(query).all())
    courses = db.scalars(query.offset((page - 1) * size).limit(size)).all()
    return {"items": courses, "total": total, "page": page, "size": size}


@router.post("/courses", response_model=None, status_code=status.HTTP_201_CREATED)
def create_course(payload: CourseCreate, db: Session = Depends(get_db), _: User = Depends(require_roles(Role.ADMIN, Role.HOD))):
    if not db.get(Department, payload.department_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Department not found")
    if db.scalar(select(Course).where(Course.code == payload.code.upper())):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Course code already exists")
    if payload.teacher_id and not db.get(Teacher, payload.teacher_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Teacher not found")
    course = Course(code=payload.code.upper(), name=payload.name, credits=payload.credits, capacity=payload.capacity, department_id=payload.department_id, teacher_id=payload.teacher_id)
    db.add(course)
    db.commit()
    db.refresh(course)
    return course


@router.post("/enrollments", status_code=status.HTTP_201_CREATED)
def enroll(payload: EnrollmentCreate, db: Session = Depends(get_db), _: User = Depends(require_roles(Role.ADMIN, Role.HOD, Role.STUDENT))):
    student = db.get(Student, payload.student_id)
    course = db.get(Course, payload.course_id)
    if not student or not course:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Student or course not found")
    current = db.scalar(select(Enrollment).where(Enrollment.student_id == payload.student_id, Enrollment.course_id == payload.course_id))
    if current:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Student is already enrolled")
    count = len(db.scalars(select(Enrollment).where(Enrollment.course_id == payload.course_id)).all())
    if count >= course.capacity:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Course capacity reached")
    enrollment = Enrollment(student_id=payload.student_id, course_id=payload.course_id)
    db.add(enrollment)
    db.commit()
    db.refresh(enrollment)
    return enrollment


@router.get("/attendance")
def attendance(student_id: int | None = None, course_id: int | None = None, db: Session = Depends(get_db), _: User = Depends(get_current_user)):
    query = select(Attendance)
    if student_id:
        query = query.where(Attendance.student_id == student_id)
    if course_id:
        query = query.where(Attendance.course_id == course_id)
    return db.scalars(query.order_by(Attendance.attendance_date.desc())).all()


@router.post("/attendance", status_code=status.HTTP_201_CREATED)
def record_attendance(payload: AttendanceCreate, db: Session = Depends(get_db), _: User = Depends(require_roles(Role.ADMIN, Role.HOD, Role.TEACHER))):
    if not db.get(Student, payload.student_id) or not db.get(Course, payload.course_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Student or course not found")
    record = db.scalar(select(Attendance).where(
        Attendance.student_id == payload.student_id,
        Attendance.course_id == payload.course_id,
        Attendance.attendance_date == payload.attendance_date,
    ))
    if record:
        record.status = payload.status
    else:
        record = Attendance(**payload.model_dump())
        db.add(record)
    db.commit()
    db.refresh(record)
    return record


@router.get("/marks")
def marks(student_id: int | None = None, course_id: int | None = None, db: Session = Depends(get_db), _: User = Depends(get_current_user)):
    query = select(Mark)
    if student_id:
        query = query.where(Mark.student_id == student_id)
    if course_id:
        query = query.where(Mark.course_id == course_id)
    return db.scalars(query).all()


@router.post("/marks", status_code=status.HTTP_201_CREATED)
def record_marks(payload: MarkCreate, db: Session = Depends(get_db), _: User = Depends(require_roles(Role.ADMIN, Role.HOD, Role.TEACHER))):
    if not db.get(Student, payload.student_id) or not db.get(Course, payload.course_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Student or course not found")
    record = db.scalar(select(Mark).where(Mark.student_id == payload.student_id, Mark.course_id == payload.course_id))
    if record:
        record.internal_marks = payload.internal_marks
        record.final_marks = payload.final_marks
    else:
        record = Mark(**payload.model_dump())
        db.add(record)
    db.commit()
    db.refresh(record)
    return record
