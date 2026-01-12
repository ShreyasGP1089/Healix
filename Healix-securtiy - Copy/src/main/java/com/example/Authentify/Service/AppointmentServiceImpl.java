package com.example.Authentify.Service;

import com.example.Authentify.Model.*;
import com.example.Authentify.Repo.AppointmentProjection;
import com.example.Authentify.Repo.MedicalTicketRepository;
import com.example.Authentify.Repo.Repo;

import lombok.RequiredArgsConstructor;
import org.hibernate.LazyInitializationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Time;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final MedicalTicketRepository medicalTicketRepository;
    private final Repo userRepository;

    @Override
    public AppointmentResponse bookAppointment(AppointmentRequest request, String patientEmail) {
        // Get patient
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));

        // Get doctor
        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        // Check if doctor has PATIENT role (should be DOCTOR)
        if (!doctor.getRole().equals(Role.DOCTOR)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid doctor ID");
        }

        // Check for conflicting appointments
        List<MedicalTicket> conflictingAppointments = medicalTicketRepository
                .findByDoctorAndAppointmentDate(doctor, request.getAppointmentDate());
        
        if (!conflictingAppointments.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor has a conflicting appointment at this time");
        }

        // Create medical ticket
        MedicalTicket ticket = MedicalTicket.builder()
                .diseaseCategory(request.getDiseaseCategory())
                .appointmentDate(request.getAppointmentDate())
                .appointment(Time.valueOf(LocalTime.from(request.getAppointmentDate())))
                .patient(patient)
                .doctor(doctor)
                .preDiagnosis(request.getPreDiagnosis())
                .status(TicketStatus.PENDING)
                .build();

        MedicalTicket savedTicket = medicalTicketRepository.save(ticket);
        return convertToAppointmentResponse(savedTicket);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientAppointments(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));

        return medicalTicketRepository.findByPatientId(patient.getId()).stream()
                .map(p -> AppointmentResponse.builder()
                        .id(p.getId())
                        .diseaseCategory(p.getDiseaseCategory())
                        .appointmentDate(p.getAppointmentDate())
                        .patientName(p.getPatientName())
                        .patientEmail(p.getPatientEmail())
                        .doctorName(p.getDoctorName())
                        .preDiagnosis(p.getPreDiagnosis())
                        .finalReport(p.getFinalReport())
                        .status(p.getStatus() != null ? p.getStatus().name() : "UNKNOWN")
                        .createdAt(p.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getPatientAppointmentsByStatus(String patientEmail, String status) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));
        TicketStatus ticketStatus;
        try {
            ticketStatus = TicketStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
        }
        return medicalTicketRepository.findByPatientIdAndStatus(patient.getId(), ticketStatus).stream()
                .map(p -> AppointmentResponse.builder()
                        .id(p.getId())
                        .diseaseCategory(p.getDiseaseCategory())
                        .appointmentDate(p.getAppointmentDate())
                        .patientName(p.getPatientName())
                        .patientEmail(p.getPatientEmail())
                        .doctorName(p.getDoctorName())
                        .preDiagnosis(p.getPreDiagnosis())
                        .finalReport(p.getFinalReport())
                        .status(p.getStatus() != null ? p.getStatus().name() : "UNKNOWN")
                        .createdAt(p.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getPatientAppointmentsByDone(String patientEmail, Boolean done) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));
        return medicalTicketRepository.findByPatientIdAndDone(patient.getId(), done).stream()
                .map(p -> AppointmentResponse.builder()
                        .id(p.getId())
                        .diseaseCategory(p.getDiseaseCategory())
                        .appointmentDate(p.getAppointmentDate())
                        .patientName(p.getPatientName())
                        .patientEmail(p.getPatientEmail())
                        .doctorName(p.getDoctorName())
                        .preDiagnosis(p.getPreDiagnosis())
                        .finalReport(p.getFinalReport())
                        .status(p.getStatus() != null ? p.getStatus().name() : "UNKNOWN")
                        .createdAt(p.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(String doctorEmail) {
        System.out.println("=== UPDATED getDoctorAppointments with native query - input identifier: " + doctorEmail);
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseGet(() -> userRepository.findByName(doctorEmail)
                        .orElseThrow(() -> new UsernameNotFoundException("Doctor not found: " + doctorEmail)));

        System.out.println("getDoctorAppointments - resolved doctor id: " + doctor.getId() + ", email: " + doctor.getEmail() + ", name: " + doctor.getName() + ", role: " + doctor.getRole());

        // Try native query first to avoid lazy loading issues
        List<Object[]> nativeResults = medicalTicketRepository.findByDoctorIdNative(doctor.getId());
        System.out.println("getDoctorAppointments - found " + nativeResults.size() + " native results");
        
        return nativeResults.stream()
                .map(row -> {
                    System.out.println("Mapping native result - ID: " + row[0] + 
                                     ", DiseaseCategory: " + row[1] +
                                     ", AppointmentDate: " + row[2] +
                                     ", PreDiagnosis: " + row[3] +
                                     ", FinalReport: " + row[4] +
                                     ", Status: " + row[5] +
                                     ", CreatedAt: " + row[6] +
                                     ", PatientName: " + row[7] + 
                                     ", PatientEmail: " + row[8] + 
                                     ", DoctorName: " + row[9]);
                    
                    // Handle potential timestamp conversion
                    java.time.LocalDateTime appointmentDate = null;
                    java.time.LocalDateTime createdAt = null;
                    
                    try {
                        if (row[2] != null) {
                            if (row[2] instanceof java.sql.Timestamp) {
                                appointmentDate = ((java.sql.Timestamp) row[2]).toLocalDateTime();
                            } else if (row[2] instanceof java.time.LocalDateTime) {
                                appointmentDate = (java.time.LocalDateTime) row[2];
                            }
                        }
                        
                        if (row[6] != null) {
                            if (row[6] instanceof java.sql.Timestamp) {
                                createdAt = ((java.sql.Timestamp) row[6]).toLocalDateTime();
                            } else if (row[6] instanceof java.time.LocalDateTime) {
                                createdAt = (java.time.LocalDateTime) row[6];
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error converting timestamps: " + e.getMessage());
                    }
                    
                    return AppointmentResponse.builder()
                            .id(((Number) row[0]).longValue())
                            .diseaseCategory((String) row[1])
                            .appointmentDate(appointmentDate)
                            .preDiagnosis((String) row[3])
                            .finalReport((String) row[4])
                            .status((String) row[5])
                            .createdAt(createdAt)
                            .patientName((String) row[7])
                            .patientEmail((String) row[8])
                            .doctorName((String) row[9])
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Override
    public List<AppointmentResponse> getDoctorAppointmentsByStatus(String doctorEmail, String status) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Doctor not found"));
        TicketStatus ticketStatus;
        try {
            ticketStatus = TicketStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
        }
        List<MedicalTicket> tickets = medicalTicketRepository.findByDoctorAndStatus(doctor, ticketStatus);
        return tickets.stream().map(this::convertToAppointmentResponse).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getDoctorAppointmentsByDone(String doctorEmail, Boolean done) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Doctor not found"));
        List<MedicalTicket> tickets = medicalTicketRepository.findByDoctorAndDone(doctor, done);
        return tickets.stream().map(this::convertToAppointmentResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentResponse updateAppointmentStatus(Long appointmentId, String status, String userEmail) {
        // Use the eager loading query
        MedicalTicket ticket = medicalTicketRepository.findByIdWithPatientAndDoctor(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Check if user is the doctor or admin
        if (!user.equals(ticket.getDoctor()) && !user.getRole().equals(Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this appointment");
        }

        try {
            TicketStatus newStatus = TicketStatus.valueOf(status.toUpperCase());
            ticket.setStatus(newStatus);
            ticket.setDone(newStatus == TicketStatus.COMPLETED || newStatus == TicketStatus.CANCELLED);
            MedicalTicket updatedTicket = medicalTicketRepository.save(ticket);
            return convertToAppointmentResponse(updatedTicket);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
        }
    }

    @Override
    @Transactional
    public AppointmentResponse updateFinalReport(Long appointmentId, String finalReport, String doctorEmail) {
        System.out.println("=== updateFinalReport - START ===");
        System.out.println("Appointment ID: " + appointmentId);
        System.out.println("Doctor Email: " + doctorEmail);
        System.out.println("Final Report: " + finalReport);
        
        // Use eager loading here too
        MedicalTicket ticket = medicalTicketRepository.findByIdWithPatientAndDoctor(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        System.out.println("Found ticket with ID: " + ticket.getId());
        System.out.println("Ticket patient loaded: " + (ticket.getPatient() != null));
        System.out.println("Ticket doctor loaded: " + (ticket.getDoctor() != null));

        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Doctor not found"));

        System.out.println("Found doctor: " + doctor.getName());

        // Check if user is the assigned doctor
        if (!doctor.equals(ticket.getDoctor())) {
            System.out.println("ERROR: Doctor mismatch - expected: " + ticket.getDoctor().getName() + ", got: " + doctor.getName());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this appointment");
        }

        System.out.println("Authorization check passed");

        ticket.setFinalReport(finalReport);
        ticket.setStatus(TicketStatus.COMPLETED);
        ticket.setDone(true);
        System.out.println("Ticket updated, saving...");
        
        MedicalTicket updatedTicket = medicalTicketRepository.save(ticket);
        System.out.println("Ticket saved, converting to response...");
        
        AppointmentResponse response = convertToAppointmentResponse(updatedTicket);
        System.out.println("=== updateFinalReport - SUCCESS ===");
        return response;
    }

    @Override
    public boolean cancelAppointment(Long appointmentId, String userEmail) {
        // Use the eager loading query to avoid LazyInitializationException
        MedicalTicket ticket = medicalTicketRepository.findByIdWithPatientAndDoctor(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Check if user is the patient, doctor, or admin
        if (!user.equals(ticket.getPatient()) && !user.equals(ticket.getDoctor()) && !user.getRole().equals(Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to cancel this appointment");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        medicalTicketRepository.save(ticket);
        return true;
    }

    @Override
    public boolean confirmAppointment(Long appointmentId, String userEmail) {
        // Use the eager loading query to avoid LazyInitializationException
        MedicalTicket ticket = medicalTicketRepository.findByIdWithPatientAndDoctor(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Check if user is the patient, doctor, or admin
        if (!user.equals(ticket.getPatient()) && !user.equals(ticket.getDoctor()) && !user.getRole().equals(Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to confirm this appointment");
        }

        // Only allow confirming PENDING appointments
        if (ticket.getStatus() != TicketStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PENDING appointments can be confirmed");
        }

        ticket.setStatus(TicketStatus.CONFIRMED);
        medicalTicketRepository.save(ticket);
        return true;
    }

    private AppointmentResponse convertToAppointmentResponse(MedicalTicket ticket) {
        try {
            // Safely extract patient information
            String patientName = "Unknown Patient";
            String patientEmail = "unknown@email.com";

            try {
                if (ticket.getPatient() != null) {
                    patientName = ticket.getPatient().getName();
                    patientEmail = ticket.getPatient().getEmail();
                }
            } catch (LazyInitializationException e) {
                System.err.println("Lazy loading error for patient data in ticket ID: " + ticket.getId());
                // Keep default values
            }

            // Safely extract doctor information
            String doctorName = "Unknown Doctor";

            try {
                if (ticket.getDoctor() != null) {
                    doctorName = ticket.getDoctor().getName();
                }
            } catch (LazyInitializationException e) {
                System.err.println("Lazy loading error for doctor data in ticket ID: " + ticket.getId());
                // Keep default value
            }

            return AppointmentResponse.builder()
                    .id(ticket.getId())
                    .diseaseCategory(ticket.getDiseaseCategory())
                    .appointmentDate(ticket.getAppointmentDate())
                    .patientName(patientName)
                    .patientEmail(patientEmail)
                    .doctorName(doctorName)
                    .preDiagnosis(ticket.getPreDiagnosis())
                    .finalReport(ticket.getFinalReport())
                    .status(ticket.getStatus() != null ? ticket.getStatus().name() : "UNKNOWN")
                    .createdAt(ticket.getCreatedAt())
                    .build();

        } catch (Exception e) {
            System.err.println("Error converting ticket to response: " + e.getMessage());
            e.printStackTrace();

            // Return a minimal response instead of throwing exception
            return AppointmentResponse.builder()
                    .id(ticket.getId())
                    .diseaseCategory("Error loading data")
                    .appointmentDate(ticket.getAppointmentDate())
                    .patientName("Error loading patient")
                    .patientEmail("error@email.com")
                    .doctorName("Error loading doctor")
                    .status("ERROR")
                    .createdAt(ticket.getCreatedAt())
                    .build();
        }
    }
}
