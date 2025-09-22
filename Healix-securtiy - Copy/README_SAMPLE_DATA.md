# Sample Data for Healix Dashboard Testing

## How to Use the Sample Data

### 1. **Run the SQL Script**
```bash
# Connect to your PostgreSQL database
psql -h localhost -U postgres -d Healix

# Run the sample data script
\i sample_data.sql
```

### 2. **Test Users Created**

#### **Patients (for Patient Dashboard):**
- **Email**: `john.smith@email.com` | **Password**: `password123`
- **Email**: `sarah.johnson@email.com` | **Password**: `password123`
- **Email**: `michael.brown@email.com` | **Password**: `password123`
- **Email**: `emily.davis@email.com` | **Password**: `password123`
- **Email**: `david.wilson@email.com` | **Password**: `password123`

#### **Doctors (for Doctor Dashboard):**
- **Email**: `dr.jane.smith@healix.com` | **Password**: `password123`
- **Email**: `dr.robert.johnson@healix.com` | **Password**: `password123`
- **Email**: `dr.lisa.anderson@healix.com` | **Password**: `password123`
- **Email**: `dr.mark.thompson@healix.com` | **Password**: `password123`

#### **Admin:**
- **Email**: `admin@healix.com` | **Password**: `password123`

### 3. **Sample Data Includes:**

#### **Patient Information:**
- Complete medical profiles with allergies, medical history, medications
- Emergency contacts and blood types
- Different medical conditions (diabetes, hypertension, asthma, etc.)

#### **Appointments:**
- **Various Statuses**: PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED
- **Different Specialties**: Cardiology, Neurology, Dermatology, Orthopedics
- **Time Ranges**: Past appointments (completed) and future appointments
- **Pre-diagnosis**: Bot-generated pre-diagnosis for each appointment
- **Final Reports**: Medical reports for completed appointments

### 4. **Testing the Dashboards:**

#### **Patient Dashboard Testing:**
1. Login with any patient email (e.g., `john.smith@email.com`)
2. You'll see:
   - Total appointments count
   - Upcoming appointments
   - Completed appointments
   - Account verification status
   - All medical tickets with status badges

#### **Doctor Dashboard Testing:**
1. Login with any doctor email (e.g., `dr.jane.smith@healix.com`)
2. You'll see:
   - Total patients count
   - Pending reviews
   - Completed appointments today
   - Patient appointments with status management buttons

### 5. **Sample Appointment Data:**

#### **John Smith (Patient):**
- **Completed**: Cardiology appointment with final report
- **Pending**: Follow-up cardiology appointment
- **Confirmed**: Routine cardiac checkup

#### **Sarah Johnson (Patient):**
- **Completed**: Neurology appointment for headaches
- **Confirmed**: Neurological evaluation for new symptoms
- **Pending**: Sleep study follow-up

#### **Dr. Jane Smith (Doctor):**
- **Patients**: John Smith, David Wilson
- **Specialty**: Cardiology
- **Appointments**: Various cardiac consultations

### 6. **Features You Can Test:**

#### **Patient Dashboard:**
- View all appointments with status badges
- See pre-diagnosis and final reports
- View appointment statistics
- Account status verification

#### **Doctor Dashboard:**
- View patient appointments
- Update appointment status (Confirm, Start, Complete)
- See patient information
- Manage appointment lifecycle

### 7. **Database Tables Populated:**
- `users` - 10 users (5 patients, 4 doctors, 1 admin)
- `patient_info` - 5 complete patient profiles
- `doctor_info` - 4 doctor profiles with specializations
- `medical_tickets` - 12 appointments with various statuses

### 8. **Password Note:**
All test users have the password: `password123`
(Encrypted with BCrypt in the database)

### 9. **Quick Test Commands:**
```sql
-- Check if data was inserted correctly
SELECT COUNT(*) FROM users WHERE role = 'PATIENT';
SELECT COUNT(*) FROM users WHERE role = 'DOCTOR';
SELECT COUNT(*) FROM medical_tickets;

-- View appointments by status
SELECT status, COUNT(*) FROM medical_tickets GROUP BY status;

-- View patient appointments
SELECT u.name, mt.disease_category, mt.status, mt.appointment_date 
FROM medical_tickets mt 
JOIN users u ON mt.patient_id = u.id 
WHERE u.email = 'john.smith@email.com';
```

This sample data will give you a comprehensive testing environment for both patient and doctor dashboards with realistic medical scenarios!
