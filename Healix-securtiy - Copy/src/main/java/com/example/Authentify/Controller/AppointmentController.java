package com.example.Authentify.Controller;

import com.example.Authentify.Model.AppointmentRequest;
import com.example.Authentify.Model.AppointmentResponse;
import com.example.Authentify.Model.PatientInfo;
import com.example.Authentify.Model.PatientInfoResponse;
import com.example.Authentify.Service.AppointmentService;
import com.example.Authentify.Service.PatientInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/healix/v1.0")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientInfoService patientInfoService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String email = principal.getUsername();
            // Minimal user lookup to determine role and name
            List<AppointmentResponse> appointments;
            com.example.Authentify.Model.User user = appointmentService.getUserByEmail(email);

            if (user.getRole() == com.example.Authentify.Model.Role.PATIENT) {
                appointments = appointmentService.getPatientAppointments(email);
            } else if (user.getRole() == com.example.Authentify.Model.Role.DOCTOR) {
                appointments = appointmentService.getDoctorAppointments(email);
            } else {
                appointments = List.of();
            }

            com.example.Authentify.Model.DashboardResponse body = com.example.Authentify.Model.DashboardResponse.builder()
                    .name(user.getName())
                    .email(user.getEmail())
                    .role(user.getRole())
                    .appointments(appointments)
                    .build();
            return ResponseEntity.ok(body);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/patient/appointments")
    public ResponseEntity<?> bookAppointment(@Valid @RequestBody AppointmentRequest request,
                                           @CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            AppointmentResponse response = appointmentService.bookAppointment(request, patientEmail);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/patient/appointments")
    public ResponseEntity<?> getPatientAppointments(@AuthenticationPrincipal UserDetails principal,
                                                    @CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            String email = null;
            if (principal != null) {
                email = principal.getUsername();
            }
            if ((email == null || email.isBlank()) && patientEmail != null) {
                email = patientEmail;
            }
            System.out.println("Getting appointments for patient: " + email);
            List<AppointmentResponse> appointments = appointmentService.getPatientAppointments(email);
            System.out.println("Found " + appointments.size() + " appointments from database");
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            System.out.println("Error getting patient appointments: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            if (e instanceof org.springframework.security.core.userdetails.UsernameNotFoundException) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/patient/appointments/status")
    public ResponseEntity<?> getPatientAppointmentsByStatus(@RequestParam(required = false) String status,
                                                          @RequestParam(required = false) Boolean done,
                                                          @CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            if (status != null) {
                List<AppointmentResponse> appointments = appointmentService.getPatientAppointmentsByStatus(patientEmail, status);
                return ResponseEntity.ok(appointments);
            }
            if (done != null) {
                List<AppointmentResponse> appointments = appointmentService.getPatientAppointmentsByDone(patientEmail, done);
                return ResponseEntity.ok(appointments);
            }
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Provide either status or done parameter");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/doctor/appointments")
    public ResponseEntity<?> getDoctorAppointments(@AuthenticationPrincipal UserDetails principal,
                                                   @CurrentSecurityContext(expression = "authentication?.name") String doctorEmail) {
        try {
            String email = null;
            if (principal != null) {
                email = principal.getUsername();
            }
            if ((email == null || email.isBlank()) && doctorEmail != null) {
                email = doctorEmail;
            }

            System.out.println("=== DOCTOR APPOINTMENTS REQUEST ===");
            System.out.println("Principal username: " + (principal != null ? principal.getUsername() : "null"));
            System.out.println("Context email: " + doctorEmail);
            System.out.println("Final email used: " + email);

            List<AppointmentResponse> appointments = appointmentService.getDoctorAppointments(email);
            
            System.out.println("=== APPOINTMENT RESPONSE DATA ===");
            System.out.println("Total appointments returned: " + appointments.size());
            for (int i = 0; i < appointments.size(); i++) {
                AppointmentResponse apt = appointments.get(i);
                System.out.println("Appointment " + i + ":");
                System.out.println("  ID: " + apt.getId());
                System.out.println("  Patient Name: " + apt.getPatientName());
                System.out.println("  Patient Email: " + apt.getPatientEmail());
                System.out.println("  Doctor Name: " + apt.getDoctorName());
                System.out.println("  Disease Category: " + apt.getDiseaseCategory());
                System.out.println("  Status: " + apt.getStatus());
            }
            System.out.println("=== END APPOINTMENT RESPONSE ===");
            
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            System.out.println("=== ERROR IN DOCTOR APPOINTMENTS ===");
            System.out.println("Error message: " + e.getMessage());
            e.printStackTrace();
            System.out.println("=== END ERROR ===");
            
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            if (e instanceof org.springframework.security.core.userdetails.UsernameNotFoundException) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/doctor/appointments/status")
    public ResponseEntity<?> getDoctorAppointmentsByStatus(@RequestParam(required = false) String status,
                                                         @RequestParam(required = false) Boolean done,
                                                         @CurrentSecurityContext(expression = "authentication?.name") String doctorEmail) {
        try {
            if (status != null) {
                List<AppointmentResponse> appointments = appointmentService.getDoctorAppointmentsByStatus(doctorEmail, status);
                return ResponseEntity.ok(appointments);
            }
            if (done != null) {
                List<AppointmentResponse> appointments = appointmentService.getDoctorAppointmentsByDone(doctorEmail, done);
                return ResponseEntity.ok(appointments);
            }
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Provide either status or done parameter");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/doctor/appointments/{appointmentId}/status")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable Long appointmentId,
                                                   @RequestParam String status,
                                                   @CurrentSecurityContext(expression = "authentication?.name") String userEmail) {
        try {
            AppointmentResponse response = appointmentService.updateAppointmentStatus(appointmentId, status, userEmail);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/doctor/appointments/{appointmentId}/report")
    public ResponseEntity<?> updateFinalReport(@PathVariable Long appointmentId,
                                             @RequestBody Map<String, String> request,
                                             @CurrentSecurityContext(expression = "authentication?.name") String doctorEmail) {
        try {
            System.out.println("=== UPDATE FINAL REPORT REQUEST ===");
            System.out.println("Appointment ID: " + appointmentId);
            System.out.println("Doctor Email: " + doctorEmail);
            System.out.println("Request body: " + request);
            
            String finalReport = request.get("finalReport");
            System.out.println("Final Report content: " + finalReport);
            
            if (finalReport == null || finalReport.trim().isEmpty()) {
                System.out.println("ERROR: Final report is null or empty");
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Final report is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            AppointmentResponse response = appointmentService.updateFinalReport(appointmentId, finalReport, doctorEmail);
            System.out.println("Successfully updated final report for appointment: " + appointmentId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("ERROR updating final report: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/appointments/{appointmentId}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long appointmentId,
                                             @CurrentSecurityContext(expression = "authentication?.name") String userEmail) {
        try {
            System.out.println("Cancel appointment request - ID: " + appointmentId + ", User: " + userEmail);
            boolean cancelled = appointmentService.cancelAppointment(appointmentId, userEmail);
            System.out.println("Cancel appointment result: " + cancelled);
            Map<String, Object> response = new HashMap<>();
            response.put("success", cancelled);
            response.put("message", "Appointment cancelled successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Cancel appointment error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/appointments/{appointmentId}/confirm")
    public ResponseEntity<?> confirmAppointment(@PathVariable Long appointmentId,
                                              @CurrentSecurityContext(expression = "authentication?.name") String userEmail) {
        try {
            System.out.println("Confirm appointment request - ID: " + appointmentId + ", User: " + userEmail);
            boolean confirmed = appointmentService.confirmAppointment(appointmentId, userEmail);
            System.out.println("Confirm appointment result: " + confirmed);
            Map<String, Object> response = new HashMap<>();
            response.put("success", confirmed);
            response.put("message", "Appointment confirmed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Confirm appointment error: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/patient-info/{patientIdentifier}")
    public ResponseEntity<?> getPatientInfo(@PathVariable String patientIdentifier,
                                          @AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            com.example.Authentify.Model.User currentUser = appointmentService.getUserByEmail(principal.getUsername());
            
            // Only doctors and admins can access patient info
            if (currentUser.getRole() != com.example.Authentify.Model.Role.DOCTOR && 
                currentUser.getRole() != com.example.Authentify.Model.Role.ADMIN) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Access denied. Only doctors and admins can view patient information.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }

            System.out.println("=== PATIENT INFO REQUEST ===");
            System.out.println("Patient identifier: " + patientIdentifier);
            
            // Try to get patient info by email first, then by name
            java.util.Optional<PatientInfoResponse> patientInfoOpt = patientInfoService.getPatientInfoByEmail(patientIdentifier);
            
            if (!patientInfoOpt.isPresent()) {
                // If not found by email, try by name
                System.out.println("Not found by email, trying by name...");
                patientInfoOpt = patientInfoService.getPatientInfoByName(patientIdentifier);
            }
            
            if (patientInfoOpt.isPresent()) {
                System.out.println("Patient info found: " + patientInfoOpt.get().getName() + " - " + patientInfoOpt.get().getEmail());
                return ResponseEntity.ok(patientInfoOpt.get());
            } else {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Patient not found or no patient information available for: " + patientIdentifier);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/patient-info")
    public ResponseEntity<?> createOrUpdatePatientInfo(@Valid @RequestBody PatientInfo patientInfo,
                                                     @AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String email = principal.getUsername();
            PatientInfoResponse response = patientInfoService.createOrUpdatePatientInfo(email, patientInfo);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/patient-info/my-info")
    public ResponseEntity<?> getMyPatientInfo(@AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String email = principal.getUsername();
            java.util.Optional<PatientInfoResponse> patientInfoOpt = patientInfoService.getPatientInfoByEmail(email);
            
            if (patientInfoOpt.isPresent()) {
                return ResponseEntity.ok(patientInfoOpt.get());
            } else {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Patient information not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/patient-info")
    public ResponseEntity<?> deleteMyPatientInfo(@AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String email = principal.getUsername();
            boolean deleted = patientInfoService.deletePatientInfo(email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ? "Patient information deleted successfully" : "No patient information found to delete");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/debug/appointments")
    public ResponseEntity<?> debugAppointments(@AuthenticationPrincipal UserDetails principal) {
        try {
            if (principal == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String email = principal.getUsername();
            com.example.Authentify.Model.User currentUser = appointmentService.getUserByEmail(email);
            
            Map<String, Object> debug = new HashMap<>();
            debug.put("currentUser", Map.of(
                "id", currentUser.getId(),
                "email", currentUser.getEmail(),
                "name", currentUser.getName(),
                "role", currentUser.getRole()
            ));
            
            if (currentUser.getRole() == com.example.Authentify.Model.Role.DOCTOR) {
                List<AppointmentResponse> appointments = appointmentService.getDoctorAppointments(email);
                debug.put("appointmentsCount", appointments.size());
                debug.put("appointments", appointments);
                
                // Also get raw projections to compare
                debug.put("rawProjectionInfo", "Check backend logs for projection details");
            }
            
            return ResponseEntity.ok(debug);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
