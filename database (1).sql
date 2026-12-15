-- ==========================================================
-- JOB RECOMMENDATION SYSTEM - MySQL database (one file)
-- Run this whole file in MySQL Workbench / command line.
-- Part 1: tables   Part 2: sample data   Part 3: useful queries
-- ==========================================================


-- ---------------- PART 1 - CREATE TABLES ----------------
-- Job Recommendation System - MySQL schema
CREATE DATABASE IF NOT EXISTS job_recommendation;
USE job_recommendation;

CREATE TABLE IF NOT EXISTS users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    role           ENUM('JOB_SEEKER','RECRUITER','ADMIN') NOT NULL DEFAULT 'JOB_SEEKER',
    qualification  VARCHAR(150),
    experience     VARCHAR(100),
    skills         VARCHAR(500),            -- comma separated, e.g. "Java,SQL,HTML"
    resume_path    VARCHAR(255),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS jobs (
    job_id          INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id    INT NOT NULL,
    title           VARCHAR(120) NOT NULL,
    company         VARCHAR(120) NOT NULL,
    location        VARCHAR(100),
    salary          VARCHAR(50),
    required_skills VARCHAR(500) NOT NULL,   -- comma separated
    posted_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recruiter_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS applications (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    job_id         INT NOT NULL,
    user_id        INT NOT NULL,
    status         ENUM('APPLIED','UNDER_REVIEW','SHORTLISTED','REJECTED') DEFAULT 'APPLIED',
    applied_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_job_user (job_id, user_id),
    FOREIGN KEY (job_id)  REFERENCES jobs(job_id)  ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ---------------- PART 2 - SAMPLE DATA ----------------
USE job_recommendation;
-- password_hash values are placeholders; register through the API to create real accounts.
INSERT INTO users (full_name,email,password_hash,role) VALUES
 ('Admin','admin@jobrec.com','placeholder','ADMIN'),
 ('Tech Recruiter','recruiter@jobrec.com','placeholder','RECRUITER');
INSERT INTO jobs (recruiter_id,title,company,location,salary,required_skills) VALUES
 (2,'Java Developer','TechSoft','Hyderabad','6 LPA','Java,SQL'),
 (2,'Web Developer','WebWorks','Guntur','4 LPA','HTML,CSS,JavaScript'),
 (2,'Python Developer','DataCorp','Bengaluru','7 LPA','Python,SQL');

-- ---------------- PART 3 - QUERIES USED BY THE PROJECT (commented out; remove the leading '-- ' to run one) ----------------
-- Useful SQL queries used by the Job Recommendation System

-- 1. Register a user
-- INSERT INTO users (full_name,email,password_hash,role) VALUES ('Asha','asha@mail.com','hash','JOB_SEEKER');

-- 2. Login check (password is verified in Java)
-- SELECT * FROM users WHERE email = 'asha@mail.com';

-- 3. Update job seeker profile
-- UPDATE users SET qualification='B.Tech', experience='Fresher', skills='Java,SQL,HTML' WHERE user_id = 3;

-- 4. Recruiter posts a job
-- INSERT INTO jobs (recruiter_id,title,company,location,salary,required_skills)
-- VALUES (2,'Java Developer','TechSoft','Hyderabad','6 LPA','Java,SQL');

-- 5. Search jobs by keyword / location / company
-- SELECT * FROM jobs WHERE (title LIKE '%Java%' OR required_skills LIKE '%Java%') AND location LIKE '%Hyderabad%';

-- 6. Apply for a job
-- INSERT INTO applications (job_id,user_id) VALUES (1,3);

-- 7. View application status (JOIN)
-- SELECT j.title, j.company, a.status, a.applied_at
-- FROM applications a JOIN jobs j ON a.job_id = j.job_id
-- WHERE a.user_id = 3;

-- 8. Recruiter views applicants for a job (JOIN)
-- SELECT u.full_name, u.email, u.skills, a.status
-- FROM applications a JOIN users u ON a.user_id = u.user_id
-- WHERE a.job_id = 1;

-- 9. Admin: count jobs and applications per company
-- SELECT company, COUNT(*) AS total_jobs FROM jobs GROUP BY company;
