package com.example.Authentify.Service;

import com.example.Authentify.Model.PatientInfo;
import com.example.Authentify.Model.PatientInfoResponse;
import com.example.Authentify.Model.Role;
import com.example.Authentify.Model.User;
import com.example.Authentify.Repo.PatientInfoRepository;
import com.example.Authentify.Repo.Repo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientInfoServiceImpl implements PatientInfoService {

    private final PatientInfoRepository patientInfoRepository;
    private final Repo userRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<PatientInfoResponse> getPatientInfoByEmail(String email) {
        System.out.println("Getting patient info for email: " + email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        if (user.getRole() != Role.PATIENT) {
            throw new IllegalArgumentException("User is not a patient: " + email);
        }

        Optional<PatientInfo> patientInfoOpt = patientInfoRepository.findByUser(user);
        
        if (patientInfoOpt.isPresent()) {
            PatientInfo patientInfo = patientInfoOpt.get();
            return Optional.of(convertToPatientInfoResponse(user, patientInfo));
        } else {
            // Return basic user info even if extended patient info doesn't exist
            return Optional.of(convertToBasicPatientInfoResponse(user));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PatientInfoResponse> getPatientInfoByName(String name) {
        System.out.println("Getting patient info for name: " + name);
        
        User user = userRepository.findByName(name)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + name));

        if (user.getRole() != Role.PATIENT) {
            throw new IllegalArgumentException("User is not a patient: " + name);
        }

        Optional<PatientInfo> patientInfoOpt = patientInfoRepository.findByUser(user);
        
        if (patientInfoOpt.isPresent()) {
            PatientInfo patientInfo = patientInfoOpt.get();
            return Optional.of(convertToPatientInfoResponse(user, patientInfo));
        } else {
            // Return basic user info even if extended patient info doesn't exist
            return Optional.of(convertToBasicPatientInfoResponse(user));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PatientInfoResponse> getPatientInfoByUserId(Long userId) {
        System.out.println("Getting patient info for user ID: " + userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + userId));

        if (user.getRole() != Role.PATIENT) {
            throw new IllegalArgumentException("User is not a patient with ID: " + userId);
        }

        Optional<PatientInfo> patientInfoOpt = patientInfoRepository.findByUser(user);
        
        if (patientInfoOpt.isPresent()) {
            PatientInfo patientInfo = patientInfoOpt.get();
            return Optional.of(convertToPatientInfoResponse(user, patientInfo));
        } else {
            return Optional.of(convertToBasicPatientInfoResponse(user));
        }
    }

    @Override
    @Transactional
    public PatientInfoResponse createOrUpdatePatientInfo(String userEmail, PatientInfo patientInfoData) {
        System.out.println("Creating/updating patient info for email: " + userEmail);
        
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userEmail));

        if (user.getRole() != Role.PATIENT) {
            throw new IllegalArgumentException("User is not a patient: " + userEmail);
        }

        Optional<PatientInfo> existingPatientInfoOpt = patientInfoRepository.findByUser(user);
        
        PatientInfo patientInfo;
        if (existingPatientInfoOpt.isPresent()) {
            // Update existing
            patientInfo = existingPatientInfoOpt.get();
            updatePatientInfoFields(patientInfo, patientInfoData);
        } else {
            // Create new
            patientInfo = PatientInfo.builder()
                    .user(user)
                    .build();
            updatePatientInfoFields(patientInfo, patientInfoData);
        }

        PatientInfo savedPatientInfo = patientInfoRepository.save(patientInfo);
        return convertToPatientInfoResponse(user, savedPatientInfo);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasPatientInfo(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userEmail));
        
        return patientInfoRepository.existsByUser(user);
    }

    @Override
    @Transactional
    public boolean deletePatientInfo(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userEmail));

        Optional<PatientInfo> patientInfoOpt = patientInfoRepository.findByUser(user);
        
        if (patientInfoOpt.isPresent()) {
            patientInfoRepository.delete(patientInfoOpt.get());
            return true;
        }
        
        return false;
    }

    private void updatePatientInfoFields(PatientInfo target, PatientInfo source) {
        if (source.getPhoneNumber() != null) target.setPhoneNumber(source.getPhoneNumber());
        if (source.getAddress() != null) target.setAddress(source.getAddress());
        if (source.getDateOfBirth() != null) target.setDateOfBirth(source.getDateOfBirth());
        if (source.getGender() != null) target.setGender(source.getGender());
        if (source.getBloodGroup() != null) target.setBloodGroup(source.getBloodGroup());
        if (source.getEmergencyContactName() != null) target.setEmergencyContactName(source.getEmergencyContactName());
        if (source.getEmergencyContactPhone() != null) target.setEmergencyContactPhone(source.getEmergencyContactPhone());
        if (source.getEmergencyContactRelationship() != null) target.setEmergencyContactRelationship(source.getEmergencyContactRelationship());
        if (source.getMedicalHistory() != null) target.setMedicalHistory(source.getMedicalHistory());
        if (source.getAllergies() != null) target.setAllergies(source.getAllergies());
        if (source.getCurrentMedications() != null) target.setCurrentMedications(source.getCurrentMedications());
        if (source.getHeightCm() != null) target.setHeightCm(source.getHeightCm());
        if (source.getWeightKg() != null) target.setWeightKg(source.getWeightKg());
        if (source.getInsuranceProvider() != null) target.setInsuranceProvider(source.getInsuranceProvider());
        if (source.getInsurancePolicyNumber() != null) target.setInsurancePolicyNumber(source.getInsurancePolicyNumber());
        if (source.getPreferredLanguage() != null) target.setPreferredLanguage(source.getPreferredLanguage());
        if (source.getOccupation() != null) target.setOccupation(source.getOccupation());
        if (source.getMaritalStatus() != null) target.setMaritalStatus(source.getMaritalStatus());
        if (source.getNotes() != null) target.setNotes(source.getNotes());
    }

    private PatientInfoResponse convertToPatientInfoResponse(User user, PatientInfo patientInfo) {
        return PatientInfoResponse.builder()
                // Basic user info
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .accountVerified(user.getIsAccountVerified())
                .role(user.getRole())
                .userCreatedAt(user.getCreatedAt())
                
                // Extended patient info
                .patientInfoId(patientInfo.getId())
                .phoneNumber(patientInfo.getPhoneNumber())
                .address(patientInfo.getAddress())
                .dateOfBirth(patientInfo.getDateOfBirth())
                .gender(patientInfo.getGender())
                .bloodGroup(patientInfo.getBloodGroup())
                
                // Emergency contact
                .emergencyContactName(patientInfo.getEmergencyContactName())
                .emergencyContactPhone(patientInfo.getEmergencyContactPhone())
                .emergencyContactRelationship(patientInfo.getEmergencyContactRelationship())
                
                // Medical info
                .medicalHistory(patientInfo.getMedicalHistory())
                .allergies(patientInfo.getAllergies())
                .currentMedications(patientInfo.getCurrentMedications())
                .heightCm(patientInfo.getHeightCm())
                .weightKg(patientInfo.getWeightKg())
                
                // Insurance info
                .insuranceProvider(patientInfo.getInsuranceProvider())
                .insurancePolicyNumber(patientInfo.getInsurancePolicyNumber())
                
                // Personal info
                .preferredLanguage(patientInfo.getPreferredLanguage())
                .occupation(patientInfo.getOccupation())
                .maritalStatus(patientInfo.getMaritalStatus())
                .notes(patientInfo.getNotes())
                
                // Timestamps
                .patientInfoCreatedAt(patientInfo.getCreatedAt())
                .patientInfoUpdatedAt(patientInfo.getUpdatedAt())
                
                // Calculated fields
                .age(calculateAge(patientInfo.getDateOfBirth()))
                .bmi(calculateBMI(patientInfo.getHeightCm(), patientInfo.getWeightKg()))
                .build();
    }

    private PatientInfoResponse convertToBasicPatientInfoResponse(User user) {
        return PatientInfoResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .accountVerified(user.getIsAccountVerified())
                .role(user.getRole())
                .userCreatedAt(user.getCreatedAt())
                .build();
    }

    private Integer calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) return null;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    private Double calculateBMI(Integer heightCm, Double weightKg) {
        if (heightCm == null || weightKg == null || heightCm <= 0 || weightKg <= 0) {
            return null;
        }
        double heightM = heightCm / 100.0;
        return Math.round((weightKg / (heightM * heightM)) * 100.0) / 100.0;
    }
}