package com.example.Authentify.Service;

import com.example.Authentify.Model.AppointmentRequest;
import com.example.Authentify.Model.AppointmentResponse;
import com.example.Authentify.Model.MedicalTicket;
import com.example.Authentify.Model.User;

import java.util.List;

public interface AppointmentService {
    
    AppointmentResponse bookAppointment(AppointmentRequest request, String patientEmail);
    
    List<AppointmentResponse> getPatientAppointments(String patientEmail);
    List<AppointmentResponse> getPatientAppointmentsByStatus(String patientEmail, String status);
    List<AppointmentResponse> getPatientAppointmentsByDone(String patientEmail, Boolean done);
    
    List<AppointmentResponse> getDoctorAppointments(String doctorEmail);
    List<AppointmentResponse> getDoctorAppointmentsByStatus(String doctorEmail, String status);
    List<AppointmentResponse> getDoctorAppointmentsByDone(String doctorEmail, Boolean done);
    
    AppointmentResponse updateAppointmentStatus(Long appointmentId, String status, String userEmail);
    
    AppointmentResponse updateFinalReport(Long appointmentId, String finalReport, String doctorEmail);
    
    boolean cancelAppointment(Long appointmentId, String userEmail);
    
    boolean confirmAppointment(Long appointmentId, String userEmail);
}
