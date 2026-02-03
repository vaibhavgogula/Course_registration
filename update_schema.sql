-- Add role column to students if not exists
ALTER TABLE students ADD COLUMN role VARCHAR(20) DEFAULT 'STUDENT';

-- Insert or Update the specific Admin user
INSERT INTO students (name, email, password, role) 
VALUES ('Admin', 'admin@gmail.com', 'admin@1234', 'ADMIN')
ON DUPLICATE KEY UPDATE role='ADMIN', password='admin@1234';
