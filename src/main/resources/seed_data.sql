-- Users
INSERT INTO users (email, password, role) VALUES 
('admin@college.edu', '$2b$10$Eswrkbchpvsr4DTKA8nrgO2r2tiDdH8K3J7V6NZBvzb8PR6e/kYT6', 'ADMIN'),
('s1@college.edu', '$2b$10$Eswrkbchpvsr4DTKA8nrgO2r2tiDdH8K3J7V6NZBvzb8PR6e/kYT6', 'STUDENT'),
('s2@college.edu', '$2b$10$Eswrkbchpvsr4DTKA8nrgO2r2tiDdH8K3J7V6NZBvzb8PR6e/kYT6', 'STUDENT'),
('s3@college.edu', '$2b$10$Eswrkbchpvsr4DTKA8nrgO2r2tiDdH8K3J7V6NZBvzb8PR6e/kYT6', 'STUDENT'),
('s4@college.edu', '$2b$10$Eswrkbchpvsr4DTKA8nrgO2r2tiDdH8K3J7V6NZBvzb8PR6e/kYT6', 'STUDENT'),
('s5@college.edu', '$2b$10$Eswrkbchpvsr4DTKA8nrgO2r2tiDdH8K3J7V6NZBvzb8PR6e/kYT6', 'STUDENT');

-- Students (Linked to Users)
-- Assuming User IDs 2-6 are the students. Adjust IDs as needed for your DB.
INSERT INTO students (user_id, name, roll_no, branch, cgpa, graduation_year, resume_uploaded, resume_url) VALUES
(2, 'Amit Sharma', '101', 'CSE', 8.5, 2025, true, 'https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf'),
(3, 'Priya Patel', '102', 'IT', 9.2, 2025, true, 'https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf'),
(4, 'Rahul Verma', '103', 'ECE', 7.8, 2025, false, NULL),
(5, 'Sneha Gupta', '104', 'CSE', 8.9, 2025, true, 'https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf'),
(6, 'Vikram Singh', '105', 'MECH', 7.5, 2025, false, NULL);

-- Companies
INSERT INTO companies (name, location, description) VALUES
('Google', 'Bangalore', 'Leading tech company specializing in internet services.'),
('Microsoft', 'Hyderabad', 'Global technology corporation producing software and hardware.'),
('Amazon', 'Chennai', 'E-commerce and cloud computing giant.'),
('TCS', 'Mumbai', 'IT services, consulting and business solutions.'),
('Infosys', 'Bangalore', 'Global leader in next-generation digital services and consulting.');

-- Jobs
-- Assuming Company IDs 1-5
INSERT INTO jobs (company_id, role, type, description, min_cgpa, graduation_year, deadline, posted_date, status) VALUES
(1, 'Software Engineer', 'FULL_TIME', 'Develop scalable web applications.', 8.5, 2025, '2025-05-01', '2024-12-01', 'ACTIVE'),
(2, 'Data Science Intern', 'INTERNSHIP', 'Work on ML models and data analysis.', 8.0, 2025, '2025-04-15', '2024-12-05', 'ACTIVE'),
(3, 'SDE-1', 'FULL_TIME', 'Backend development with Java and AWS.', 7.5, 2025, '2025-06-01', '2024-12-10', 'ACTIVE'),
(4, 'System Engineer', 'FULL_TIME', 'Core infrastructure and systems.', 7.0, 2025, '2025-05-20', '2024-12-15', 'ACTIVE'),
(5, 'Frontend Developer', 'FULL_TIME', 'React and UI development.', 7.5, 2025, '2025-05-10', '2024-12-20', 'ACTIVE');

-- Applications
-- Student 1 (Amit) applied to Google & Microsoft
INSERT INTO applications (student_id, job_id, status, applied_date, remarks) VALUES
(1, 1, 'SHORTLISTED', '2025-01-10', 'Resume looks good'),
(1, 2, 'APPLIED', '2025-01-12', NULL);

-- Student 2 (Priya) applied to Google
INSERT INTO applications (student_id, job_id, status, applied_date, remarks) VALUES
(2, 1, 'SELECTED', '2025-01-05', 'Outstanding performance in interviews');

-- Student 4 (Sneha) applied to Amazon
INSERT INTO applications (student_id, job_id, status, applied_date, remarks) VALUES
(4, 3, 'REJECTED', '2025-01-15', 'CGPA criteria not met');
