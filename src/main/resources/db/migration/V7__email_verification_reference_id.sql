-- New email verification + complaint reference ID system
CREATE TABLE IF NOT EXISTS email_verification_attempts (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    otp_hash VARCHAR(255) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    resend_count INT NOT NULL DEFAULT 0,
    expires_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP,
    ip_address VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ev_attempts_email ON email_verification_attempts(email);
CREATE INDEX IF NOT EXISTS idx_ev_attempts_ip ON email_verification_attempts(ip_address);
CREATE INDEX IF NOT EXISTS idx_ev_attempts_created ON email_verification_attempts(created_at);

CREATE TABLE IF NOT EXISTS verification_sessions (
    id BIGSERIAL PRIMARY KEY,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE complaints ADD COLUMN IF NOT EXISTS reference_id VARCHAR(64);
UPDATE complaints SET reference_id = complaint_number WHERE reference_id IS NULL;
CREATE UNIQUE INDEX IF NOT EXISTS idx_complaints_reference_id ON complaints(reference_id);
