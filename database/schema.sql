-- =====================================================
-- Academia-Industry Collaboration Portal
-- SIH26044 — MySQL Schema
-- =====================================================

CREATE DATABASE IF NOT EXISTS academia_industry_portal
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE academia_industry_portal;

-- ----------------------
-- ROLES & USERS
-- ----------------------

CREATE TABLE roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

INSERT INTO roles (name, description) VALUES
('ROLE_STUDENT',     'Student user'),
('ROLE_INDUSTRY',    'Industry/Company user'),
('ROLE_ACADEMICIAN', 'Faculty/Researcher user'),
('ROLE_INSTITUTION', 'Institution admin user'),
('ROLE_ADMIN',       'Super admin user');

CREATE TABLE users (
    id                         BIGINT AUTO_INCREMENT PRIMARY KEY,
    email                      VARCHAR(100) NOT NULL UNIQUE,
    password                   VARCHAR(500) NOT NULL,
    full_name                  VARCHAR(100) NOT NULL,
    phone                      VARCHAR(15),
    profile_picture            VARCHAR(500),
    enabled                    BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified             BOOLEAN      NOT NULL DEFAULT FALSE,
    email_verification_token   VARCHAR(255),
    password_reset_token       VARCHAR(255),
    password_reset_token_expiry DATETIME,
    refresh_token              VARCHAR(1000),
    refresh_token_expiry       DATETIME,
    created_at                 DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at                 DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- ----------------------
-- SKILLS
-- ----------------------

CREATE TABLE skills (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    category    VARCHAR(100),
    description VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    active      BOOLEAN DEFAULT TRUE
);

-- ----------------------
-- STUDENT PROFILE
-- ----------------------

CREATE TABLE student_profiles (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id                BIGINT  NOT NULL UNIQUE,
    college                VARCHAR(200),
    institution            VARCHAR(100),
    branch                 VARCHAR(100),
    year_of_study          INT,
    cgpa                   DECIMAL(4,2),
    graduation_year        VARCHAR(10),
    bio                    TEXT,
    resume_url             VARCHAR(500),
    portfolio_url          VARCHAR(500),
    linkedin_url           VARCHAR(500),
    github_url             VARCHAR(500),
    city                   VARCHAR(100),
    state                  VARCHAR(100),
    overall_skill_score    DECIMAL(5,2),
    shareable_profile_token VARCHAR(50),
    created_at             DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at             DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE student_skills (
    student_id BIGINT NOT NULL,
    skill_id   BIGINT NOT NULL,
    PRIMARY KEY (student_id, skill_id),
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id)   REFERENCES skills(id)
);

-- ----------------------
-- PROJECTS & CERTIFICATES
-- ----------------------

CREATE TABLE projects (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id  BIGINT  NOT NULL,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    tech_stack  VARCHAR(500),
    project_url VARCHAR(500),
    github_url  VARCHAR(500),
    start_date  DATE,
    end_date    DATE,
    domain      VARCHAR(100),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE
);

CREATE TABLE certificates (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id             BIGINT  NOT NULL,
    name                   VARCHAR(200) NOT NULL,
    issuing_organization   VARCHAR(200),
    issue_date             DATE,
    expiry_date            DATE,
    credential_url         VARCHAR(500),
    credential_id          VARCHAR(100),
    domain                 VARCHAR(100),
    created_at             DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE
);

-- ----------------------
-- COMPANY PROFILE
-- ----------------------

CREATE TABLE company_profiles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT  NOT NULL UNIQUE,
    company_name        VARCHAR(200) NOT NULL,
    industry            VARCHAR(100),
    website             VARCHAR(500),
    description         TEXT,
    headquarters        VARCHAR(200),
    company_size        VARCHAR(50),
    founded_year        INT,
    logo_url            VARCHAR(500),
    approved            BOOLEAN DEFAULT FALSE,
    active              BOOLEAN DEFAULT TRUE,
    registration_number VARCHAR(100),
    contact_person      VARCHAR(100),
    contact_phone       VARCHAR(15),
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ----------------------
-- ACADEMICIAN PROFILE
-- ----------------------

CREATE TABLE academician_profiles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT  NOT NULL UNIQUE,
    institution         VARCHAR(200),
    department          VARCHAR(100),
    designation         VARCHAR(100),
    qualification       VARCHAR(100),
    experience_years    INT,
    research_interests  TEXT,
    google_scholar_url  VARCHAR(500),
    research_gate_url   VARCHAR(500),
    linkedin_url        VARCHAR(500),
    bio                 TEXT,
    approved            BOOLEAN DEFAULT FALSE,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE academician_skills (
    academician_id BIGINT NOT NULL,
    skill_id       BIGINT NOT NULL,
    PRIMARY KEY (academician_id, skill_id),
    FOREIGN KEY (academician_id) REFERENCES academician_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id)       REFERENCES skills(id)
);

