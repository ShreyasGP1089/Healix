package com.example.Authentify.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "doctor_info")
public class DoctorInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String specialization;

    @Column(unique = true)
    private String email;

    private String phone;

    private int experience;

    private String primarySpecialization;

    @ElementCollection
    @CollectionTable(
            name = "doctor_specialized_organs",
            joinColumns = @JoinColumn(name = "doctor_id")
    )
    @Column(name = "organ")
    private List<String> specializedOrgans;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    // Tickets relation can be derived via the linked User (doctor) in MedicalTicket
}


