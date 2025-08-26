package com.example.demo.controller;

import com.example.demo.model.Appointment;
import com.example.demo.model.Question;
import com.example.demo.model.Survey;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.QuestionService;
import com.example.demo.service.SurveyService;
import com.example.demo.util.DemoUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/services/v1/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final AppointmentService appointmentService;
    private final SurveyService surveyService;

    public QuestionController(QuestionService questionService, AppointmentService appointmentService, SurveyService surveyService) {
        this.questionService = questionService;
        this.appointmentService = appointmentService;
        this.surveyService = surveyService;
    }

    // GET /services/v1/questions
    @GetMapping
    public ResponseEntity<List<Question>> getAllQuestions() {
        List<Question> questions = questionService.getAllQuestions();
        return ResponseEntity.ok(questions);
    }

    // Optional: GET /services/v1/questions?surveyId=1&appointmentId=1
    @GetMapping(params = {"surveyId", "appointmentId"})
    public ResponseEntity<List<Question>> getQuestionsBySurvey(@RequestParam Long surveyId, @RequestParam Long appointmentId) {

        List<Question> questions = questionService.getQuestionsBySurvey(surveyId);
        Appointment appointment = appointmentService.getAppointmentWithPatientAndDoctor(appointmentId);

        for (Question question: questions) {
            question.setText(DemoUtil.replaceTextVariables(question.getText(), appointment));
        }

        return ResponseEntity.ok(questions);
    }


    // DTO for request payload
    public static class QuestionRequest {
        public Long surveyId;
        public String text;
        public String type;
    }

    // POST /services/v1/questions
    @PostMapping
    public ResponseEntity<Question> createQuestion(@RequestBody QuestionRequest request) {

        // 1️⃣ Load the Survey from DB
        Survey survey = surveyService.findById(request.surveyId)
                .orElseThrow(() -> new IllegalArgumentException("Survey not found"));

        // 2️⃣ Create the Question
        Question question = new Question();
        question.setSurvey(survey);       // Associate the loaded Survey
        question.setText(request.text);
        question.setType(request.type);

        // 3️⃣ Save the Question
        Question saved = questionService.save(question);
        return ResponseEntity.ok(saved);
    }
}
