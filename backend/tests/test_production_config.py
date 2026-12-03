import os
import unittest
from unittest.mock import patch

from app.database.config import (
    InvalidProductionConfigurationError,
    get_database_url,
    validate_production_configuration,
)


class ProductionConfigurationTest(unittest.TestCase):
    def test_unknown_environment_is_rejected(self) -> None:
        with (
            patch.dict(os.environ, {"LOCALFIX_ENV": "production"}, clear=True),
            self.assertRaises(InvalidProductionConfigurationError),
        ):
            validate_production_configuration()

    def test_render_postgres_url_is_normalized_for_psycopg(self) -> None:
        with patch.dict(
            os.environ,
            {"DATABASE_URL": "postgresql://user:secret@postgres/localfix"},
        ):
            self.assertEqual(
                get_database_url(),
                "postgresql+psycopg://user:secret@postgres/localfix",
            )

    def test_personal_hosting_refuses_sqlite_or_local_photo_storage(self) -> None:
        with (
            patch.dict(
                os.environ,
                {
                    "LOCALFIX_ENV": "personal",
                    "DATABASE_URL": "sqlite:///./localfix.db",
                    "LOCALFIX_AUTH_REQUIRED": "false",
                    "LOCALFIX_FIREBASE_PROJECT_ID": "",
                    "EVIDENCE_STORAGE_BACKEND": "local",
                },
                clear=True,
            ),
            self.assertRaises(InvalidProductionConfigurationError) as raised,
        ):
            validate_production_configuration()

        message = str(raised.exception)
        self.assertIn("PostgreSQL", message)
        self.assertIn("LOCALFIX_AUTH_REQUIRED", message)
        self.assertIn("EVIDENCE_STORAGE_BACKEND", message)

    def test_personal_hosting_accepts_database_photo_storage(self) -> None:
        with patch.dict(
            os.environ,
            {
                "LOCALFIX_ENV": "personal",
                "DATABASE_URL": "postgresql://user:secret@postgres/localfix",
                "LOCALFIX_AUTH_REQUIRED": "true",
                "LOCALFIX_FIREBASE_PROJECT_ID": "localfix-be333",
                "LOCALFIX_FIREBASE_CREDENTIALS_JSON": '{"type":"service_account"}',
                "EVIDENCE_STORAGE_BACKEND": "database",
            },
            clear=True,
        ):
            validate_production_configuration()


if __name__ == "__main__":
    unittest.main()
