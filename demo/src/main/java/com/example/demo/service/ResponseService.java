package com.example.demo.service;

import com.example.demo.dto.QuestionResponseDto;
import com.example.demo.model.Response;
import com.example.demo.repository.ResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ResponseService {
    private final ResponseRepository repository;

    public ResponseService(ResponseRepository repository) {
        this.repository = repository;
    }

    public Response save(Response response) {
        return repository.save(response);
    }

    public List<QuestionResponseDto> getResponses(Long appointmentId, Long surveyId) {
        return repository.findResponsesByAppointmentAndSurvey(appointmentId, surveyId);
    }

    public List<Response> getAllResponses() {
        return repository.findAll();
    }
}