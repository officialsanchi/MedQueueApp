package com.medqueue.service;

import com.medqueue.dto.DoctorRequest;
import com.medqueue.dto.DoctorResponse;
import com.medqueue.entity.Doctor;
import com.medqueue.entity.Role;
import com.medqueue.entity.User;
import com.medqueue.repository.DoctorRepository;
import com.medqueue.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public Doctor createDoctor(DoctorRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (doctorRepository.findByUserId(request.getUserId()).isPresent()) {
            throw new IllegalArgumentException("Doctor profile already exists for this user");
        }


        user.getRoles().add(Role.DOCTOR);
        userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .licenseNumber(request.getLicenseNumber())
                .yearsOfExperience(request.getYearsOfExperience())
                .qualification(request.getQualification())
                .bio(request.getBio())
                .consultationFee(request.getConsultationFee())
                .available(true)
                .build();

        return doctorRepository.save(doctor);
    }

    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + id));
    }

    public Doctor getDoctorByUserId(Long userId) {
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found for user id: " + userId));
    }

    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::convertToDoctorResponse)
                .collect(Collectors.toList());
    }

    public List<DoctorResponse> getAvailableDoctors() {
        return doctorRepository.findAllAvailableDoctors().stream()
                .map(this::convertToDoctorResponse)
                .collect(Collectors.toList());
    }

    public List<DoctorResponse> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization).stream()
                .map(this::convertToDoctorResponse)
                .collect(Collectors.toList());
    }

    public List<DoctorResponse> getAvailableDoctorsBySpecialization(String specialization) {
        return doctorRepository.findAvailableDoctorsBySpecialization(specialization).stream()
                .map(this::convertToDoctorResponse)
                .collect(Collectors.toList());
    }

    public Doctor updateDoctor(Long id, DoctorRequest request) {
        Doctor doctor = getDoctorById(id);

        if (request.getSpecialization() != null)
            doctor.setSpecialization(request.getSpecialization());
        if (request.getLicenseNumber() != null)
            doctor.setLicenseNumber(request.getLicenseNumber());
        if (request.getYearsOfExperience() != null)
            doctor.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getQualification() != null)
            doctor.setQualification(request.getQualification());
        if (request.getBio() != null)
            doctor.setBio(request.getBio());
        if (request.getConsultationFee() != null)
            doctor.setConsultationFee(request.getConsultationFee());

        return doctorRepository.save(doctor);
    }

    public Doctor updateDoctorAvailability(Long id, Boolean available) {
        Doctor doctor = getDoctorById(id);
        doctor.setAvailable(available);
        return doctorRepository.save(doctor);
    }

    public void deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new IllegalArgumentException("Doctor not found with id: " + id);
        }
        doctorRepository.deleteById(id);
    }

    public DoctorResponse convertToDoctorResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .userId(doctor.getUser().getId())
                .doctorName(doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName())
                .email(doctor.getUser().getEmail())
                .phoneNumber(doctor.getUser().getPhoneNumber())
                .specialization(doctor.getSpecialization())
                .licenseNumber(doctor.getLicenseNumber())
                .yearsOfExperience(doctor.getYearsOfExperience())
                .qualification(doctor.getQualification())
                .bio(doctor.getBio())
                .consultationFee(doctor.getConsultationFee())
                .available(doctor.getAvailable())
                .createdAt(doctor.getCreatedAt())
                .build();
    }
}
