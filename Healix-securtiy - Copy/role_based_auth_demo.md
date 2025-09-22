# Role-Based Authentication Demo

This document demonstrates how to use the newly implemented role-based authentication system.

## Available Roles
- **PATIENT**: Can access patient-specific endpoints
- **DOCTOR**: Can access doctor-specific endpoints  
- **ADMIN**: Can access admin-specific endpoints

## Registration with Role

### Register as Patient
```bash
POST /healix/v1.0/register
Content-Type: application/json

{
    "name": "John Patient",
    "email": "john.patient@example.com",
    "password": "password123",
    "role": "PATIENT"
}
```

### Register as Doctor
```bash
POST /healix/v1.0/register
Content-Type: application/json

{
    "name": "Dr. Jane Smith",
    "email": "jane.doctor@example.com",
    "password": "password123",
    "role": "DOCTOR"
}
```

### Register as Admin
```bash
POST /healix/v1.0/register
Content-Type: application/json

{
    "name": "Admin User",
    "email": "admin@example.com",
    "password": "password123",
    "role": "ADMIN"
}
```

## Role-Specific Login

### Patient Login
```bash
POST /healix/v1.0/patient/login
Content-Type: application/json

{
    "email": "john.patient@example.com",
    "password": "password123"
}
```

### Doctor Login
```bash
POST /healix/v1.0/doctor/login
Content-Type: application/json

{
    "email": "jane.doctor@example.com",
    "password": "password123"
}
```

### Admin Login
```bash
POST /healix/v1.0/admin/login
Content-Type: application/json

{
    "email": "admin@example.com",
    "password": "password123"
}
```

**Note:** Role-specific login endpoints automatically validate that the user has the correct role. If a patient tries to login via `/doctor/login`, they will receive a 403 Forbidden error.

## Login Response

After successful login, the response now includes the user's role:

```json
{
    "email": "john.patient@example.com",
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "name": "John Patient",
    "role": "PATIENT"
}
```

## Role-Specific Endpoints

### Patient Endpoints (Requires PATIENT role)
- `GET /healix/v1.0/patient/dashboard` - Patient dashboard
- `GET /healix/v1.0/patient/appointments` - View appointments

### Doctor Endpoints (Requires DOCTOR role)
- `GET /healix/v1.0/doctor/dashboard` - Doctor dashboard
- `GET /healix/v1.0/doctor/patients` - View patients

### Admin Endpoints (Requires ADMIN role)
- `GET /healix/v1.0/admin/dashboard` - Admin dashboard
- `GET /healix/v1.0/admin/users` - View all users

## Testing Role-Based Access

1. Register users with different roles
2. Login using role-specific endpoints (`/patient/login`, `/doctor/login`, `/admin/login`)
3. Use the token to access role-specific endpoints
4. Try accessing endpoints with wrong role - should get 403 Forbidden
5. Try logging in with wrong role endpoint (e.g., patient using `/doctor/login`) - should get 403 Forbidden

## Security Configuration

The application now enforces role-based access control:
- Public endpoints: login, register, password reset
- Patient endpoints: `/healix/v1.0/patient/**` (requires PATIENT role)
- Doctor endpoints: `/healix/v1.0/doctor/**` (requires DOCTOR role)
- Admin endpoints: `/healix/v1.0/admin/**` (requires ADMIN role)
- Other endpoints: require authentication but no specific role
