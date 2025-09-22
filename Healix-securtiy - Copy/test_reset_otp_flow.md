# Reset OTP and Login Flow Test

## Test Steps

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/v1.0/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "password123"
  }'
```

### 2. Request Reset OTP
```bash
curl -X POST "http://localhost:8080/api/v1.0/send-reset-otp?email=test@example.com"
```

### 3. Reset Password with OTP
```bash
curl -X POST http://localhost:8080/api/v1.0/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "otp": "123456",
    "newPassword": "newpassword123"
  }'
```

### 4. Login with New Password
```bash
curl -X POST http://localhost:8080/api/v1.0/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "newpassword123"
  }'
```

### 5. Check Authentication Status
```bash
curl -X GET http://localhost:8080/api/v1.0/is-authenticated \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Expected Behavior

1. **Registration**: Should create user and send welcome email
2. **Reset OTP**: Should generate 6-digit OTP, save to database, and send email
3. **Reset Password**: Should validate OTP and update password
4. **Login**: Should authenticate with new password and return JWT token
5. **Auth Check**: Should return true for valid token

## Notes

- OTP expires in 10 minutes
- JWT token expires in 10 hours
- Password is hashed with BCrypt (strength 12)
- Check application logs for OTP values
- Email service uses Brevo SMTP
