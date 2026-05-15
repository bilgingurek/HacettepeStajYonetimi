ALTER TABLE faqs ADD COLUMN category VARCHAR(50) NOT NULL DEFAULT 'General';

CREATE INDEX idx_faqs_category ON faqs (category);
