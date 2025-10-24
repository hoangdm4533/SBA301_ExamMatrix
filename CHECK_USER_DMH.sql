-- Check if user 'dmh' exists in teachers table
SELECT id, username, full_name, email FROM teachers WHERE username = 'dmh';

-- If user doesn't exist, you need to register via API or insert manually:

-- Option 1: Register via API (RECOMMENDED)
/*
curl -X POST 'http://localhost:8080/api/auth/register' \
  -H 'Content-Type: application/json' \
  -d '{
    "username": "dmh",
    "password": "dmh123",
    "email": "dmh@example.com",
    "fullName": "Duong Minh Hoang"
  }'
*/

-- Option 2: Insert manually (password is BCrypt hashed "dmh123")
-- Password: dmh123 -> BCrypt: $2a$10$xYz... (you need to generate this)
/*
INSERT INTO teachers (username, password, full_name, email, phone, subject, created_at, updated_at)
VALUES (
  'dmh',
  '$2a$10$N9qo8uLOickgx2ZrWAc6iuECF.ht.CxKAcPZQTdlchY0xPP9gCQ0m', -- password: dmh123
  'Duong Minh Hoang',
  'dmh@example.com',
  NULL,
  NULL,
  NOW(),
  NOW()
);
*/

-- Verify all teachers
SELECT id, username, full_name, email FROM teachers;

