CREATE TABLE wedding_gift_entries (
    id BIGSERIAL PRIMARY KEY,

    name VARCHAR(255) NOT NULL,

    currency VARCHAR(3) NOT NULL
        CHECK (currency IN ('USD', 'KHR')),

    amount NUMERIC(15, 2) NOT NULL
        CHECK (amount > 0),

    guest_from VARCHAR(255) NOT NULL,

    guest_type VARCHAR(20) NOT NULL
        CHECK (guest_type IN ('GROOM', 'BRIDE')),

    client_request_id UUID NOT NULL UNIQUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    deleted_at TIMESTAMPTZ,

    created_by BIGINT,
    updated_by BIGINT,

    CHECK (
        currency <> 'KHR'
        OR amount = TRUNC(amount)
    )
);

CREATE INDEX idx_wedding_gift_created_at
    ON wedding_gift_entries (created_at DESC, id DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_wedding_gift_type
    ON wedding_gift_entries (guest_type)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_wedding_gift_currency
    ON wedding_gift_entries (currency)
    WHERE deleted_at IS NULL;
