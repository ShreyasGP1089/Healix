package com.example.Authentify.Repo;

import com.example.Authentify.Model.PatientInfo;
import com.example.Authentify.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientInfoRepository extends JpaRepository<PatientInfo, Long> {

    Optional<PatientInfo> findByUser(User user);
    
    Optional<PatientInfo> findByEmail(String email);
    
    boolean existsByEmail(String email);
}
