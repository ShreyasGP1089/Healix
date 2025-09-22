-- Test appointments for cancel functionality
-- This script adds sample medical tickets for testing

-- First, let's check what users exist
SELECT 'Current Users:' as info;
SELECT id, name, email, role FROM users WHERE role IN ('PATIENT', 'DOCTOR') ORDER BY role, name;

-- Add some test appointments for john.smith@email.com (patient)
INSERT INTO medical_tickets (disease_category, created_at, appointment_time, patient_id, doctor_id, pre_diagnosis, final_report, status, appointment_date, done) VALUES
-- Test appointment 1: PENDING (can be cancelled or confirmed)
('Cardiology', NOW() - INTERVAL '1 day', '10:00:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'), 
 'Test appointment for cancel functionality. Patient experiencing chest discomfort.', 
 NULL, 
 'PENDING', 
 NOW() + INTERVAL '2 days', 
 false),

-- Test appointment 2: PENDING (another one to test)
('General Medicine', NOW() - INTERVAL '2 hours', '14:30:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com'), 
 'Routine checkup appointment. Testing appointment management features.', 
 NULL, 
 'PENDING', 
 NOW() + INTERVAL '1 day', 
 false),

-- Test appointment 3: CONFIRMED (cannot be cancelled)
('Dermatology', NOW() - INTERVAL '3 days', '09:15:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com'), 
 'Skin condition follow-up. Already confirmed appointment.', 
 NULL, 
 'CONFIRMED', 
 NOW() + INTERVAL '3 days', 
 false),

-- Test appointment 4: COMPLETED (cannot be cancelled)
('Orthopedics', NOW() - INTERVAL '1 week', '11:00:00', 
 (SELECT id FROM users WHERE email = 'john.smith@email.com'), 
 (SELECT id FROM users WHERE email = 'dr.mark.thompson@healix.com'), 
 'Knee pain evaluation. Appointment already completed.', 
 'Patient diagnosed with minor knee strain. Recommended rest and physical therapy.', 
 'COMPLETED', 
 NOW() - INTERVAL '3 days', 
 true);

-- Show the created appointments
SELECT 'Created Test Appointments:' as info;
SELECT 
    mt.id,
    mt.disease_category,
    mt.status,
    mt.appointment_date,
    u1.name as patient_name,
    u2.name as doctor_name,
    mt.pre_diagnosis,
    CASE 
        WHEN mt.status = 'PENDING' THEN '✅ Can be cancelled or confirmed'
        WHEN mt.status = 'CONFIRMED' THEN '❌ Cannot be cancelled (already confirmed)'
        WHEN mt.status = 'COMPLETED' THEN '❌ Cannot be cancelled (already completed)'
        WHEN mt.status = 'CANCELLED' THEN '❌ Already cancelled'
        ELSE '❓ Unknown status'
    END as action_status
FROM medical_tickets mt
JOIN users u1 ON mt.patient_id = u1.id
JOIN users u2 ON mt.doctor_id = u2.id
WHERE u1.email = 'john.smith@email.com'
ORDER BY mt.created_at DESC;

-- Show appointment counts by status
SELECT 'Appointment Counts by Status:' as info;
SELECT 
    status,
    COUNT(*) as count,
    CASE 
        WHEN status = 'PENDING' THEN 'Can be cancelled or confirmed'
        WHEN status = 'CONFIRMED' THEN 'Cannot be cancelled'
        WHEN status = 'COMPLETED' THEN 'Cannot be cancelled'
        WHEN status = 'CANCELLED' THEN 'Already cancelled'
        ELSE 'Unknown'
    END as description
FROM medical_tickets mt
JOIN users u ON mt.patient_id = u.id
WHERE u.email = 'john.smith@email.com'
GROUP BY status
ORDER BY status;