-- ----------------------
-- INSTITUTION PROFILE
-- ----------------------

CREATE TABLE institution_profiles (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id           BIGINT  NOT NULL UNIQUE,
    institution_name  VARCHAR(300) NOT NULL,
    type              VARCHAR(100),
    city              VARCHAR(200),
    state             VARCHAR(100),
    country           VARCHAR(100),
    website           VARCHAR(500),
    description       TEXT,
    naac_grade        VARCHAR(100),
    nirf_ranking      INT,
    logo_url          VARCHAR(500),
    approved          BOOLEAN DEFAULT TRUE,
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ----------------------
-- ASSESSMENTS
-- ----------------------

CREATE TABLE assessments (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    category         VARCHAR(50)  NOT NULL,
    description      TEXT,
    total_questions  INT,
    duration_minutes INT,
    passing_score    INT,
    max_score        INT,
    active           BOOLEAN DEFAULT TRUE,
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE questions (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    assessment_id        BIGINT  NOT NULL,
    question_text        TEXT    NOT NULL,
    marks                INT     DEFAULT 1,
    difficulty           VARCHAR(50),
    correct_option_index INT,
    explanation          TEXT,
    topic                VARCHAR(100),
    FOREIGN KEY (assessment_id) REFERENCES assessments(id) ON DELETE CASCADE
);

CREATE TABLE answers (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id  BIGINT NOT NULL,
    option_text  TEXT   NOT NULL,
    option_index INT,
    is_correct   BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

CREATE TABLE assessment_results (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT  NOT NULL,
    assessment_id       BIGINT  NOT NULL,
    score               INT,
    total_marks         INT,
    percentage          DECIMAL(5,2),
    passed              BOOLEAN,
    time_taken_minutes  INT,
    answer_snapshot     TEXT,
    completed_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_assessment (student_id, assessment_id),
    FOREIGN KEY (student_id)    REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (assessment_id) REFERENCES assessments(id)
);

-- ----------------------
-- JOB OPENINGS
-- ----------------------

CREATE TABLE job_openings (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id            BIGINT  NOT NULL,
    title                 VARCHAR(200) NOT NULL,
    type                  VARCHAR(50)  NOT NULL DEFAULT 'JOB',
    description           TEXT,
    requirements          TEXT,
    location              VARCHAR(100),
    work_mode             VARCHAR(50),
    salary_range          VARCHAR(100),
    openings              INT,
    application_deadline  DATE,
    experience_level      VARCHAR(100),
    eligibility_criteria  TEXT,
    minimum_cgpa          DECIMAL(4,2),
    branches              VARCHAR(200),
    active                BOOLEAN DEFAULT TRUE,
    created_at            DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at            DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES company_profiles(id) ON DELETE CASCADE
);

CREATE TABLE job_required_skills (
    job_id   BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (job_id, skill_id),
    FOREIGN KEY (job_id)   REFERENCES job_openings(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id)
);

-- ----------------------
-- APPLICATIONS
-- ----------------------

CREATE TABLE applications (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT  NOT NULL,
    job_id              BIGINT  NOT NULL,
    status              VARCHAR(50) NOT NULL DEFAULT 'APPLIED',
    cover_letter        TEXT,
    match_percentage    DECIMAL(5,2),
    interview_date_time DATETIME,
    interview_link      VARCHAR(500),
    reviewer_notes      TEXT,
    offer_letter_url    VARCHAR(500),
    applied_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_job (student_id, job_id),
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id)     REFERENCES job_openings(id) ON DELETE CASCADE
);

-- ----------------------
-- SKILL MAPPING
-- ----------------------

CREATE TABLE skill_mappings (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id           BIGINT NOT NULL,
    job_id               BIGINT NOT NULL,
    match_percentage     DECIMAL(5,2),
    skill_score          DECIMAL(5,2),
    assessment_score     DECIMAL(5,2),
    project_score        DECIMAL(5,2),
    certification_score  DECIMAL(5,2),
    missing_skills       TEXT,
    recommended_courses  TEXT,
    recommended_roles    TEXT,
    created_at           DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_job_map (student_id, job_id),
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id)     REFERENCES job_openings(id) ON DELETE CASCADE
);

-- ----------------------
-- LEARNING PROGRAMS
-- ----------------------

CREATE TABLE learning_programs (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    title                 VARCHAR(300) NOT NULL,
    program_type          VARCHAR(50)  NOT NULL,
    description           TEXT,
    company_id            BIGINT,
    duration              VARCHAR(100),
    start_date            DATE,
    end_date              DATE,
    application_deadline  DATE,
    max_participants      INT,
    mode                  VARCHAR(100),
    location              VARCHAR(200),
    fees                  VARCHAR(100),
    certificate_provided  BOOLEAN DEFAULT FALSE,
    active                BOOLEAN DEFAULT TRUE,
    curriculum            TEXT,
    created_at            DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at            DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES company_profiles(id) ON DELETE SET NULL
);

CREATE TABLE learning_enrollments (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT  NOT NULL,
    program_id          BIGINT  NOT NULL,
    status              VARCHAR(50) DEFAULT 'ENROLLED',
    progress_percentage INT,
    certificate_url     VARCHAR(500),
    enrolled_at         DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_student_program (student_id, program_id),
    FOREIGN KEY (student_id) REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (program_id) REFERENCES learning_programs(id) ON DELETE CASCADE
);

-- ----------------------
-- MENTORSHIP
-- ----------------------

CREATE TABLE mentorships (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id          BIGINT  NOT NULL,
    mentor_user_id      BIGINT  NOT NULL,
    status              VARCHAR(50) DEFAULT 'REQUESTED',
    goal                TEXT,
    domain              TEXT,
    sessions_completed  INT DEFAULT 0,
    total_sessions      INT,
    notes               TEXT,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id)     REFERENCES student_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (mentor_user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ----------------------
-- RESEARCH PROJECTS
-- ----------------------

CREATE TABLE research_projects (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(300) NOT NULL,
    description       TEXT,
    domain            VARCHAR(100),
    type              VARCHAR(50)  DEFAULT 'RESEARCH',
    posted_by_user_id BIGINT,
    start_date        DATE,
    end_date          DATE,
    status            VARCHAR(50)  DEFAULT 'OPEN',
    max_collaborators INT,
    requirements      TEXT,
    outcomes          TEXT,
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (posted_by_user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE research_collaborators (
    research_id BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    PRIMARY KEY (research_id, user_id),
    FOREIGN KEY (research_id) REFERENCES research_projects(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)     REFERENCES users(id) ON DELETE CASCADE
);

-- ----------------------
-- NOTIFICATIONS
-- ----------------------

CREATE TABLE notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT  NOT NULL,
    title      VARCHAR(300) NOT NULL,
    message    TEXT         NOT NULL,
    type       VARCHAR(50)  NOT NULL DEFAULT 'GENERAL',
    `read`     BOOLEAN      NOT NULL DEFAULT FALSE,
    action_url VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ----------------------
-- INDEXES
-- ----------------------

CREATE INDEX idx_applications_student   ON applications(student_id);
CREATE INDEX idx_applications_job       ON applications(job_id);
CREATE INDEX idx_applications_status    ON applications(status);
CREATE INDEX idx_jobs_active            ON job_openings(active);
CREATE INDEX idx_jobs_type              ON job_openings(type);
CREATE INDEX idx_notifications_user     ON notifications(user_id);
CREATE INDEX idx_notifications_read     ON notifications(`read`);
CREATE INDEX idx_skill_map_student      ON skill_mappings(student_id);
CREATE INDEX idx_student_profiles_user  ON student_profiles(user_id);
CREATE INDEX idx_company_profiles_user  ON company_profiles(user_id);
CREATE INDEX idx_assessment_results_student ON assessment_results(student_id);
