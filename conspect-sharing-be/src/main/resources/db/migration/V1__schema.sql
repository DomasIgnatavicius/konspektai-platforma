-- Konspektų ir mokymosi medžiagos bendrinimo platforma – duomenų bazės schema.
-- Suderinama su PostgreSQL ir H2 (MODE=PostgreSQL). Laikas saugomas UTC (TIMESTAMP WITH TIME ZONE).

-- ===== Studijų klasifikacija (catalog) =====
CREATE TABLE university (
    id   UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE study_program (
    id            UUID PRIMARY KEY,
    university_id UUID NOT NULL REFERENCES university (id),
    name          VARCHAR(200) NOT NULL,
    CONSTRAINT uq_program_name UNIQUE (university_id, name)
);

CREATE TABLE subject (
    id         UUID PRIMARY KEY,
    program_id UUID NOT NULL REFERENCES study_program (id),
    name       VARCHAR(200) NOT NULL,
    CONSTRAINT uq_subject_name UNIQUE (program_id, name)
);

CREATE TABLE topic (
    id         UUID PRIMARY KEY,
    subject_id UUID NOT NULL REFERENCES subject (id),
    name       VARCHAR(200) NOT NULL,
    CONSTRAINT uq_topic_name UNIQUE (subject_id, name)
);

CREATE TABLE material_type (
    id   UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE study_group (
    id         UUID PRIMARY KEY,
    program_id UUID NOT NULL REFERENCES study_program (id),
    name       VARCHAR(200) NOT NULL,
    CONSTRAINT uq_group_name UNIQUE (program_id, name)
);

-- ===== Paskyros (account) =====
CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(254) NOT NULL UNIQUE,
    display_name  VARCHAR(200) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    program_id    UUID REFERENCES study_program (id),
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('STUDENT', 'ADMIN')),
    status        VARCHAR(20)  NOT NULL CHECK (status IN ('PENDING', 'ACTIVE', 'BLOCKED', 'DELETED')),
    timezone      VARCHAR(64)  NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_student_program CHECK (role <> 'STUDENT' OR status = 'DELETED' OR program_id IS NOT NULL)
);

CREATE TABLE one_time_token (
    id         UUID PRIMARY KEY,
    user_id    UUID NOT NULL REFERENCES users (id),
    purpose    VARCHAR(30) NOT NULL CHECK (purpose IN ('VERIFY_EMAIL', 'RESET_PASSWORD')),
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at    TIMESTAMP WITH TIME ZONE
);

CREATE TABLE membership (
    id        UUID PRIMARY KEY,
    user_id   UUID NOT NULL REFERENCES users (id),
    group_id  UUID NOT NULL REFERENCES study_group (id),
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_membership UNIQUE (user_id, group_id)
);

-- ===== Mokymosi turinys (material, notes, flashcards) =====
CREATE TABLE material (
    id               UUID PRIMARY KEY,
    author_id        UUID NOT NULL REFERENCES users (id),
    topic_id         UUID REFERENCES topic (id),
    type_id          UUID REFERENCES material_type (id),
    title            VARCHAR(200) NOT NULL,
    description      VARCHAR(5000),
    form             VARCHAR(20) NOT NULL CHECK (form IN ('FILE', 'NOTE', 'FLASHCARDS')),
    status           VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT', 'PUBLISHED', 'REMOVED')),
    version          INTEGER NOT NULL DEFAULT 0,
    published_at     TIMESTAMP WITH TIME ZONE,
    rights_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    download_count   BIGINT NOT NULL DEFAULT 0 CHECK (download_count >= 0),
    rating_avg       DOUBLE PRECISION NOT NULL DEFAULT 0,
    rating_count     INTEGER NOT NULL DEFAULT 0,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_published_metadata CHECK (
        status <> 'PUBLISHED' OR (topic_id IS NOT NULL AND type_id IS NOT NULL AND rights_confirmed))
);
CREATE INDEX ix_material_status_published ON material (status, published_at);
CREATE INDEX ix_material_topic ON material (topic_id);
CREATE INDEX ix_material_type ON material (type_id);
CREATE INDEX ix_material_author ON material (author_id);

