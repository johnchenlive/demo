package com.example.demo.repository;

import com.example.demo.dto.QuestionResponseDto;
import com.example.demo.model.Response;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseRepository extends JpaRepository<Response, Long> {

    @Query("""
    SELECT new com.example.demo.dto.QuestionResponseDto(q.text, r.text)
    FROM Response r
    JOIN r.question q
    WHERE r.appointment.id = :appointmentId
      AND q.survey.id = :surveyId
    """)
    List<QuestionResponseDto> findResponsesByAppointmentAndSurvey(Long appointmentId, Long surveyId);

}
