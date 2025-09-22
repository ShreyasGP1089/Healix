-- Sample SQL Data for Healix Dashboard Testing
-- Run this SQL script to populate your database with test data

-- Clear existing data (optional - be careful in production!)
-- DELETE FROM medical_tickets;
-- DELETE FROM patient_info;
-- DELETE FROM doctor_info;
-- DELETE FROM users;

-- Insert sample users
INSERT INTO users (user_id, name, email, password, role, is_account_verified, created_at, updated_at) VALUES
-- Patients
('PAT001', 'John Smith', 'john.smith@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'PATIENT', true, NOW(), NOW()),
('PAT002', 'Sarah Johnson', 'sarah.johnson@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'PATIENT', true, NOW(), NOW()),
('PAT003', 'Michael Brown', 'michael.brown@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'PATIENT', true, NOW(), NOW()),
('PAT004', 'Emily Davis', 'emily.davis@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'PATIENT', true, NOW(), NOW()),
('PAT005', 'David Wilson', 'david.wilson@email.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'PATIENT', false, NOW(), NOW()),

-- Doctors
('DOC001', 'Dr. Jane Smith', 'dr.jane.smith@healix.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'DOCTOR', true, NOW(), NOW()),
('DOC002', 'Dr. Robert Johnson', 'dr.robert.johnson@healix.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'DOCTOR', true, NOW(), NOW()),
('DOC003', 'Dr. Lisa Anderson', 'dr.lisa.anderson@healix.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'DOCTOR', true, NOW(), NOW()),
('DOC004', 'Dr. Mark Thompson', 'dr.mark.thompson@healix.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'DOCTOR', true, NOW(), NOW()),

-- Admin
('ADM001', 'Admin User', 'admin@healix.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj4J/8KzKz2K', 'ADMIN', true, NOW(), NOW());

-- Insert patient information
INSERT INTO patient_info (name, email, phone, date_of_birth, gender, address, emergency_contact, emergency_phone, blood_type, allergies, medical_history, current_medications, user_id) VALUES
('John Smith', 'john.smith@email.com', '+1-555-0101', '1985-03-15', 'Male', '123 Main St, New York, NY 10001', 'Mary Smith', '+1-555-0102', 'O+', 'Penicillin, Shellfish', 'Diabetes Type 2, Hypertension', 'Metformin 500mg, Lisinopril 10mg', (SELECT id FROM users WHERE email = 'john.smith@email.com')),
('Sarah Johnson', 'sarah.johnson@email.com', '+1-555-0201', '1990-07-22', 'Female', '456 Oak Ave, Los Angeles, CA 90210', 'Tom Johnson', '+1-555-0202', 'A-', 'Latex', 'Asthma, Seasonal Allergies', 'Albuterol inhaler, Loratadine 10mg', (SELECT id FROM users WHERE email = 'sarah.johnson@email.com')),
('Michael Brown', 'michael.brown@email.com', '+1-555-0301', '1978-11-08', 'Male', '789 Pine St, Chicago, IL 60601', 'Jennifer Brown', '+1-555-0302', 'B+', 'None', 'High Cholesterol', 'Atorvastatin 20mg', (SELECT id FROM users WHERE email = 'michael.brown@email.com')),
('Emily Davis', 'emily.davis@email.com', '+1-555-0401', '1992-05-14', 'Female', '321 Elm St, Houston, TX 77001', 'James Davis', '+1-555-0402', 'AB+', 'Ibuprofen', 'Migraine, Anxiety', 'Sumatriptan 50mg, Sertraline 100mg', (SELECT id FROM users WHERE email = 'emily.davis@email.com')),
('David Wilson', 'david.wilson@email.com', '+1-555-0501', '1988-12-03', 'Male', '654 Maple Dr, Phoenix, AZ 85001', 'Susan Wilson', '+1-555-0502', 'O-', 'Aspirin', 'None', 'None', (SELECT id FROM users WHERE email = 'david.wilson@email.com'));

-- Insert doctor information
INSERT INTO doctor_info (name, email, phone, specialization, experience_years, qualification, hospital_affiliation, user_id) VALUES
('Dr. Jane Smith', 'dr.jane.smith@healix.com', '+1-555-1001', 'Cardiology', 15, 'MD, FACC', 'New York General Hospital', (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com')),
('Dr. Robert Johnson', 'dr.robert.johnson@healix.com', '+1-555-1002', 'Neurology', 12, 'MD, PhD', 'Los Angeles Medical Center', (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com')),
('Dr. Lisa Anderson', 'dr.lisa.anderson@healix.com', '+1-555-1003', 'Dermatology', 8, 'MD, FAAD', 'Chicago Skin Clinic', (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com')),
('Dr. Mark Thompson', 'dr.mark.thompson@healix.com', '+1-555-1004', 'Orthopedics', 20, 'MD, FACS', 'Houston Orthopedic Center', (SELECT id FROM users WHERE email = 'dr.mark.thompson@healix.com'));

-- Insert medical tickets (appointments)
INSERT INTO medical_tickets (disease_category, created_at, appointment_time, patient_id, doctor_id, pre_diagnosis, final_report, status, appointment_date, done) VALUES
-- John Smith's appointments
('Cardiology', NOW() - INTERVAL '5 days', '10:30:00', (SELECT id FROM users WHERE email = 'john.smith@email.com'), (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'), 'Chest pain and shortness of breath during exercise. Possible angina based on symptoms.', 'Patient diagnosed with stable angina. Recommended lifestyle changes and medication. Follow-up in 3 months.', 'COMPLETED', NOW() - INTERVAL '2 days', true),
('Cardiology', NOW() - INTERVAL '2 days', '14:00:00', (SELECT id FROM users WHERE email = 'john.smith@email.com'), (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'), 'Follow-up appointment for angina management. Need to discuss medication effectiveness.', NULL, 'PENDING', NOW() + INTERVAL '3 days', false),

-- Sarah Johnson's appointments
('Neurology', NOW() - INTERVAL '7 days', '09:15:00', (SELECT id FROM users WHERE email = 'sarah.johnson@email.com'), (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com'), 'Frequent headaches and dizziness. Possible migraine or neurological issue.', 'Diagnosed with tension headaches. Prescribed preventive medication and stress management techniques.', 'COMPLETED', NOW() - INTERVAL '4 days', true),
('Neurology', NOW() - INTERVAL '1 day', '11:00:00', (SELECT id FROM users WHERE email = 'sarah.johnson@email.com'), (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com'), 'New symptoms: numbness in left hand and occasional vision blur. Need neurological evaluation.', NULL, 'CONFIRMED', NOW() + INTERVAL '1 day', false),

-- Michael Brown's appointments
('Dermatology', NOW() - INTERVAL '10 days', '15:30:00', (SELECT id FROM users WHERE email = 'michael.brown@email.com'), (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com'), 'Persistent rash on arms and chest. Possible allergic reaction or skin condition.', 'Diagnosed with contact dermatitis. Prescribed topical steroid cream and advised to avoid suspected allergens.', 'COMPLETED', NOW() - INTERVAL '6 days', true),
('Dermatology', NOW() - INTERVAL '3 days', '13:45:00', (SELECT id FROM users WHERE email = 'michael.brown@email.com'), (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com'), 'Follow-up for dermatitis treatment. Need to assess healing progress.', NULL, 'IN_PROGRESS', NOW(), false),

-- Emily Davis's appointments
('Orthopedics', NOW() - INTERVAL '8 days', '16:00:00', (SELECT id FROM users WHERE email = 'emily.davis@email.com'), (SELECT id FROM users WHERE email = 'dr.mark.thompson@healix.com'), 'Lower back pain after lifting heavy objects. Possible muscle strain or disc issue.', 'Diagnosed with lumbar muscle strain. Prescribed physical therapy and pain management. Avoid heavy lifting.', 'COMPLETED', NOW() - INTERVAL '5 days', true),
('Orthopedics', NOW() - INTERVAL '1 day', '10:15:00', (SELECT id FROM users WHERE email = 'emily.davis@email.com'), (SELECT id FROM users WHERE email = 'dr.mark.thompson@healix.com'), 'Knee pain during running. Need evaluation for possible sports injury.', NULL, 'PENDING', NOW() + INTERVAL '2 days', false),

-- David Wilson's appointments (new patient)
('General Medicine', NOW() - INTERVAL '1 day', '12:30:00', (SELECT id FROM users WHERE email = 'david.wilson@email.com'), (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'), 'Annual checkup and general health assessment. No specific complaints.', NULL, 'PENDING', NOW() + INTERVAL '5 days', false);

-- Additional appointments for testing different statuses
INSERT INTO medical_tickets (disease_category, created_at, appointment_time, patient_id, doctor_id, pre_diagnosis, final_report, status, appointment_date, done) VALUES
-- More appointments for John Smith
('Cardiology', NOW() - INTERVAL '1 day', '09:00:00', (SELECT id FROM users WHERE email = 'john.smith@email.com'), (SELECT id FROM users WHERE email = 'dr.jane.smith@healix.com'), 'Routine cardiac checkup. Monitoring blood pressure and cholesterol levels.', NULL, 'CONFIRMED', NOW() + INTERVAL '7 days', false),

-- More appointments for Sarah Johnson
('Neurology', NOW(), '14:30:00', (SELECT id FROM users WHERE email = 'sarah.johnson@email.com'), (SELECT id FROM users WHERE email = 'dr.robert.johnson@healix.com'), 'Sleep study follow-up. Discussing results and treatment options for sleep apnea.', NULL, 'PENDING', NOW() + INTERVAL '10 days', false),

-- More appointments for Michael Brown
('Dermatology', NOW() - INTERVAL '2 days', '11:30:00', (SELECT id FROM users WHERE email = 'michael.brown@email.com'), (SELECT id FROM users WHERE email = 'dr.lisa.anderson@healix.com'), 'Annual skin cancer screening. Full body examination recommended.', NULL, 'CONFIRMED', NOW() + INTERVAL '14 days', false),

-- More appointments for Emily Davis
('Orthopedics', NOW() - INTERVAL '3 days', '15:00:00', (SELECT id FROM users WHERE email = 'emily.davis@email.com'), (SELECT id FROM users WHERE email = 'dr.mark.thompson@healix.com'), 'Physical therapy follow-up. Assessing progress after back injury treatment.', NULL, 'PENDING', NOW() + INTERVAL '6 days', false);

-- Update sequences to avoid conflicts (if using PostgreSQL)
-- SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
-- SELECT setval('patient_info_id_seq', (SELECT MAX(id) FROM patient_info));
-- SELECT setval('doctor_info_id_seq', (SELECT MAX(id) FROM doctor_info));
-- SELECT setval('medical_tickets_id_seq', (SELECT MAX(id) FROM medical_tickets));

-- Verify the data
SELECT 'Users' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'Patient Info' as table_name, COUNT(*) as count FROM patient_info
UNION ALL
SELECT 'Doctor Info' as table_name, COUNT(*) as count FROM doctor_info
UNION ALL
SELECT 'Medical Tickets' as table_name, COUNT(*) as count FROM medical_tickets;

-- Show sample data
SELECT 'Sample Users:' as info;
SELECT user_id, name, email, role, is_account_verified FROM users LIMIT 5;

SELECT 'Sample Appointments:' as info;
SELECT 
    mt.id,
    mt.disease_category,
    mt.status,
    mt.appointment_date,
    u1.name as patient_name,
    u2.name as doctor_name,
    mt.pre_diagnosis
FROM medical_tickets mt
JOIN users u1 ON mt.patient_id = u1.id
JOIN users u2 ON mt.doctor_id = u2.id
ORDER BY mt.appointment_date DESC
LIMIT 10;
