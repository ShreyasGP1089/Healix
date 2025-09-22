package com.example.Authentify.Model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientInfoRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Enter valid email address")
    @NotBlank(message = "Email is required")
    private String email;

    private String phone;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    private String gender;

    private String address;

    private String emergencyContact;

    private String emergencyPhone;

    private String bloodType;

    private String allergies;

    private String medicalHistory;

    private String currentMedications;
}
