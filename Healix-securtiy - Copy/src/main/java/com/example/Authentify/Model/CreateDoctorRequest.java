package com.example.Authentify.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateDoctorRequest {
    private String email;
    private String password;
    private String name;
    private String specialization;
    private String phone;
    private Integer experience;
    private String primarySpecialization;
    private List<String> specializedOrgans;
}
