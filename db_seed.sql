-- 1. Create a Student linked to the current user (Assuming you are logged in as 'student' user)
-- First, find your user ID. If you just created a user 'student', it might have ID 1 or similar.
-- Or better, ensure we have a student linked to a user.

-- Insert Demo Admin/Student Users if not exist
INSERT INTO users (name, email, password, role, is_active)
VALUES 
(N'Nguyễn Văn Student', 'student@example.com', '123', 'student', 1);

-- Get the ID of the newly created student user (assuming it's the last one)
-- DECLARE @userId BIGINT = SCOPE_IDENTITY(); 
-- FOR MANUAL EXECUTION: Check the 'users' table and find the ID. 
-- Let's assume User ID 1 is the student for now or just update the existing one.

-- 2. Insert Faculty, Major, Class
INSERT INTO faculties (code, name, status) VALUES ('CNTT', N'Công nghệ Quy hoạch', 'active');
INSERT INTO majors (faculty_id, code, name, status) VALUES ((SELECT MAX(id) FROM faculties), 'KTPM', N'Kỹ thuật Phần mềm', 'active');
INSERT INTO classes (major_id, code, name, course_year, status) VALUES ((SELECT MAX(id) FROM majors), 'NNA01', N'Đại học NNA 01 - K21', '2021-2025', 'active');

-- 3. Insert Student Record linked to the User
-- REPLACE '1' with your actual User ID from the 'users' table!
INSERT INTO students (user_id, student_code, full_name, email, class_id, major_id, faculty_id, status)
VALUES 
(
    (SELECT TOP 1 id FROM users WHERE role='student' ORDER BY id DESC), -- Link to the latest student user
    'SV001', 
    N'Đái Kim Ngôn', 
    'ngon@example.com', 
    (SELECT MAX(id) FROM classes),
    (SELECT MAX(id) FROM majors),
    (SELECT MAX(id) FROM faculties),
    'studying'
);

-- 4. Insert Lecturer
INSERT INTO lecturers (lecturer_code, full_name, email, faculty_id, status)
VALUES ('GV001', N'Lê Văn C', 'levanc@example.com', (SELECT MAX(id) FROM faculties), 'working');
INSERT INTO lecturers (lecturer_code, full_name, email, faculty_id, status)
VALUES ('GV002', N'Nguyễn Văn A', 'nguyenvana@example.com', (SELECT MAX(id) FROM faculties), 'working');

-- 5. Insert Courses (ENG101, ENG102)
INSERT INTO courses (major_id, code, name, credits, theory_hours, practice_hours, status) VALUES 
((SELECT MAX(id) FROM majors), 'ENG101', N'Tiếng Anh cơ bản 1', 3, 30, 15, 'active'),
((SELECT MAX(id) FROM majors), 'ENG102', N'Tiếng Anh cơ bản 2', 3, 30, 15, 'active');

-- 6. Insert Course Classes
-- ENG101: Sat (Thứ 7), Period 2-4
INSERT INTO course_classes (course_id, lecturer_id, classroom, semester, school_year, day_of_week, period_from, period_to, status)
VALUES 
(
    (SELECT id FROM courses WHERE code='ENG101'),
    (SELECT id FROM lecturers WHERE lecturer_code='GV001'),
    'P103', 'Fall2024', '2024-2025', '7', '2', '4', 'active'
);
-- ENG102: Tue (Thứ 3), Period 1-3
INSERT INTO course_classes (course_id, lecturer_id, classroom, semester, school_year, day_of_week, period_from, period_to, status)
VALUES 
(
    (SELECT id FROM courses WHERE code='ENG102'),
    (SELECT id FROM lecturers WHERE lecturer_code='GV002'),
    'P109', 'Fall2024', '2024-2025', '3', '1', '3', 'active'
);

-- 7. Enroll Student
INSERT INTO course_class_student (course_class_id, student_id, enrolled_at, status)
SELECT id, (SELECT MAX(id) FROM students), SYSDATETIME(), 'enrolled' FROM course_classes WHERE deleted_at IS NULL;

-- 8. Add Grades matching Screenshot
-- ENG101
INSERT INTO grades (course_class_id, student_id, attendance_score, midterm_score, final_score, total_score, gpa, letter_grade, status, created_at)
VALUES 
(
    (SELECT TOP 1 id FROM course_classes WHERE course_id=(SELECT id FROM courses WHERE code='ENG101') ORDER BY id DESC),
    (SELECT MAX(id) FROM students),
    10, 4, 7, 6.4, 2.5, 'C+', 'passed', SYSDATETIME()
);
-- ENG102
INSERT INTO grades (course_class_id, student_id, attendance_score, midterm_score, final_score, total_score, gpa, letter_grade, status, created_at)
VALUES 
(
    (SELECT TOP 1 id FROM course_classes WHERE course_id=(SELECT id FROM courses WHERE code='ENG102') ORDER BY id DESC),
    (SELECT MAX(id) FROM students),
    8, 9, 6, 7.1, 3.0, 'B', 'passed', SYSDATETIME()
);
