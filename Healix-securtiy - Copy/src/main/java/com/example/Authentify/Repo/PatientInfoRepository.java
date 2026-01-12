package com.example.Authentify.Repo;

import com.example.Authentify.Model.PatientInfo;
import com.example.Authentify.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientInfoRepository extends JpaRepository<PatientInfo, Long> {

    // Find patient info by user
    Optional<PatientInfo> findByUser(User user);

    // Find patient info by user email
    @Query("SELECT pi FROM PatientInfo pi JOIN pi.user u WHERE u.email = :email")
    Optional<PatientInfo> findByUserEmail(@Param("email") String email);

    // Find patient info by user ID
    @Query("SELECT pi FROM PatientInfo pi WHERE pi.user.id = :userId")
    Optional<PatientInfo> findByUserId(@Param("userId") Long userId);

    // Check if patient info exists for user
    boolean existsByUser(User user);

    // Find patient info with user details (for efficient loading)
    @Query("SELECT pi FROM PatientInfo pi JOIN FETCH pi.user WHERE pi.user.email = :email")
    Optional<PatientInfo> findByUserEmailWithUser(@Param("email") String email);
}