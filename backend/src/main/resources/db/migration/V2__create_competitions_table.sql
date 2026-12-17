
-- V2: Create competitions table

CREATE TABLE auction_manager.competitions
(
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name        VARCHAR(150) NOT NULL,
    description TEXT,

    start_date  DATE,
    end_date    DATE,

    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_competitions_dates
        CHECK (
            start_date IS NULL
                OR end_date IS NULL
                OR end_date >= start_date
            )
);

COMMENT ON TABLE auction_manager.competitions
    IS 'Stores cricket competitions and tournaments managed by Auction Manager.';
