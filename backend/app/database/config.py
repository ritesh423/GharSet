import os

DEFAULT_DATABASE_URL = "sqlite:///./localfix.db"
DEFAULT_EVIDENCE_DIRECTORY = "./uploads"


def get_database_url() -> str:
    value = os.environ.get("DATABASE_URL", DEFAULT_DATABASE_URL).strip()
    if value.startswith("postgres://"):
        return value.replace("postgres://", "postgresql+psycopg://", 1)
    if value.startswith("postgresql://"):
        return value.replace("postgresql://", "postgresql+psycopg://", 1)
    return value


def get_evidence_directory() -> str:
    return os.environ.get("EVIDENCE_DIRECTORY", DEFAULT_EVIDENCE_DIRECTORY)


def get_evidence_storage_backend() -> str:
    return os.environ.get("EVIDENCE_STORAGE_BACKEND", "local").strip().lower()


def is_authentication_required() -> bool:
    return os.environ.get("LOCALFIX_AUTH_REQUIRED", "false").strip().lower() in {
        "1",
        "true",
        "yes",
        "on",
    }


def get_firebase_project_id() -> str | None:
    value = os.environ.get("LOCALFIX_FIREBASE_PROJECT_ID", "").strip()
    return value or None


def get_firebase_credentials_json() -> str | None:
    value = os.environ.get("LOCALFIX_FIREBASE_CREDENTIALS_JSON", "").strip()
    return value or None


def get_environment() -> str:
    return os.environ.get("LOCALFIX_ENV", "development").strip().lower()


class InvalidProductionConfigurationError(RuntimeError):
    pass


def validate_production_configuration() -> None:
    environment = get_environment()
    if environment == "development":
        return
    if environment != "personal":
        raise InvalidProductionConfigurationError(
            "LOCALFIX_ENV must be 'development' or 'personal'."
        )

    errors: list[str] = []
    if not get_database_url().startswith("postgresql+psycopg://"):
        errors.append("DATABASE_URL must point to PostgreSQL when hosted")
    if not is_authentication_required():
        errors.append("LOCALFIX_AUTH_REQUIRED must be true when hosted")
    if get_firebase_project_id() is None:
        errors.append("LOCALFIX_FIREBASE_PROJECT_ID is required when hosted")
    if get_firebase_credentials_json() is None:
        errors.append("LOCALFIX_FIREBASE_CREDENTIALS_JSON is required for personal hosting")
    backend = get_evidence_storage_backend()
    if backend != "database":
        errors.append("EVIDENCE_STORAGE_BACKEND must be database when hosted")

    if errors:
        raise InvalidProductionConfigurationError("; ".join(errors) + ".")
