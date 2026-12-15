# Job Recommendation System

Activity Based Learning (Software Engineering PBL) project - II Year B.Tech I Sem, CSE & CSE(AI),
Vasireddy Venkatadri International Technological University (VVITU), Nambur, Guntur. Academic year 2026-27.

A system that recommends suitable jobs to job seekers by comparing their skills with the skills required by each job.
Recruiters post jobs and admins manage the system.

## Team
| Regd. No. | Name |
|-----------|------|
| 2025DAMBT10333 | Ch. Sree Gayathri |
| 2025DAMBT10340 | M. Charishma |
| 2025DAMBT10348 | Ch. Mounika |
| 2025DAMBT10358 | Ch. Sruthi |
| 2025DAMBT10409 | Sd. Naziya |

Course instructor: Dr. T. Kameswara Rao (Software Engineering Laboratory)

## Technologies
Java, JDBC, MySQL

## Files in this repository
| File | What it is |
|------|------------|
| `JobRecommendationSystem.java` | Complete source code (models, recommendation logic, database access, demo) |
| `database.sql` | MySQL tables, sample data and the SQL queries used |
| `README.md` | This file |
| Project Report (PDF) and Presentation (PPT) | Project documentation |

## How the recommendation works
`match % = matched required skills / total required skills x 100`
A job with a match of **50% or more is Recommended**, otherwise it is a **Low match**.

| User skills | Required job skills | Result |
|-------------|---------------------|--------|
| Java, SQL, HTML | Java, SQL | Recommended |
| Python, HTML | Java, SQL | Low match |
| Java, CSS, SQL | Java, SQL | Recommended |

## APIs developed (Java methods in `JobRecommendationSystem.java`)
| Class | Method | Purpose |
|-------|--------|---------|
| RecommendationService | `matchPercent(userSkills, requiredSkills)` | Calculates the match percentage |
| RecommendationService | `recommend(userSkills, jobs)` | Ranks all jobs, best match first |
| UserDAO | `register(name, email, password, role)` | Creates an account (password stored as a hash) |
| UserDAO | `login(email, password)` | Checks login, returns the user id |
| UserDAO | `updateProfile(userId, qualification, experience, skills)` | Saves the job seeker's profile and skills |
| UserDAO | `getSkills(userId)` | Reads a user's skills |
| JobDAO | `addJob(...)` | Recruiter posts a job |
| JobDAO | `deleteJob(jobId, recruiterId)` | Recruiter deletes a job |
| JobDAO | `search(keyword, location, company)` | Searches and filters jobs |
| ApplicationDAO | `apply(jobId, userId)` | Applies for a job |
| ApplicationDAO | `viewStatus(userId)` | Shows the user's applications and status |

## How to run the demo (no database needed)
1. Install JDK (Java 8 or higher).
2. Open Command Prompt in the folder that contains `JobRecommendationSystem.java`.
3. Run:
```
javac JobRecommendationSystem.java
java JobRecommendationSystem
```
4. Type your skills, for example `Java,SQL,HTML`, and press Enter. The program lists the jobs with match percentages.

Sample output:
```
Java Developer     TechSoft  Hyderabad  100%  Recommended
Python Developer   DataCorp  Bengaluru   50%  Recommended
Database Admin     InfoSys   Chennai     50%  Recommended
Web Developer      WebWorks  Guntur      33%  Low match
```
<img width="837" height="538" alt="IMG-20261215-WA0006" src="https://github.com/user-attachments/assets/bbbaf0c0-2ca0-45d4-a6ea-da18f27d9e36" />

## Using the MySQL database (optional)
1. Run `database.sql` in MySQL.
2. Set your MySQL username and password in `JobRecommendationSystem.java` (`DB_USER`, `DB_PASS`).
3. Add the MySQL JDBC driver (mysql-connector-j) to the classpath.

## AI assistance
AI tools (Claude) were used to help generate code snippets, design the APIs and improve the implementation, as encouraged in the PBL instructions.
