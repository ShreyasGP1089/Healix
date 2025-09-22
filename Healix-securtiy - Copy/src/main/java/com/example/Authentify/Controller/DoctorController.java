package com.example.Authentify.Controller;

import com.example.Authentify.Model.User;
import com.example.Authentify.Service.ProfileServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/healix/v1.0/doctor")
public class DoctorController {

    private final ProfileServiceImpl profileService;

    public DoctorController(ProfileServiceImpl profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDoctorDashboard(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Doctor Dashboard");
        response.put("user", email);
        response.put("role", "DOCTOR");
        response.put("features", new String[]{"View Patients", "Manage Appointments", "Update Medical Records", "View Schedule"});
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        try {
            User user = profileService.getprofile(email);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            HashMap<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/patients")
    public ResponseEntity<Map<String, Object>> getDoctorPatients(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Doctor's Patients");
        response.put("user", email);
        response.put("patients", new String[]{"Patient 1", "Patient 2", "Patient 3"});
        return ResponseEntity.ok(response);
    }
}