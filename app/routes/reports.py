from fastapi import APIRouter, Depends
from fastapi.responses import StreamingResponse
from sqlalchemy import func, select
from sqlalchemy.orm import Session
from io import StringIO
import csv

from app.database import get_db
from app.dependencies import require_roles
from app.models import Attendance, Course, Mark, Role, Student, User

router = APIRouter(prefix="/api/reports", tags=["Reports"])
management_roles = require_roles(Role.ADMIN, Role.HOD)


@router.get("/students.csv")
def export_students(db: Session = Depends(get_db), _: User = Depends(management_roles)):
    output = StringIO()
    writer = csv.writer(output)
    writer.writerow(["ID", "Enrollment", "First Name", "Last Name", "Department ID", "Username", "Email"])
    for student in db.scalars(select(Student).join(User)).all():
        writer.writerow([student.id, student.enrollment_number, student.first_name, student.last_name, student.department_id, student.user.username, student.user.email])
    output.seek(0)
    return StreamingResponse(iter([output.getvalue()]), media_type="text/csv", headers={"Content-Disposition": "attachment; filename=students.csv"})


@router.get("/performance")
def performance(db: Session = Depends(get_db), _: User = Depends(management_roles)):
    course_rows = db.execute(
        select(Course.name, func.avg(Mark.internal_marks + Mark.final_marks))
        .join(Mark, Mark.course_id == Course.id)
        .group_by(Course.id, Course.name)
        .order_by(Course.name)
    ).all()
    attendance_rows = db.execute(
        select(Attendance.status, func.count(Attendance.id)).group_by(Attendance.status)
    ).all()
    return {
        "course_performance": [{"course": name, "average": round(float(avg), 2)} for name, avg in course_rows],
        "attendance": [{"status": status, "count": count} for status, count in attendance_rows],
    }
