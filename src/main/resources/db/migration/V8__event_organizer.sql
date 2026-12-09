ALTER TABLE event ADD COLUMN organizer_id uuid NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000';
ALTER TABLE event ALTER COLUMN organizer_id DROP DEFAULT;

CREATE INDEX idx_event_organizer_id ON event (organizer_id);