package com.example.Authentify.Service;

import com.example.Authentify.Model.PatientInfoRequest;
import com.example.Authentify.Model.PatientInfoResponse;

public interface PatientInfoService {
    
    PatientInfoResponse savePatientInfo(PatientInfoRequest request, String patientEmail);
    
    PatientInfoResponse getPatientInfo(String patientEmail);
    
    PatientInfoResponse updatePatientInfo(PatientInfoRequest request, String patientEmail);
}
