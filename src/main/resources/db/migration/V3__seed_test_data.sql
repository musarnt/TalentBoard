-- V3: Seed test data for demonstration
-- All test user passwords follow the pattern: Role123!
-- Admin already exists from V2 (admin@talentboard.com / Admin123!)

-- ===================== RECRUITERS =====================
INSERT INTO users (first_name, last_name, email, password, role, phone, active)
VALUES
    ('Laura', 'Martinez', 'laura.martinez@talentboard.com',
     '$2b$10$99fp4RzshFDOxDVCD.6yAOur10DmG5jdVsf5yPNKLuWuaumAVvKGy',
     'RECRUITER', '+57 300 111 2222', TRUE),
    ('Carlos', 'Restrepo', 'carlos.restrepo@talentboard.com',
     '$2b$10$99fp4RzshFDOxDVCD.6yAOur10DmG5jdVsf5yPNKLuWuaumAVvKGy',
     'RECRUITER', '+57 300 333 4444', TRUE);

-- ===================== CANDIDATES =====================
INSERT INTO users (first_name, last_name, email, password, role, phone, active)
VALUES
    ('Ana', 'Lopez', 'ana.lopez@email.com',
     '$2b$10$CeYnuDs..dFh0y1fZpGR7e6aNSr38fxwSc7OQxCDvKX6IIW4uptra',
     'CANDIDATE', '+57 311 555 6666', TRUE),
    ('Miguel', 'Torres', 'miguel.torres@email.com',
     '$2b$10$CeYnuDs..dFh0y1fZpGR7e6aNSr38fxwSc7OQxCDvKX6IIW4uptra',
     'CANDIDATE', '+57 311 777 8888', TRUE),
    ('Sofia', 'Hernandez', 'sofia.hernandez@email.com',
     '$2b$10$CeYnuDs..dFh0y1fZpGR7e6aNSr38fxwSc7OQxCDvKX6IIW4uptra',
     'CANDIDATE', NULL, TRUE);

-- ===================== VACANCIES =====================
-- recruiter_id = 2 (Laura), 3 (Carlos) — admin is id 1 from V2
INSERT INTO vacancies (title, description, category, work_modality, salary_min, salary_max, status, publication_date, recruiter_id)
VALUES
    ('Senior Java Developer', 'We are looking for an experienced Java developer with Spring Boot expertise to join our backend team. Must have 3+ years of experience with microservices architecture.',
     'Engineering', 'REMOTE', 8000000, 12000000, 'OPEN', CURRENT_DATE, 2),
    ('UX/UI Designer', 'Creative designer needed for our product team. Experience with Figma and user research required. Portfolio review is part of the process.',
     'Design', 'HYBRID', 5000000, 7000000, 'OPEN', CURRENT_DATE, 2),
    ('Data Analyst', 'Seeking a data analyst proficient in SQL, Python, and visualization tools. Experience with Power BI or Tableau is a plus.',
     'Data', 'ON_SITE', 6000000, 9000000, 'OPEN', CURRENT_DATE, 3),
    ('Project Manager', 'Experienced PM to lead cross-functional teams. PMP or Scrum Master certification preferred.',
     'Management', 'HYBRID', NULL, NULL, 'DRAFT', NULL, 3),
    ('Frontend Developer', 'React developer needed for our web platform. Must have experience with TypeScript and modern CSS frameworks.',
     'Engineering', 'REMOTE', 6000000, 9000000, 'CLOSED', '2025-01-15', 2);

-- ===================== APPLICATIONS =====================
-- candidate_id: 4 (Ana), 5 (Miguel), 6 (Sofia)
-- vacancy_id: 1 (Java Dev), 2 (UX), 3 (Data), 5 (Frontend)
INSERT INTO applications (candidate_id, vacancy_id, status, observations, application_date)
VALUES
    (4, 1, 'INTERVIEW_SCHEDULED', 'Strong Spring Boot background. Proceed to technical interview.', CURRENT_DATE - INTERVAL '5 days'),
    (5, 1, 'REVIEWING', NULL, CURRENT_DATE - INTERVAL '3 days'),
    (4, 2, 'APPLIED', NULL, CURRENT_DATE - INTERVAL '2 days'),
    (6, 3, 'INTERVIEWED', 'Good SQL skills demonstrated in first round.', CURRENT_DATE - INTERVAL '7 days'),
    (5, 3, 'APPLIED', NULL, CURRENT_DATE - INTERVAL '1 day'),
    (6, 1, 'REJECTED', 'Insufficient experience with microservices.', CURRENT_DATE - INTERVAL '10 days');

-- ===================== INTERVIEWS =====================
-- application_id: 1 (Ana→Java), 4 (Sofia→Data)
-- interviewer_id: 2 (Laura), 3 (Carlos)
INSERT INTO interviews (application_id, interviewer_id, interview_date, interview_time, type, result, observations)
VALUES
    (1, 2, CURRENT_DATE + INTERVAL '3 days', '10:00', 'TECHNICAL', 'PENDING', NULL),
    (4, 3, CURRENT_DATE - INTERVAL '2 days', '14:00', 'TECHNICAL', 'APPROVED', 'Excellent SQL and Python skills. Recommended for HR round.'),
    (4, 3, CURRENT_DATE + INTERVAL '5 days', '11:00', 'HR', 'PENDING', NULL);