package com.example.Authentify.Repo;

import com.example.Authentify.Model.TicketStatus;
import java.time.LocalDateTime;

public interface AppointmentProjection {
    Long getId();
    String getDiseaseCategory();
    LocalDateTime getAppointmentDate();
    String getPreDiagnosis();
    String getFinalReport();
    TicketStatus getStatus();
    LocalDateTime getCreatedAt();
    String getPatientName();
    String getPatientEmail();
    String getDoctorName();
}


