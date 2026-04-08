CREATE TABLE faqs (
                      id BIGSERIAL NOT NULL,
                      question VARCHAR(500) NOT NULL,
                      answer TEXT NOT NULL,
                      question_tr VARCHAR(500),
                      answer_tr TEXT,
                      is_active BOOLEAN NOT NULL DEFAULT TRUE,
                      created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                      updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                      CONSTRAINT pk_faqs PRIMARY KEY (id)
);

CREATE INDEX idx_faqs_is_active ON faqs (is_active);
CREATE INDEX idx_faqs_created_at ON faqs (created_at);
