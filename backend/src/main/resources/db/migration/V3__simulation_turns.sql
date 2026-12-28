ALTER TABLE simulations
    ADD COLUMN turn_count INT NOT NULL DEFAULT 0 CHECK (turn_count >= 0),
    ADD COLUMN max_turns INT NOT NULL DEFAULT 8 CHECK (max_turns > 0);
