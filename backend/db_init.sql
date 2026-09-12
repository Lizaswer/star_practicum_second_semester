-- Run as postgres in the existing speakers_db database. Back up first.
BEGIN;
CREATE TABLE IF NOT EXISTS users (
                                     id                    BIGSERIAL PRIMARY KEY,
                                     name                  VARCHAR(255) NOT NULL,
    email                 VARCHAR(255) NOT NULL UNIQUE,
    role                  VARCHAR(50) NOT NULL,
    bio                   TEXT,
    password_hash         VARCHAR(255),

    
    
    
    city                  VARCHAR(255),
    position              VARCHAR(255),
    external_talks_count  INTEGER DEFAULT 0,
    nps                   DOUBLE PRECISION,
    potential             VARCHAR(50),
    promotion_candidate   BOOLEAN DEFAULT FALSE,

    created_at            TIMESTAMP NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS speakers (
                                        id                    BIGSERIAL PRIMARY KEY,
                                        user_id               BIGINT NOT NULL UNIQUE
                                        REFERENCES users(id),

    city                  VARCHAR(255),
    position              VARCHAR(255),
    external_talks_count  INTEGER DEFAULT 0,
    nps                   DOUBLE PRECISION,
    potential             VARCHAR(50),
    promotion_candidate   BOOLEAN DEFAULT FALSE
    );

CREATE TABLE IF NOT EXISTS conferences (
                                           id            BIGSERIAL PRIMARY KEY,
                                           title         VARCHAR(255) NOT NULL,
    description   TEXT,
    start_date    DATE NOT NULL,
    end_date      DATE NOT NULL,
    location      VARCHAR(255),
    organizer_id  BIGINT REFERENCES users(id),
    venue_type    VARCHAR(50),
    qr_token      VARCHAR(255) UNIQUE,
    created_at    TIMESTAMP NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS talks (
                                     id              BIGSERIAL PRIMARY KEY,
                                     title           VARCHAR(255) NOT NULL,
    abstract        TEXT,
    abstract_text   TEXT,
    status          VARCHAR(50) NOT NULL,
    conference_id   BIGINT REFERENCES conferences(id),

    
    speaker_id      BIGINT REFERENCES users(id),

    created_at      TIMESTAMP NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS speaker_topics (
                                              id          BIGSERIAL PRIMARY KEY,
                                              speaker_id  BIGINT NOT NULL REFERENCES speakers(id),
                                              topic       VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS performances (
                                            id              BIGSERIAL PRIMARY KEY,
                                            conference_id   BIGINT NOT NULL
                                            REFERENCES conferences(id),

    
    speaker_id      BIGINT NOT NULL
    REFERENCES users(id),

    title           VARCHAR(255) NOT NULL,

    status          VARCHAR(50) NOT NULL
    DEFAULT 'pending_verification',

    created_at      TIMESTAMP NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS evaluations (
                                           id                BIGSERIAL PRIMARY KEY,

                                           performance_id    BIGINT NOT NULL
                                           REFERENCES performances(id),

    evaluator_id      BIGINT NOT NULL
    REFERENCES users(id),

    score_structure   INTEGER NOT NULL,
    score_expertise   INTEGER NOT NULL,
    score_delivery    INTEGER NOT NULL,
    score_audience    INTEGER NOT NULL,
    score_materials   INTEGER NOT NULL,

    recommend         BOOLEAN NOT NULL,

    comment           VARCHAR(1000),

    created_at        TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT evaluations_score_structure_check
    CHECK (
              score_structure BETWEEN 1 AND 5
          ),

    CONSTRAINT evaluations_score_expertise_check
    CHECK (
              score_expertise BETWEEN 1 AND 5
          ),

    CONSTRAINT evaluations_score_delivery_check
    CHECK (
              score_delivery BETWEEN 1 AND 5
          ),

    CONSTRAINT evaluations_score_audience_check
    CHECK (
              score_audience BETWEEN 1 AND 5
          ),

    CONSTRAINT evaluations_score_materials_check
    CHECK (
              score_materials BETWEEN 1 AND 5
          ),

    CONSTRAINT evaluations_comment_length_check
    CHECK (
              comment IS NULL
              OR char_length(comment) <= 1000
    ),

    CONSTRAINT evaluations_performance_evaluator_unique
    UNIQUE (
               performance_id,
               evaluator_id
           )
    );

CREATE TABLE IF NOT EXISTS nps_ratings (
                                           id              BIGSERIAL PRIMARY KEY,

                                           performance_id  BIGINT NOT NULL
                                           REFERENCES performances(id),

    score           INTEGER NOT NULL,

    comment         VARCHAR(1000),

    created_at      TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT nps_ratings_score_check
    CHECK (
              score BETWEEN 0 AND 10
          ),

    CONSTRAINT nps_ratings_comment_length_check
    CHECK (
              comment IS NULL
              OR char_length(comment) <= 1000
    )
    );

CREATE TABLE IF NOT EXISTS media (
                                     id              BIGSERIAL PRIMARY KEY,

                                     performance_id  BIGINT NOT NULL
                                     REFERENCES performances(id),

    media_type      VARCHAR(50) NOT NULL,

    url             VARCHAR(1000) NOT NULL,

    title           VARCHAR(255) NOT NULL,

    created_at      TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT media_type_check
    CHECK (
              media_type IN (
              'video',
              'slides',
              'article',
              'other'
                            )
    )
    );

CREATE TABLE IF NOT EXISTS match_candidates (
                                                id              BIGSERIAL PRIMARY KEY,

                                                performance_id  BIGINT NOT NULL
                                                REFERENCES performances(id),

    
    speaker_id      BIGINT NOT NULL
    REFERENCES users(id),

    score           DOUBLE PRECISION NOT NULL,

    reviewed_by     BIGINT
    REFERENCES users(id),

    reviewed_at     TIMESTAMP,

    status          VARCHAR(50) NOT NULL
    DEFAULT 'pending',

    CONSTRAINT match_candidates_score_check
    CHECK (
              score >= 0
              AND score <= 100
          ),

    CONSTRAINT match_candidates_status_check
    CHECK (
              status IN (
              'pending',
              'confirmed',
              'rejected'
                        )
    ),

    CONSTRAINT match_candidates_performance_speaker_unique
    UNIQUE (
               performance_id,
               speaker_id
           )
    );

ALTER TABLE speakers ADD COLUMN IF NOT EXISTS sber_id VARCHAR(255);
ALTER TABLE speakers ADD COLUMN IF NOT EXISTS is_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE speakers ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT now();
CREATE UNIQUE INDEX IF NOT EXISTS speakers_sber_id_unique ON speakers(sber_id);
ALTER TABLE performances ALTER COLUMN speaker_id DROP NOT NULL;
ALTER TABLE performances ALTER COLUMN conference_id DROP NOT NULL;
ALTER TABLE performances ADD COLUMN IF NOT EXISTS source VARCHAR(50) NOT NULL DEFAULT 'manual';
ALTER TABLE performances ADD COLUMN IF NOT EXISTS source_url VARCHAR(1000);
ALTER TABLE performances ADD COLUMN IF NOT EXISTS full_name VARCHAR(255);
ALTER TABLE performances ADD COLUMN IF NOT EXISTS full_name_hint VARCHAR(255);
ALTER TABLE performances ADD COLUMN IF NOT EXISTS event_date DATE;
ALTER TABLE performances ADD COLUMN IF NOT EXISTS city VARCHAR(255);
ALTER TABLE performances ADD COLUMN IF NOT EXISTS venue_type VARCHAR(50);
ALTER TABLE performances ADD COLUMN IF NOT EXISTS qr_token VARCHAR(255);
UPDATE performances SET qr_token = md5(random()::text || clock_timestamp()::text || id::text) WHERE qr_token IS NULL;
ALTER TABLE performances ALTER COLUMN qr_token SET NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS performances_qr_token_unique ON performances(qr_token);
CREATE INDEX IF NOT EXISTS performances_status_idx ON performances(status);
CREATE UNIQUE INDEX IF NOT EXISTS speaker_topics_unique ON speaker_topics(speaker_id,topic);
INSERT INTO speakers(user_id,city,position,external_talks_count,nps,potential,promotion_candidate)
SELECT u.id,u.city,u.position,u.external_talks_count,u.nps,u.potential,u.promotion_candidate FROM users u
WHERE u.role='SPEAKER' AND NOT EXISTS(SELECT 1 FROM speakers s WHERE s.user_id=u.id);
UPDATE performances p SET full_name=u.name FROM users u WHERE p.speaker_id=u.id AND p.full_name IS NULL;
UPDATE performances p SET event_date=c.start_date, city=c.location, venue_type=c.venue_type
FROM conferences c WHERE p.conference_id=c.id AND p.event_date IS NULL;

DO $$ BEGIN
IF EXISTS(SELECT 1 FROM pg_roles WHERE rolname='speakers_user') THEN
    GRANT USAGE ON SCHEMA public TO speakers_user;
    GRANT SELECT,INSERT,UPDATE,DELETE ON ALL TABLES IN SCHEMA public TO speakers_user;
    GRANT USAGE,SELECT ON ALL SEQUENCES IN SCHEMA public TO speakers_user;
END IF;
END $$;

COMMIT;
