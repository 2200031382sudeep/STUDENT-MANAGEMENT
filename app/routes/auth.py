from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.database import get_db
from app.dependencies import get_current_user
from app.models import Department, Role, Student, User
from app.schemas import LoginRequest, StudentRegistration, TokenResponse, UserResponse
from app.security import create_access_token, hash_password, verify_password

router = APIRouter(prefix="/api/auth", tags=["Authentication"])


@router.post("/login", response_model=TokenResponse)
def login(payload: LoginRequest, db: Session = Depends(get_db)):
    user = db.scalar(select(User).where(User.username == payload.username))
    if not user or not verify_password(payload.password, user.password_hash) or not user.is_active:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid username or password")
    return TokenResponse(
        access_token=create_access_token(str(user.id), user.role),
        role=user.role,
        user_id=user.id,
    )


@router.post("/register", response_model=UserResponse, status_code=status.HTTP_201_CREATED)
def register_student(payload: StudentRegistration, db: Session = Depends(get_db)):
    if db.scalar(select(User).where((User.username == payload.username) | (User.email == payload.email))):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Username or email already exists")
    if not db.get(Department, payload.department_id):
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Department not found")
    if db.scalar(select(Student).where(Student.enrollment_number == payload.enrollment_number)):
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Enrollment number already exists")

    user = User(
        username=payload.username,
        email=payload.email,
        password_hash=hash_password(payload.password),
        role=Role.STUDENT.value,
    )
    db.add(user)
    db.flush()
    db.add(Student(
        user_id=user.id,
        department_id=payload.department_id,
        enrollment_number=payload.enrollment_number,
        first_name=payload.first_name,
        last_name=payload.last_name,
    ))
    db.commit()
    db.refresh(user)
    return user


@router.get("/me", response_model=UserResponse)
def me(user: User = Depends(get_current_user)):
    return user
