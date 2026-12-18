import os
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_name: str = "Student Management System"
    environment: str = "development"
    secret_key: str = "change-this-development-secret"
    access_token_minutes: int = 60
    database_url: str = "sqlite:///./student_management.db"
    cors_origins: str = "*"

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    @property
    def sqlalchemy_url(self) -> str:
        url = self.database_url
        if url.startswith("mysql://"):
            return url.replace("mysql://", "mysql+pymysql://", 1)
        if url.startswith("postgres://"):
            return url.replace("postgres://", "postgresql+psycopg://", 1)
        if url.startswith("postgresql://"):
            return url.replace("postgresql://", "postgresql+psycopg://", 1)
        return url


settings = Settings()
