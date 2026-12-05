import unittest
from uuid import uuid4

from app.api.dependencies import DEMO_RESIDENT_CONTEXT
from app.database.models import Base
from app.database.session import create_database_engine, create_session_factory
from app.domain.tickets import AccessWindow, ServiceCategory, UrgencySuggestion
from app.repositories.sqlalchemy_tickets import SqlAlchemyTicketRepository
from app.services.tickets import CreateTicketCommand, TicketService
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
        self.ticket = TicketService(
            SqlAlchemyTicketRepository(self.session_factory)
        ).create_ticket(
            CreateTicketCommand(
                client_request_id=uuid4(),
                title="Leaking tap",
                description="The kitchen tap is leaking.",
                category=ServiceCategory.PLUMBING,
                urgency_suggestion=UrgencySuggestion.SOON,
                access_window=AccessWindow.MORNING,
            ),
            DEMO_RESIDENT_CONTEXT,
        ).ticket

    def tearDown(self) -> None:
        self.engine.dispose()

    def test_photo_survives_a_new_storage_instance(self) -> None:
        ticket_id = self.ticket.id
        self.storage.check_ready()
        key = self.storage.save(ticket_id, "image/webp", b"photo-bytes")

        self.assertTrue(key.startswith(f"database/{ticket_id}/"))
        self.assertEqual(
            DatabaseEvidenceStorage(self.session_factory).read(key),
            StoredEvidence("image/webp", b"photo-bytes"),
        )

    def test_delete_removes_photo(self) -> None:
        key = self.storage.save(self.ticket.id, "image/png", b"photo-bytes")

        self.storage.delete(key)

        self.assertIsNone(self.storage.read(key))


if __name__ == "__main__":
    unittest.main()
