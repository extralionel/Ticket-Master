CREATE TABLE venue
(
    id       uuid PRIMARY KEY,
    name     varchar(150) NOT NULL,
    city     varchar(100) NOT NULL,
    capacity integer      NOT NULL CHECK (capacity > 0)
);

CREATE TABLE event
(
    id          uuid PRIMARY KEY,
    venue_id    uuid         NOT NULL REFERENCES venue (id),
    name        varchar(200) NOT NULL,
    description text,
    starts_at   timestamptz  NOT NULL,
    status      varchar(20)  NOT NULL CHECK (status IN ('DRAFT', 'PUBLISHED', 'CANCELLED'))
);

CREATE INDEX idx_event_venue_id ON event (venue_id);

CREATE TABLE ticket_type
(
    id       uuid PRIMARY KEY,
    event_id uuid           NOT NULL REFERENCES event (id) ON DELETE CASCADE,
    name     varchar(50)    NOT NULL,
    price    numeric(10, 2) NOT NULL CHECK (price >= 0),
    quota    integer        NOT NULL CHECK (quota > 0),
    -- Its index also serves lookups by event_id alone (leading column)
    CONSTRAINT uq_ticket_type_event_name UNIQUE (event_id, name)
);