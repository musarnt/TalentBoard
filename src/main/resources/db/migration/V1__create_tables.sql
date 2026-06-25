-- V1: Create core tables for TalentBoard

CREATE TABLE users (
    id              BIGSERIAL       PRIMARY KEY,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    password        VARCHAR(255)    NOT NULL,
    role            VARCHAR(20)     NOT NULL,
    phone           VARCHAR(20),
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vacancies (
    id              BIGSERIAL       PRIMARY KEY,
    title           VARCHAR(200)    NOT NULL,
    description     TEXT            NOT NULL,
    category        VARCHAR(100)    NOT NULL,
    work_modality   VARCHAR(20)     NOT NULL,
    salary_min      NUMERIC(12, 2),
    salary_max      NUMERIC(12, 2),
    status          VARCHAR(20)     NOT NULL DEFAULT 'DRAFT',
    publication_date DATE,
    closing_date    DATE,
    recruiter_id    BIGINT          NOT NULL REFERENCES users(id),
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE applications (
    id              BIGSERIAL       PRIMARY KEY,
    candidate_id    BIGINT          NOT NULL REFERENCES users(id),
    vacancy_id      BIGINT          NOT NULL REFERENCES vacancies(id),
    status          VARCHAR(30)     NOT NULL DEFAULT 'APPLIED',
    observations    TEXT,
    application_date DATE           NOT NULL DEFAULT CURRENT_DATE,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_candidate_vacancy UNIQUE (candidate_id, vacancy_id)
);

CREATE TABLE interviews (
    id              BIGSERIAL       PRIMARY KEY,
    application_id  BIGINT          NOT NULL REFERENCES applications(id),
    interviewer_id  BIGINT          NOT NULL REFERENCES users(id),
    interview_date  DATE            NOT NULL,
    interview_time  TIME            NOT NULL,
    type            VARCHAR(20)     NOT NULL,
    result          VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    observations    TEXT,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for frequent queries
CREATE INDEX idx_vacancies_status ON vacancies(status);
CREATE INDEX idx_vacancies_recruiter ON vacancies(recruiter_id);
CREATE INDEX idx_applications_candidate ON applications(candidate_id);
CREATE INDEX idx_applications_vacancy ON applications(vacancy_id);
CREATE INDEX idx_applications_status ON applications(status);
CREATE INDEX idx_interviews_application ON interviews(application_id);
CREATE INDEX idx_interviews_date ON interviews(interview_date);
