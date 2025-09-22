package com.example.Authentify.Service;

import com.example.Authentify.Model.*;
import com.example.Authentify.Repo.PatientInfoRepository;
import com.example.Authentify.Repo.Repo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PatientInfoServiceImpl implements PatientInfoService {

    private final PatientInfoRepository patientInfoRepository;
    private final Repo userRepository;

    @Override
    public PatientInfoResponse savePatientInfo(PatientInfoRequest request, String patientEmail) {
        // Get the patient user
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));

        // Check if patient info already exists
        if (patientInfoRepository.findByUser(patient).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient info already exists. Use update instead.");
        }

        // Check if email is already taken by another patient
        if (patientInfoRepository.existsByEmail(request.getEmail()) && !request.getEmail().equals(patientEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        // Create patient info
        PatientInfo patientInfo = PatientInfo.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .address(request.getAddress())
                .emergencyContact(request.getEmergencyContact())
                .emergencyPhone(request.getEmergencyPhone())
                .bloodType(request.getBloodType())
                .allergies(request.getAllergies())
                .medicalHistory(request.getMedicalHistory())
                .currentMedications(request.getCurrentMedications())
                .user(patient)
                .build();

        PatientInfo savedPatientInfo = patientInfoRepository.save(patientInfo);
        return convertToResponse(savedPatientInfo);
    }

    @Override
    public PatientInfoResponse getPatientInfo(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));

        PatientInfo patientInfo = patientInfoRepository.findByUser(patient)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient info not found"));

        return convertToResponse(patientInfo);
    }

    @Override
    public PatientInfoResponse updatePatientInfo(PatientInfoRequest request, String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found"));

        PatientInfo patientInfo = patientInfoRepository.findByUser(patient)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient info not found"));

        // Check if email is already taken by another patient
        if (patientInfoRepository.existsByEmail(request.getEmail()) && !request.getEmail().equals(patientEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        // Update patient info
        patientInfo.setName(request.getName());
        patientInfo.setEmail(request.getEmail());
        patientInfo.setPhone(request.getPhone());
        patientInfo.setDateOfBirth(request.getDateOfBirth());
        patientInfo.setGender(request.getGender());
        patientInfo.setAddress(request.getAddress());
        patientInfo.setEmergencyContact(request.getEmergencyContact());
        patientInfo.setEmergencyPhone(request.getEmergencyPhone());
        patientInfo.setBloodType(request.getBloodType());
        patientInfo.setAllergies(request.getAllergies());
        patientInfo.setMedicalHistory(request.getMedicalHistory());
        patientInfo.setCurrentMedications(request.getCurrentMedications());

        PatientInfo updatedPatientInfo = patientInfoRepository.save(patientInfo);
        return convertToResponse(updatedPatientInfo);
    }

    private PatientInfoResponse convertToResponse(PatientInfo patientInfo) {
        return PatientInfoResponse.builder()
                .id(patientInfo.getId())
                .name(patientInfo.getName())
                .email(patientInfo.getEmail())
                .phone(patientInfo.getPhone())
                .dateOfBirth(patientInfo.getDateOfBirth())
                .gender(patientInfo.getGender())
                .address(patientInfo.getAddress())
                .emergencyContact(patientInfo.getEmergencyContact())
                .emergencyPhone(patientInfo.getEmergencyPhone())
                .bloodType(patientInfo.getBloodType())
                .allergies(patientInfo.getAllergies())
                .medicalHistory(patientInfo.getMedicalHistory())
                .currentMedications(patientInfo.getCurrentMedications())
                .build();
    }
}
