package com.example.Authentify.Repo;

import com.example.Authentify.Model.MedicalTicket;
import com.example.Authentify.Model.TicketStatus;
import com.example.Authentify.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalTicketRepository extends JpaRepository<MedicalTicket, Long> {

    // Find tickets by patient
    @Query("SELECT t FROM MedicalTicket t JOIN FETCH t.patient JOIN FETCH t.doctor WHERE t.patient = :patient")
    List<MedicalTicket> findByPatient(@Param("patient") User patient);

    // Find tickets by doctor
    List<MedicalTicket> findByDoctor(User doctor);

    // Find tickets by status
    List<MedicalTicket> findByStatus(TicketStatus status);

    // Find tickets by done flag
    List<MedicalTicket> findByDone(Boolean done);

    // Find tickets by patient and status
    @Query("SELECT t FROM MedicalTicket t JOIN FETCH t.patient JOIN FETCH t.doctor WHERE t.patient = :patient AND t.status = :status")
    List<MedicalTicket> findByPatientAndStatus(@Param("patient") User patient, @Param("status") TicketStatus status);

    // Find tickets by patient and done
    @Query("SELECT t FROM MedicalTicket t JOIN FETCH t.patient JOIN FETCH t.doctor WHERE t.patient = :patient AND t.done = :done")
    List<MedicalTicket> findByPatientAndDone(@Param("patient") User patient, @Param("done") Boolean done);

    // Find tickets by doctor and status
    List<MedicalTicket> findByDoctorAndStatus(User doctor, TicketStatus status);

    // Find tickets by doctor and done
    List<MedicalTicket> findByDoctorAndDone(User doctor, Boolean done);

    // Find tickets by appointment date range
    @Query("SELECT t FROM MedicalTicket t WHERE t.appointmentDate BETWEEN :startDate AND :endDate")
    List<MedicalTicket> findByAppointmentDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate);

    // Find tickets by doctor and appointment date
    @Query("SELECT t FROM MedicalTicket t WHERE t.doctor = :doctor AND t.appointmentDate = :appointmentDate")
    List<MedicalTicket> findByDoctorAndAppointmentDate(@Param("doctor") User doctor, 
                                                      @Param("appointmentDate") LocalDateTime appointmentDate);

    // Find upcoming appointments for a patient
    @Query("SELECT t FROM MedicalTicket t WHERE t.patient = :patient AND t.appointmentDate > :currentTime ORDER BY t.appointmentDate ASC")
    List<MedicalTicket> findUpcomingAppointmentsForPatient(@Param("patient") User patient, 
                                                          @Param("currentTime") LocalDateTime currentTime);

    // Find upcoming appointments for a doctor
    @Query("SELECT t FROM MedicalTicket t WHERE t.doctor = :doctor AND t.appointmentDate > :currentTime ORDER BY t.appointmentDate ASC")
    List<MedicalTicket> findUpcomingAppointmentsForDoctor(@Param("doctor") User doctor, 
                                                         @Param("currentTime") LocalDateTime currentTime);

    // Find ticket by ID with eager loading of patient and doctor
    @Query("SELECT t FROM MedicalTicket t JOIN FETCH t.patient JOIN FETCH t.doctor WHERE t.id = :id")
    Optional<MedicalTicket> findByIdWithPatientAndDoctor(@Param("id") Long id);

    @Query("SELECT mt FROM MedicalTicket mt JOIN FETCH mt.patient JOIN FETCH mt.doctor WHERE mt.doctor = :doctor")
    List<MedicalTicket> findByDoctorWithPatientAndDoctor(@Param("doctor") User doctor);
}
