package com.example.demo.controller;

import com.example.demo.dto.QuestionResponseDto;
import com.example.demo.model.Appointment;
import com.example.demo.model.Survey;
import com.example.demo.model.Summary;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.ResponseService;
import com.example.demo.service.SurveyService;
import com.example.demo.service.SummaryService;
import com.example.demo.util.DemoUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/services/v1/summaries")
public class SummaryController {

    private final SummaryService summaryService;
    private final SurveyService surveyService;
    private final AppointmentService appointmentService;
    private final ResponseService responseService;

    public SummaryController(SummaryService summaryService,
                             SurveyService surveyService,
                             AppointmentService appointmentService, ResponseService responseService) {
        this.summaryService = summaryService;
        this.surveyService = surveyService;
        this.appointmentService = appointmentService;
        this.responseService = responseService;
    }

    // DTO for request payload
    public static class SummaryRequest {
        public Long survey_id;
        public Long appointment_id;
        public String summary_text; // optional if user wants to provide
        public String sentiment;    // optional if you want to store directly
    }

    // POST /services/v1/summaries
    @PostMapping
    public ResponseEntity<Summary> createSummary(@RequestBody SummaryRequest request) {
        Survey survey = surveyService.findById(request.survey_id)
                .orElseThrow(() -> new IllegalArgumentException("Survey not found"));

        Appointment appointment = appointmentService.getAppointmentWithPatientAndDoctor(request.appointment_id);

        Summary summary = new Summary();
        summary.setSurvey(survey);
        summary.setAppointment(appointment);

        List<QuestionResponseDto> results = responseService.getResponses(request.appointment_id, request.survey_id);
        String summaryText = "";
       for (QuestionResponseDto dto : results){
            dto.setQuestionText(DemoUtil.replaceTextVariables(dto.getQuestionText(), appointment));
            summaryText += "Question: " + dto.getQuestionText() + "\n" + "Response: " + dto.getResponseText() + "\n";
        }

        summary.setSummaryText(summaryText);
        summary.setSentiment(request.sentiment != null ? request.sentiment : "neutral");

        Summary saved = summaryService.save(summary);
        return ResponseEntity.ok(saved);
    }

    // GET /services/v1/summaries
    @GetMapping
    public ResponseEntity<List<Summary>> getAllSummaries() {
        return ResponseEntity.ok(summaryService.findAll());
    }
}