CREATE TABLE stored_file (
    id            UUID PRIMARY KEY,
    material_id   UUID NOT NULL UNIQUE REFERENCES material (id),
    storage_key   VARCHAR(64) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    mime_type     VARCHAR(100) NOT NULL,
    size_bytes    BIGINT NOT NULL CHECK (size_bytes > 0 AND size_bytes <= 52428800),
    scan_status   VARCHAR(20) NOT NULL CHECK (scan_status IN ('CLEAN', 'INFECTED', 'UNAVAILABLE'))
);

CREATE TABLE rating (
    id          UUID PRIMARY KEY,
    material_id UUID NOT NULL REFERENCES material (id),
    user_id     UUID NOT NULL REFERENCES users (id),
    score       INTEGER NOT NULL CHECK (score BETWEEN 1 AND 5),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_rating UNIQUE (material_id, user_id)
);

CREATE TABLE material_comment (
    id          UUID PRIMARY KEY,
    material_id UUID NOT NULL REFERENCES material (id),
    author_id   UUID NOT NULL REFERENCES users (id),
    body        VARCHAR(2000) NOT NULL CHECK (LENGTH(TRIM(body)) > 0),
    status      VARCHAR(20) NOT NULL CHECK (status IN ('VISIBLE', 'REMOVED')),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX ix_comment_material ON material_comment (material_id, status);

CREATE TABLE note (
    material_id UUID PRIMARY KEY REFERENCES material (id),
    content     VARCHAR(1000000) NOT NULL,
    revision    BIGINT NOT NULL DEFAULT 0,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_by  UUID
);

CREATE TABLE co_authorship (
    id         UUID PRIMARY KEY,
    note_id    UUID NOT NULL REFERENCES note (material_id),
    user_id    UUID NOT NULL REFERENCES users (id),
    status     VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'REVOKED')),
    invited_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_coauthor UNIQUE (note_id, user_id)
);

CREATE TABLE flashcard_set (
    material_id    UUID PRIMARY KEY REFERENCES material (id),
    source_note_id UUID REFERENCES note (material_id) ON DELETE SET NULL
);

CREATE TABLE flashcard (
    id         UUID PRIMARY KEY,
    set_id     UUID NOT NULL REFERENCES flashcard_set (material_id),
    question   VARCHAR(5000) NOT NULL CHECK (LENGTH(TRIM(question)) > 0),
    answer     VARCHAR(5000) NOT NULL CHECK (LENGTH(TRIM(answer)) > 0),
    sort_order INTEGER NOT NULL
);
CREATE INDEX ix_flashcard_set ON flashcard (set_id, sort_order);

-- ===== Atsiskaitymai ir priminimai (assessments) =====
CREATE TABLE assessment (
    id         UUID PRIMARY KEY,
    author_id  UUID NOT NULL REFERENCES users (id),
    subject_id UUID NOT NULL REFERENCES subject (id),
    group_id   UUID REFERENCES study_group (id),
    title      VARCHAR(200) NOT NULL,
    due_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    visibility VARCHAR(20) NOT NULL CHECK (visibility IN ('PERSONAL', 'GROUP')),
    status     VARCHAR(20) NOT NULL CHECK (status IN ('SCHEDULED', 'CANCELLED')),
    version    INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_assessment_group CHECK (
        (visibility = 'PERSONAL' AND group_id IS NULL) OR (visibility = 'GROUP' AND group_id IS NOT NULL))
);
CREATE INDEX ix_assessment_due ON assessment (status, due_at);

CREATE TABLE reminder_preference (
    user_id          UUID PRIMARY KEY REFERENCES users (id),
    enabled          BOOLEAN NOT NULL,
    minutes_before   INTEGER NOT NULL CHECK (minutes_before > 0),
    email_channel    BOOLEAN NOT NULL,
    platform_channel BOOLEAN NOT NULL
);

