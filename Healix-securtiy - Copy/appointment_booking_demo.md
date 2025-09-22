# Appointment Booking System

This document demonstrates the appointment booking system integrated with the role-based authentication.

## Database Structure

The MedicalTicket entity stores appointment data in the same database as user authentication:

```sql
CREATE TABLE medical_tickets (
    id BIGSERIAL PRIMARY KEY,
    disease_category VARCHAR,
    created_at TIMESTAMP,
    appointment_time TIME,
    patient_id BIGINT REFERENCES users(id),
    doctor_id BIGINT REFERENCES users(id),
    pre_diagnosis VARCHAR(1000),
    final_report VARCHAR(1000),
    status VARCHAR,
    appointment_date TIMESTAMP
);
```

## Appointment Booking Flow

### 1. Book Appointment (Patient)

```bash
POST /healix/v1.0/patient/appointments
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
    "diseaseCategory": "Cardiology",
    "appointmentDate": "2024-01-15T10:30:00",
    "doctorId": 2,
    "preDiagnosis": "Chest pain and shortness of breath"
}
```

**Response:**
```json
{
    "id": 1,
    "diseaseCategory": "Cardiology",
    "appointmentDate": "2024-01-15T10:30:00",
    "patientName": "John Patient",
    "doctorName": "Dr. Jane Smith",
    "preDiagnosis": "Chest pain and shortness of breath",
    "status": "PENDING",
    "createdAt": "2024-01-10T09:15:00"
}
```

### 2. View Patient Appointments

```bash
GET /healix/v1.0/patient/appointments
Authorization: Bearer <JWT_TOKEN>
```

### 3. View Doctor Appointments

```bash
GET /healix/v1.0/doctor/appointments
Authorization: Bearer <JWT_TOKEN>
```

### 4. Update Appointment Status (Doctor/Admin)

```bash
PUT /healix/v1.0/appointments/1/status?status=CONFIRMED
Authorization: Bearer <JWT_TOKEN>
```

**Available Statuses:**
- `PENDING` - Initial status
- `CONFIRMED` - Doctor confirmed
- `IN_PROGRESS` - Appointment in progress
- `COMPLETED` - Appointment completed
- `CANCELLED` - Appointment cancelled

### 5. Update Final Report (Doctor)

```bash
PUT /healix/v1.0/doctor/appointments/1/report
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
    "finalReport": "Patient diagnosed with mild hypertension. Prescribed medication and lifestyle changes."
}
```

### 6. Cancel Appointment

```bash
PUT /healix/v1.0/appointments/1/cancel
Authorization: Bearer <JWT_TOKEN>
```

## Role-Based Access Control

### Patient Access
- Book appointments (`POST /healix/v1.0/patient/appointments`)
- View their appointments (`GET /healix/v1.0/patient/appointments`)
- Cancel their appointments (`PUT /healix/v1.0/appointments/{id}/cancel`)

### Doctor Access
- View their appointments (`GET /healix/v1.0/doctor/appointments`)
- Update appointment status (`PUT /healix/v1.0/appointments/{id}/status`)
- Update final report (`PUT /healix/v1.0/doctor/appointments/{id}/report`)
- Cancel appointments (`PUT /healix/v1.0/appointments/{id}/cancel`)

### Admin Access
- All appointment management operations
- Update any appointment status
- Cancel any appointment

## Features

1. **Conflict Prevention**: System prevents double-booking of doctors
2. **Role Validation**: Only patients can book, only doctors can update reports
3. **Status Tracking**: Complete appointment lifecycle management
4. **Audit Trail**: Created timestamps and status history
5. **Flexible Queries**: Repository methods for various appointment queries

## Error Handling

- **409 Conflict**: Doctor has conflicting appointment
- **403 Forbidden**: Unauthorized access to appointment
- **404 Not Found**: Appointment or user not found
- **400 Bad Request**: Invalid data or status

## Integration with Authentication

The appointment system seamlessly integrates with the existing user authentication:
- Uses the same `users` table for patients and doctors
- Leverages JWT tokens for authorization
- Respects role-based access control
- Maintains data consistency across the application
