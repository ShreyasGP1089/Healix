package com.example.Authentify.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponse {

    private Long id;
    private String diseaseCategory;
    private LocalDateTime appointmentDate;
    private String patientEmail;
    private String patientName;
    private String doctorName;
    private String preDiagnosis;
    private String finalReport;
    private String status;
    private LocalDateTime createdAt;

}
