package com.example.Authentify.Controller;

import com.example.Authentify.Model.PatientInfo;
import com.example.Authentify.Model.PatientInfoResponse;
import com.example.Authentify.Model.ProfileRequest;
import com.example.Authentify.Model.ProfileResponse;
import com.example.Authentify.Model.User;
import com.example.Authentify.Service.EmailService;
import com.example.Authentify.Service.PatientInfoService;
import com.example.Authentify.Service.ProfileServiceImpl;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/healix/v1.0/patient")
@AllArgsConstructor
public class PatientController {

    private final EmailService emailService;
    private final ProfileServiceImpl profileService;
    private final PatientInfoService patientInfoService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getPatientDashboard(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Patient Dashboard");
        response.put("user", email);
        response.put("role", "PATIENT");
        response.put("features", new String[]{"View Appointments", "Book Appointments", "View Medical Records", "Update Profile"});
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        try {
            System.out.println("Profile request for email: " + email);
            User user = profileService.getprofile(email);
            System.out.println("User found: " + user.getName());
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            System.out.println("Profile error: " + e.getMessage());
            HashMap<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/test")
    public ResponseEntity<?> testEndpoint(@CurrentSecurityContext(expression = "authentication?.name") String email) {
        System.out.println("Test endpoint called for email: " + email);
        HashMap<String, Object> response = new HashMap<>();
        response.put("message", "Test endpoint working");
        response.put("email", email);
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> register(@Valid @RequestBody ProfileRequest request){
        try {
            ProfileResponse response = profileService.CreatePatientProfile(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        catch(Exception e){
            HashMap<String,Object> error=new HashMap<>();
            error.put("error",true);
            error.put("message",e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/info")
    public ResponseEntity<?> savePatientInfo(@Valid @RequestBody PatientInfo request,
                                           @CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            PatientInfoResponse response = patientInfoService.createOrUpdatePatientInfo(patientEmail, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            HashMap<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/info")
    public ResponseEntity<?> getPatientInfo(@CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            java.util.Optional<PatientInfoResponse> response = patientInfoService.getPatientInfoByEmail(patientEmail);
            if (response.isPresent()) {
                return ResponseEntity.ok(response.get());
            } else {
                HashMap<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Patient information not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        } catch (Exception e) {
            HashMap<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/info")
    public ResponseEntity<?> updatePatientInfo(@Valid @RequestBody PatientInfo request,
                                             @CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            PatientInfoResponse response = patientInfoService.createOrUpdatePatientInfo(patientEmail, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            HashMap<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

}
