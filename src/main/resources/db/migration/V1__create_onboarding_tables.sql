CREATE TABLE onboarding_requests (
    id UUID PRIMARY KEY,
    cnpj VARCHAR(14) NOT NULL,
    company_name VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    risk_score INTEGER NOT NULL DEFAULT 0,
    risk_reasons JSONB NOT NULL DEFAULT '[]'::jsonb,
    callback_url VARCHAR(500),
    raw_snapshots JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_onboarding_requests_cnpj ON onboarding_requests (cnpj);
CREATE INDEX idx_onboarding_requests_status ON onboarding_requests (status);