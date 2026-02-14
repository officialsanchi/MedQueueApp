package com.medqueue.service;

import com.medqueue.dto.AppointmentRequest;
import com.medqueue.dto.AppointmentResponse;
import com.medqueue.entity.*;
import com.medqueue.repository.AppointmentRepository;
import com.medqueue.repository.DoctorRepository;
import com.medqueue.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public Appointment bookAppointment(Long patientId, AppointmentRequest request) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        if (!doctor.getAvailable()) {
            throw new IllegalArgumentException("Doctor is not available");
        }

        // Check if time slot is available
        if (!isDoctorAvailableAtTime(request.getDoctorId(), request.getAppointmentDateTime())) {
            throw new IllegalArgumentException("This time slot is not available");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDateTime(request.getAppointmentDateTime())
                .type(AppointmentType.valueOf(request.getType()))
                .reason(request.getReason())
                .status(AppointmentStatus.SCHEDULED)


                .build();

        return appointmentRepository.save(appointment);
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + id));
    }

    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::convertToAppointmentResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::convertToAppointmentResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getUpcomingAppointments() {
        return appointmentRepository.findUpcomingAppointments(LocalDateTime.now()).stream()
                .map(this::convertToAppointmentResponse)
                .collect(Collectors.toList());
    }

    public Appointment updateAppointmentStatus(Long id, String status) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(AppointmentStatus.valueOf(status));
        return appointmentRepository.save(appointment);
    }

    public Appointment addNotesToAppointment(Long id, String notes) {
        Appointment appointment = getAppointmentById(id);
        appointment.setNotes(notes);
        return appointmentRepository.save(appointment);
    }

    public Appointment addPrescriptionToAppointment(Long id, String prescription) {
        Appointment appointment = getAppointmentById(id);
        appointment.setPrescription(prescription);
        return appointmentRepository.save(appointment);
    }

    public void cancelAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
    }

    private boolean isDoctorAvailableAtTime(Long doctorId, LocalDateTime appointmentTime) {
        LocalDateTime startWindow = appointmentTime.minusMinutes(30);
        LocalDateTime endWindow = appointmentTime.plusMinutes(30);

        List<Appointment> conflictingAppointments = appointmentRepository
                .findDoctorAppointmentsInRange(doctorId, startWindow, endWindow);

        return conflictingAppointments.isEmpty();
    }

    public AppointmentResponse convertToAppointmentResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatient().getId())
                .patientName(appointment.getPatient().getFirstName() + " " +
                        appointment.getPatient().getLastName())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(appointment.getDoctor().getUser().getFirstName() + " " +
                        appointment.getDoctor().getUser().getLastName())
                .specialization(appointment.getDoctor().getSpecialization())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .status(appointment.getStatus().name())
                .type(appointment.getType().name())
                .reason(appointment.getReason())
                .notes(appointment.getNotes())
                .prescription(appointment.getPrescription())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}
