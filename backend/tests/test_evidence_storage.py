import unittest
from uuid import uuid4

from app.database.models import Base
from app.database.session import create_database_engine, create_session_factory
from app.storage.evidence import (
    DatabaseEvidenceStorage,
    StoredEvidence,
)


class DatabaseEvidenceStorageTest(unittest.TestCase):
    def setUp(self) -> None:
        self.engine = create_database_engine("sqlite:///:memory:")
        Base.metadata.create_all(self.engine)
        self.session_factory = create_session_factory(self.engine)
        self.storage = DatabaseEvidenceStorage(self.session_factory)

    def tearDown(self) -> None:
        self.engine.dispose()

    def test_photo_survives_a_new_storage_instance(self) -> None:
        ticket_id = uuid4()
        self.storage.check_ready()
        key = self.storage.save(ticket_id, "image/webp", b"photo-bytes")

        self.assertTrue(key.startswith(f"database/{ticket_id}/"))
        self.assertEqual(
            DatabaseEvidenceStorage(self.session_factory).read(key),
            StoredEvidence("image/webp", b"photo-bytes"),
        )

    def test_delete_removes_photo(self) -> None:
        key = self.storage.save(uuid4(), "image/png", b"photo-bytes")

        self.storage.delete(key)

        self.assertIsNone(self.storage.read(key))


if __name__ == "__main__":
    unittest.main()
