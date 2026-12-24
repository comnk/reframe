CREATE TABLE learning_goals (
    id          uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    title       varchar(255) NOT NULL,
    description text,
    timeframe   varchar(255) NOT NULL
        CONSTRAINT learning_goals_timeframe_check CHECK (timeframe IN ('SHORT_TERM', 'MEDIUM_TERM', 'LONG_TERM')),
    status      varchar(255) NOT NULL DEFAULT 'NOT_STARTED'
        CONSTRAINT learning_goals_status_check CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')),
    created_at  timestamp(6) NOT NULL DEFAULT now(),
    updated_at  timestamp(6) NOT NULL DEFAULT now()
);
