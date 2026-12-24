CREATE TABLE topics (
    id          uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    name        varchar(255) NOT NULL,
    subject     varchar(255) NOT NULL,
    description text,
    difficulty  varchar(255)
        CONSTRAINT topics_difficulty_check CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD'))
);
