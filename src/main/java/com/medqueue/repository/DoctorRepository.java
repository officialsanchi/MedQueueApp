package com.medqueue.repository;

import com.medqueue.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface DoctorRepository  extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUserId(Long userId);
    List<Doctor> findBySpecialization(String specialization);
    List<Doctor> findByAvailable(Boolean available);

    @Query("SELECT d FROM Doctor d WHERE d.available = true")
    List<Doctor> findAllAvailableDoctors();

    @Query("SELECT d FROM Doctor d WHERE d.specialization = :specialization AND d.available = true")
    List<Doctor> findAvailableDoctorsBySpecialization(String specialization);
}
