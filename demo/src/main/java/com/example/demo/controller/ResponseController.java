package com.example.demo.controller;

import com.example.demo.dto.QuestionResponseDto;
import com.example.demo.model.Appointment;
import com.example.demo.model.Question;
import com.example.demo.model.Response;
import com.example.demo.model.Survey;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.QuestionService;
import com.example.demo.service.ResponseService;
import com.example.demo.util.DemoUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/services/v1/responses")
public class ResponseController {

    private final ResponseService responseService;
    private final AppointmentService appointmentService;
    private final QuestionService questionService;

    public ResponseController(ResponseService responseService, AppointmentService appointmentService, QuestionService questionService) {
        this.responseService = responseService;
        this.appointmentService = appointmentService;
        this.questionService = questionService;
    }

    // DTO for request payload
    public static class ResponseRequest {
        public Long question_id;
        public Long appointment_id;
        public String text;
    }

    @PostMapping
    public ResponseEntity<Response> createResponse(@RequestBody ResponseRequest request) {
        Response response = new Response();

        // 1️⃣ Load from DB
        Question question = questionService.findById(request.question_id)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));;

        Appointment appointment = appointmentService.findById(request.appointment_id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        response.setQuestion(question);
        response.setAppointment(appointment);
        response.setText(request.text);

        Response saved = responseService.save(response);
        return ResponseEntity.ok(saved);
    }


    @GetMapping(params = {"appointmentId", "surveyId"})
    public ResponseEntity<List<QuestionResponseDto>> getResponses(
            @RequestParam Long appointmentId,
            @RequestParam Long surveyId) {

        List<QuestionResponseDto> results = responseService.getResponses(appointmentId, surveyId);
        Appointment appointment = appointmentService.getAppointmentWithPatientAndDoctor(appointmentId);

        for (QuestionResponseDto dto : results){
            dto.setQuestionText(DemoUtil.replaceTextVariables(dto.getQuestionText(), appointment));
        }
        return ResponseEntity.ok(results);
    }

    // GET /services/v1/responses
    @GetMapping
    public ResponseEntity<List<Response>> getAllResponses() {
        List<Response> responses = responseService.getAllResponses();
        return ResponseEntity.ok(responses);
    }
}
