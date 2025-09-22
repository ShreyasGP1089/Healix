-- Check appointments for John Smith
SELECT 
    mt.id,
    mt.disease_category,
    mt.status,
    mt.appointment_date,
    mt.pre_diagnosis,
    u.name as patient_name,
    u.email as patient_email
FROM medical_tickets mt
JOIN users u ON mt.patient_id = u.id
WHERE u.email = 'john.smith@email.com';

-- Check all medical tickets
SELECT COUNT(*) as total_appointments FROM medical_tickets;

-- Check appointments by status
SELECT status, COUNT(*) as count 
FROM medical_tickets 
GROUP BY status;
