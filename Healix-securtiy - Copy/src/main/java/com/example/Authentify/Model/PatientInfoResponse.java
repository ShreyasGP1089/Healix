package com.example.Authentify.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientInfoResponse {

    // Basic user info
    private Long userId;
    private String name;
    private String email;
    private Boolean accountVerified;
    private Role role;

    // Extended patient info
    private Long patientInfoId;
    private String phoneNumber;
    private String address;
    private LocalDate dateOfBirth;
    private PatientInfo.Gender gender;
    private String bloodGroup;
    
    // Emergency contact
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelationship;
    
    // Medical info
    private String medicalHistory;
    private String allergies;
    private String currentMedications;
    private Integer heightCm;
    private Double weightKg;
    
    // Insurance info
    private String insuranceProvider;
    private String insurancePolicyNumber;
    
    // Personal info
    private String preferredLanguage;
    private String occupation;
    private PatientInfo.MaritalStatus maritalStatus;
    private String notes;
    
    // Timestamps
    private Timestamp userCreatedAt;
    private Timestamp patientInfoCreatedAt;
    private Timestamp patientInfoUpdatedAt;
    
    // Calculated fields
    private Integer age;
    private Double bmi;
}