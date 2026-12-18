from datetime import date
from typing import Literal

from pydantic import BaseModel, ConfigDict, EmailStr, Field


class LoginRequest(BaseModel):
    username: str = Field(min_length=3, max_length=80)
    password: str = Field(min_length=6, max_length=128)


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    role: str
    user_id: int


class UserResponse(BaseModel):
    id: int
    username: str
    email: str
    role: str
    is_active: bool
    model_config = ConfigDict(from_attributes=True)


class StudentRegistration(BaseModel):
    username: str = Field(min_length=3, max_length=80)
    email: EmailStr
    password: str = Field(min_length=6, max_length=128)
    first_name: str = Field(min_length=1, max_length=80)
    last_name: str = Field(min_length=1, max_length=80)
    enrollment_number: str = Field(min_length=3, max_length=40)
    department_id: int


class DepartmentCreate(BaseModel):
    code: str = Field(min_length=2, max_length=20)
    name: str = Field(min_length=2, max_length=120)


class DepartmentResponse(DepartmentCreate):
    id: int
    model_config = ConfigDict(from_attributes=True)


class StudentResponse(BaseModel):
    id: int
    username: str
    email: str
    enrollment_number: str
    first_name: str
    last_name: str
    department_id: int
    model_config = ConfigDict(from_attributes=True)


class TeacherCreate(BaseModel):
    username: str = Field(min_length=3, max_length=80)
    email: EmailStr
    password: str = Field(min_length=6, max_length=128)
    employee_id: str = Field(min_length=2, max_length=40)
    first_name: str = Field(min_length=1, max_length=80)
    last_name: str = Field(min_length=1, max_length=80)
    department_id: int


class CourseCreate(BaseModel):
    code: str = Field(min_length=2, max_length=20)
    name: str = Field(min_length=2, max_length=160)
    credits: int = Field(ge=1, le=12)
    capacity: int = Field(ge=1, le=500)
    department_id: int
    teacher_id: int | None = None


class CourseResponse(CourseCreate):
    id: int
    model_config = ConfigDict(from_attributes=True)


class EnrollmentCreate(BaseModel):
    student_id: int
    course_id: int


class AttendanceCreate(BaseModel):
    student_id: int
    course_id: int
    attendance_date: date
    status: Literal["PRESENT", "ABSENT", "LEAVE"]


class MarkCreate(BaseModel):
    student_id: int
    course_id: int
    internal_marks: float = Field(ge=0, le=100)
    final_marks: float = Field(ge=0, le=100)
