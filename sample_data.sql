USE student_management;
INSERT INTO students (roll_no, full_name, department, email, phone, year_of_study)
VALUES
('CSE001', 'Ananya Kumar', 'CSE', 'ananya@example.com', '9876543210', 3),
('CSE002', 'Rahul S', 'CSE', 'rahul@example.com', '9876543211', 2)
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);
