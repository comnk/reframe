CREATE TABLE videos (
    id               uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    youtube_video_id varchar(255) NOT NULL UNIQUE,
    title            varchar(255) NOT NULL,
    description      text,
    topic_id         uuid         NOT NULL
        CONSTRAINT fk_videos_topic REFERENCES topics (id)
);
