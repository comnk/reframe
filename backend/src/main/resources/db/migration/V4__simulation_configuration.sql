ALTER TABLE simulations
    ADD COLUMN ai_role TEXT,
    ADD COLUMN user_role TEXT,
    ADD COLUMN objective TEXT,
    ADD COLUMN ai_behavior TEXT,
    ADD COLUMN difficulty VARCHAR(50) CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    ADD COLUMN evaluation_criteria JSONB NOT NULL DEFAULT '[]'::jsonb;
