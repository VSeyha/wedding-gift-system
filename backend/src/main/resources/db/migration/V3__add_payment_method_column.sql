ALTER TABLE wedding_gift_entries
    ADD COLUMN payment_method VARCHAR(10) NOT NULL DEFAULT 'CASH'
        CHECK (payment_method IN ('CASH', 'QR'));

CREATE INDEX idx_wedding_gift_payment_method
    ON wedding_gift_entries (payment_method)
    WHERE deleted_at IS NULL;
