package com.example.Authentify.Service;

import com.example.Authentify.Model.PatientInfo;
import com.example.Authentify.Model.PatientInfoResponse;

import java.util.Optional;

public interface PatientInfoService {
    
    // Get patient info by email
    Optional<PatientInfoResponse> getPatientInfoByEmail(String email);
    
    // Get patient info by name
    Optional<PatientInfoResponse> getPatientInfoByName(String name);
    
    // Get patient info by user ID
    Optional<PatientInfoResponse> getPatientInfoByUserId(Long userId);
    
    // Create or update patient info
    PatientInfoResponse createOrUpdatePatientInfo(String userEmail, PatientInfo patientInfo);
    
    // Check if patient info exists
    boolean hasPatientInfo(String userEmail);
    
    // Delete patient info
    boolean deletePatientInfo(String userEmail);
}