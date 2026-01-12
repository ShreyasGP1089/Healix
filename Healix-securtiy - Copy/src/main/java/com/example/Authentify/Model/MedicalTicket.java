package com.example.Authentify.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "medical_tickets")
public class MedicalTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "disease_category")
    private String diseaseCategory;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "appointment_time")
    private Time appointment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", referencedColumnName = "id")
    private User patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", referencedColumnName = "id")
    private User doctor;

    @Column(name = "pre_diagnosis", length = 1000)
    private String preDiagnosis;

    @Column(name = "final_report", length = 1000)
    private String finalReport;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private TicketStatus status = TicketStatus.PENDING;

    @Column(name = "appointment_date")
    private LocalDateTime appointmentDate;

    @Column(name = "done")
    @Builder.Default
    private Boolean done = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
