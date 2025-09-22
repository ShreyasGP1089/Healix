-- Quick test appointments for cancel functionality
-- Run this to add test appointments for john.smith@email.com

-- Add 3 test appointments with different statuses
INSERT INTO medical_tickets (disease_category, created_at, appointment_time, patient_id, doctor_id, pre_diagnosis, status, appointment_date, done) VALUES

-- PENDING appointment (can be cancelled or confirmed)
('Cardiology', NOW() - INTERVAL '1 hour', '10:00:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'), 
 'Test appointment for cancel functionality', 
 'PENDING', 
 NOW() + INTERVAL '1 day', 
 false),

-- Another PENDING appointment
('General Medicine', NOW() - INTERVAL '30 minutes', '14:00:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com'), 
 'Another test appointment for testing', 
 'PENDING', 
 NOW() + INTERVAL '2 days', 
 false),

-- CONFIRMED appointment (cannot be cancelled)
('Dermatology', NOW() - INTERVAL '2 days', '09:00:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com'), 
 'Already confirmed appointment', 
 'CONFIRMED', 
 NOW() + INTERVAL '3 days', 
 false);

-- Show what was created
SELECT 
    mt.id,
    mt.disease_category,
    mt.status,
    mt.appointment_date,
    u2.name as doctor_name
FROM medical_tickets mt
JOIN users u1 ON mt.patient_id = u1.id
JOIN users u2 ON mt.doctor_id = u2.id
WHERE u1.email = 'john.smith@email.com'
ORDER BY mt.created_at DESC
LIMIT 5;
