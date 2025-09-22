-- Add test appointments for John Smith
INSERT INTO medical_tickets (
    patient_id, 
    doctor_id, 
    disease_category, 
    status, 
    appointment_date, 
    pre_diagnosis, 
    final_report, 
    done, 
    created_at, 
    updated_at
) VALUES 
(
    (SELECT id FROM users WHERE email = 'john.smith@email.com'),
    (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'),
    'Cardiology',
    'CONFIRMED',
    '2025-09-25 10:00:00',
    'Routine cardiac checkup - patient reports occasional chest discomfort',
    NULL,
    false,
    NOW(),
    NOW()
),
(
    (SELECT id FROM users WHERE email = 'john.smith@email.com'),
    (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com'),
    'General Medicine',
    'PENDING',
    '2025-09-30 14:30:00',
    'Follow-up consultation for blood pressure management',
    NULL,
    false,
    NOW(),
    NOW()
),
(
    (SELECT id FROM users WHERE email = 'john.smith@email.com'),
    (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com'),
    'Neurology',
    'COMPLETED',
    '2025-09-15 09:00:00',
    'Headache evaluation - patient reports frequent migraines',
    'Patient diagnosed with tension headaches. Prescribed medication and lifestyle changes.',
    true,
    NOW(),
    NOW()
);
