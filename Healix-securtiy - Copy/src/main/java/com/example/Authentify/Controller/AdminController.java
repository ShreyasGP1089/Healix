package com.example.Authentify.Controller;

import com.example.Authentify.Model.*;
import com.example.Authentify.Repo.DoctorRepo;
import com.example.Authentify.Repo.Repo;
import com.example.Authentify.Service.ProfileServiceImpl;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static io.jsonwebtoken.security.Keys.password;

@RestController
@RequestMapping("/healix/v1.0/admin")
@RequiredArgsConstructor
public class AdminController {

    private final Repo userRepository;
    private final ProfileServiceImpl service;
    private final DoctorRepo doctorRepo;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request){
        User user=User.builder()
                .name("Admin")
                .email(request.getEmail())
                .password(new BCryptPasswordEncoder(12).encode(request.getPassword()))
                .userId(UUID.randomUUID().toString())
                .isAccountVerified(false)
                .resetOtpExpiredAt(0L)
                .verifyOtp(null)
                .verifyOtpExpired(0L)
                .resetOtp(null)
                .role(Role.ADMIN)
                .build();
        userRepository.save(user);
        return  ResponseEntity.status(HttpStatus.CREATED).body(user);
    }


    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getAdminDashboard(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Admin Dashboard");
        response.put("user", email);
        response.put("role", "ADMIN");
        response.put("features", new String[]{"Manage Users", "System Settings", "View Reports", "Manage Roles"});
        return ResponseEntity.ok(response);
    }

    @PostMapping("/doctors")
    public ResponseEntity<?> createDoctor(@RequestBody CreateDoctorRequest request) {
        String email = request.getEmail();
        String password = request.getPassword();
        String name = request.getName();

        // Validate required fields
        if (email == null || password == null || name == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Email, password, and name are required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Email already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        try {
            // Create and save User entity
            User doctor = User.builder()
                    .name(name)
                    .email(email)
                    .password(new BCryptPasswordEncoder(12).encode(password))
                    .userId(UUID.randomUUID().toString())
                    .isAccountVerified(false)
                    .resetOtpExpiredAt(0L)
                    .verifyOtp(null)
                    .verifyOtpExpired(0L)
                    .resetOtp(null)
                    .role(Role.DOCTOR)
                    .build();

            doctor = userRepository.save(doctor);

            // Create and save DoctorInfo entity
            DoctorInfo doctorInfo = DoctorInfo.builder()
                    .name(name)
                    .email(email)
                    .specialization(request.getSpecialization())
                    .phone(request.getPhone())
                    .experience(request.getExperience() != null ? request.getExperience() : 0)
                    .primarySpecialization(request.getPrimarySpecialization())
                    .specializedOrgans(request.getSpecializedOrgans())
                    .user(doctor)  // Link to the created User
                    .build();

            doctorRepo.save(doctorInfo);

            // Build response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Doctor created successfully");
            response.put("userId", doctor.getUserId());
            response.put("name", doctor.getName());
            response.put("email", doctor.getEmail());
            response.put("role", doctor.getRole());
            response.put("specialization", doctorInfo.getSpecialization());
            response.put("experience", doctorInfo.getExperience());
            response.put("isAccountVerified", doctor.getIsAccountVerified());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Failed to create doctor: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        try {
            User user = service.getprofile(email);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            HashMap<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/remove-user-by-email")
    @Transactional
    public ResponseEntity<?> removeUserByEmail(@RequestParam String email) {
        try {
            // Check if user exists
            Optional<User> userOptional = userRepository.findByEmail(email);
            if (userOptional.isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "User not found with email: " + email);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            User user = userOptional.get();

            // If user is a doctor, delete doctor info first
            if (user.getRole() == Role.DOCTOR) {
                Optional<DoctorInfo> doctorInfo = doctorRepo.findByEmail(email);
                if (doctorInfo.isPresent()) {
                    doctorRepo.delete(doctorInfo.get());
                    System.out.println("Deleted doctor info for: " + email);
                }
            }

            // Delete the user
            userRepository.delete(user);
            System.out.println("Deleted user: " + email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User with email '" + email + "' has been successfully removed");
            response.put("deletedUser", Map.of(
                    "name", user.getName(),
                    "email", user.getEmail(),
                    "role", user.getRole()
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("Error removing user: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Failed to remove user: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }


}
