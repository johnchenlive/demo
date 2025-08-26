package com.example.demo.repository;

import com.example.demo.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
        SELECT a
        FROM Appointment a
        JOIN FETCH a.patient p
        JOIN FETCH a.doctor d
        WHERE a.id = :appointmentId
    """)
    Optional<Appointment> findAppointmentWithPatientAndDoctor(Long appointmentId);
}


