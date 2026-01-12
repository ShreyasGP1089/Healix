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
    @Query("SELECT t.id AS id, t.diseaseCategory AS diseaseCategory, t.appointmentDate AS appointmentDate, " +
           "t.preDiagnosis AS preDiagnosis, t.finalReport AS finalReport, t.status AS status, t.createdAt AS createdAt, " +
           "p.name AS patientName, p.email AS patientEmail, d.name AS doctorName " +
           "FROM MedicalTicket t JOIN t.patient p JOIN t.doctor d WHERE p.id = :patientId ORDER BY t.createdAt DESC")
    List<AppointmentProjection> findByPatientId(@Param("patientId") Long patientId);

    // Find tickets by doctor
    List<MedicalTicket> findByDoctor(User doctor);

    // Find tickets by status
    List<MedicalTicket> findByStatus(TicketStatus status);

    // Find tickets by done flag
    List<MedicalTicket> findByDone(Boolean done);

    // Find tickets by patient and status
    @Query("SELECT t.id AS id, t.diseaseCategory AS diseaseCategory, t.appointmentDate AS appointmentDate, " +
           "t.preDiagnosis AS preDiagnosis, t.finalReport AS finalReport, t.status AS status, t.createdAt AS createdAt, " +
           "p.name AS patientName, p.email AS patientEmail, d.name AS doctorName " +
           "FROM MedicalTicket t JOIN t.patient p JOIN t.doctor d WHERE p.id = :patientId AND t.status = :status ORDER BY t.createdAt DESC")
    List<AppointmentProjection> findByPatientIdAndStatus(@Param("patientId") Long patientId, @Param("status") TicketStatus status);

    // Find tickets by patient and done
    @Query("SELECT t.id AS id, t.diseaseCategory AS diseaseCategory, t.appointmentDate AS appointmentDate, " +
           "t.preDiagnosis AS preDiagnosis, t.finalReport AS finalReport, t.status AS status, t.createdAt AS createdAt, " +
           "p.name AS patientName, p.email AS patientEmail, d.name AS doctorName " +
           "FROM MedicalTicket t JOIN t.patient p JOIN t.doctor d WHERE p.id = :patientId AND t.done = :done ORDER BY t.createdAt DESC")
    List<AppointmentProjection> findByPatientIdAndDone(@Param("patientId") Long patientId, @Param("done") Boolean done);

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

    // Projection-based queries for doctor (sorted by creation date, newest first)
    @Query("SELECT t.id AS id, t.diseaseCategory AS diseaseCategory, t.appointmentDate AS appointmentDate, " +
           "t.preDiagnosis AS preDiagnosis, t.finalReport AS finalReport, t.status AS status, t.createdAt AS createdAt, " +
           "p.name AS patientName, p.email AS patientEmail, d.name AS doctorName " +
           "FROM MedicalTicket t JOIN t.patient p JOIN t.doctor d WHERE d.id = :doctorId ORDER BY t.createdAt DESC")
    List<AppointmentProjection> findByDoctorId(@Param("doctorId") Long doctorId);
    
    // Alternative query using native SQL to avoid any lazy loading issues
    @Query(value = "SELECT t.id, t.disease_category, t.appointment_date, t.pre_diagnosis, t.final_report, " +
                   "t.status, t.created_at, p.name as patient_name, p.email as patient_email, d.name as doctor_name " +
                   "FROM medical_tickets t " +
                   "JOIN users p ON t.patient_id = p.id " +
                   "JOIN users d ON t.doctor_id = d.id " +
                   "WHERE d.id = :doctorId " +
                   "ORDER BY t.created_at DESC", nativeQuery = true)
    List<Object[]> findByDoctorIdNative(@Param("doctorId") Long doctorId);
}
