package com.example.Authentify.Repo;

import com.example.Authentify.Model.DoctorInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorRepo extends JpaRepository<DoctorInfo, Long> {

    Optional<DoctorInfo> findByEmail(String email);
    Optional<DoctorInfo> findByName(String name);    // Add this method
    Optional<DoctorInfo> findByUserId(Long userId);
    boolean existsByEmail(String email);
    boolean existsByName(String name);
}
