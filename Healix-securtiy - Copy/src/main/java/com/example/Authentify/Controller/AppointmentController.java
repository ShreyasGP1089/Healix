package com.example.Authentify.Controller;

import com.example.Authentify.Model.AppointmentRequest;
import com.example.Authentify.Model.AppointmentResponse;
import com.example.Authentify.Model.MedicalTicket;
import com.example.Authentify.Model.User;
import com.example.Authentify.Repo.MedicalTicketRepository;
import com.example.Authentify.Repo.Repo;
import com.example.Authentify.Service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/healix/v1.0")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;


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
    public ResponseEntity<?> getPatientAppointments(@CurrentSecurityContext(expression = "authentication?.name") String patientEmail) {
        try {
            System.out.println("Getting appointments for patient: " + patientEmail);
            List<AppointmentResponse> appointments = appointmentService.getPatientAppointments(patientEmail);
            System.out.println("Found " + appointments.size() + " appointments from database");
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            System.out.println("Error getting patient appointments: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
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
    public ResponseEntity<?> getDoctorAppointments(@CurrentSecurityContext(expression = "authentication?.name") String doctorEmail) {
        try {
            List<AppointmentResponse> appointments = appointmentService.getDoctorAppointments(doctorEmail);
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", e.getMessage());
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
            String finalReport = request.get("finalReport");
            if (finalReport == null || finalReport.trim().isEmpty()) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Final report is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            AppointmentResponse response = appointmentService.updateFinalReport(appointmentId, finalReport, doctorEmail);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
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
}
