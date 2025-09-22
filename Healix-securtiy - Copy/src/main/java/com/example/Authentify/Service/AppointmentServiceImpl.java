package com.example.Authentify.Service;

import com.example.Authentify.Model.*;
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
import java.time.LocalDateTime;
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
    public List<AppointmentResponse> getPatientAppointments(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));

        List<MedicalTicket> tickets = medicalTicketRepository.findByPatient(patient);
        return tickets.stream()
                .map(this::convertToAppointmentResponse)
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
        List<MedicalTicket> tickets = medicalTicketRepository.findByPatientAndStatus(patient, ticketStatus);
        return tickets.stream().map(this::convertToAppointmentResponse).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getPatientAppointmentsByDone(String patientEmail, Boolean done) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));
        List<MedicalTicket> tickets = medicalTicketRepository.findByPatientAndDone(patient, done);
        return tickets.stream().map(this::convertToAppointmentResponse).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getDoctorAppointments(String doctorEmail) {
        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Doctor not found"));

        // Change this line to use the eager loading method
        List<MedicalTicket> tickets = medicalTicketRepository.findByDoctorWithPatientAndDoctor(doctor);

        return tickets.stream()
                .map(this::convertToAppointmentResponse)
                .collect(Collectors.toList());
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
    public AppointmentResponse updateFinalReport(Long appointmentId, String finalReport, String doctorEmail) {
        // Use eager loading here too
        MedicalTicket ticket = medicalTicketRepository.findByIdWithPatientAndDoctor(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        User doctor = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Doctor not found"));

        // Check if user is the assigned doctor
        if (!doctor.equals(ticket.getDoctor())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this appointment");
        }

        ticket.setFinalReport(finalReport);
        ticket.setStatus(TicketStatus.COMPLETED);
        ticket.setDone(true);
        MedicalTicket updatedTicket = medicalTicketRepository.save(ticket);
        return convertToAppointmentResponse(updatedTicket);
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