CREATE TABLE reminder_override (
    id               UUID PRIMARY KEY,
    user_id          UUID NOT NULL REFERENCES users (id),
    assessment_id    UUID NOT NULL REFERENCES assessment (id),
    enabled          BOOLEAN NOT NULL,
    minutes_before   INTEGER NOT NULL CHECK (minutes_before > 0),
    email_channel    BOOLEAN NOT NULL,
    platform_channel BOOLEAN NOT NULL,
    CONSTRAINT uq_reminder_override UNIQUE (user_id, assessment_id)
);

CREATE TABLE reminder (
    id                 UUID PRIMARY KEY,
    user_id            UUID NOT NULL REFERENCES users (id),
    assessment_id      UUID NOT NULL REFERENCES assessment (id),
    assessment_version INTEGER NOT NULL,
    channel            VARCHAR(20) NOT NULL CHECK (channel IN ('EMAIL', 'PLATFORM')),
    minutes_before     INTEGER NOT NULL CHECK (minutes_before > 0),
    scheduled_for      TIMESTAMP WITH TIME ZONE NOT NULL,
    status             VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'SENT', 'FAILED', 'CANCELLED')),
    dedup_key          VARCHAR(255) NOT NULL UNIQUE,
    attempts           INTEGER NOT NULL DEFAULT 0,
    provider_id        VARCHAR(100),
    sent_at            TIMESTAMP WITH TIME ZONE,
    last_error         VARCHAR(500)
);
CREATE INDEX ix_reminder_status_time ON reminder (status, scheduled_for);

-- ===== Moderavimas =====
CREATE TABLE content_report (
    id              UUID PRIMARY KEY,
    reporter_id     UUID NOT NULL REFERENCES users (id),
    material_id     UUID REFERENCES material (id),
    comment_id      UUID REFERENCES material_comment (id),
    assessment_id   UUID REFERENCES assessment (id),
    reason          VARCHAR(30) NOT NULL CHECK (reason IN ('INAPPROPRIATE', 'MISLEADING', 'OFF_TOPIC', 'COPYRIGHT', 'INACCURATE')),
    explanation     VARCHAR(1000),
    status          VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'RESOLVED')),
    decision        VARCHAR(20) CHECK (decision IN ('KEEP', 'REMOVE', 'FORWARD')),
    decision_reason VARCHAR(1000),
    reviewer_id     UUID REFERENCES users (id),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    reviewed_at     TIMESTAMP WITH TIME ZONE,
    CONSTRAINT ck_report_single_target CHECK (
        (CASE WHEN material_id IS NULL THEN 0 ELSE 1 END)
      + (CASE WHEN comment_id IS NULL THEN 0 ELSE 1 END)
      + (CASE WHEN assessment_id IS NULL THEN 0 ELSE 1 END) = 1),
    CONSTRAINT ck_report_resolved CHECK (
        status = 'PENDING' OR (decision IS NOT NULL AND reviewer_id IS NOT NULL AND reviewed_at IS NOT NULL))
);
CREATE INDEX ix_report_status ON content_report (status, created_at);

-- ===== Pranešimai ir žurnalas =====
CREATE TABLE notification (
    id         UUID PRIMARY KEY,
    user_id    UUID NOT NULL REFERENCES users (id),
    message    VARCHAR(1000) NOT NULL,
    link       VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    read_at    TIMESTAMP WITH TIME ZONE
);
CREATE INDEX ix_notification_user ON notification (user_id, created_at);

CREATE TABLE outbound_email (
    id              UUID PRIMARY KEY,
    recipient       VARCHAR(254) NOT NULL,
    subject         VARCHAR(300) NOT NULL,
    body            VARCHAR(10000) NOT NULL,
    link            VARCHAR(1000),
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE audit_log (
    id          UUID PRIMARY KEY,
    actor_id    UUID NOT NULL,
    actor_email VARCHAR(254) NOT NULL,
    action      VARCHAR(50) NOT NULL,
    object_type VARCHAR(30) NOT NULL,
    object_id   UUID,
    reason      VARCHAR(1000),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);
