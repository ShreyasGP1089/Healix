-- Check if test user exists
SELECT id, user_id, name, email, role, is_account_verified 
FROM users 
WHERE email = 'john.smith@email.com';

-- Check total users
SELECT COUNT(*) as total_users FROM users;

-- Check users by role
SELECT role, COUNT(*) as count 
FROM users 
GROUP BY role;
