package com.example.demo.controller;

import com.example.demo.model.Appointment;
import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import com.example.demo.model.Question;
import com.example.demo.model.Survey;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.QuestionService;
import com.example.demo.service.SurveyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuestionController.class)
class QuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuestionService questionService;

    @MockBean
    private AppointmentService appointmentService;

    @MockBean
    private SurveyService surveyService;

    private Survey testSurvey;
    private Question testQuestion;
    private Appointment testAppointment;
    private Patient testPatient;
    private Doctor testDoctor;

    @BeforeEach
    void setUp() {
        // Setup test data
        testSurvey = new Survey();
        testSurvey.setId(1L);
        testSurvey.setName("Patient Satisfaction Survey");
        testSurvey.setStatus("active");
        testSurvey.setCreatedBy("admin");
        testSurvey.setCreatedAt(OffsetDateTime.now());

        testQuestion = new Question();
        testQuestion.setId(1L);
        testQuestion.setSurvey(testSurvey);
        testQuestion.setText("Hi [Patient First Name], on a scale of 1–10, would you recommend Dr [Doctor Last Name] to a friend or family member?");
        testQuestion.setType("scale");
        testQuestion.setCreatedAt(OffsetDateTime.now());

        testPatient = new Patient();
        testPatient.setId(1L);
        testPatient.setFirstName("John");
        testPatient.setLastName("Doe");
        testPatient.setEmail("john.doe@example.com");

        testDoctor = new Doctor();
        testDoctor.setId(1L);
        testDoctor.setFirstName("Jane");
        testDoctor.setLastName("Smith");
        testDoctor.setSpecialty("Cardiology");

        testAppointment = new Appointment();
        testAppointment.setId(1L);
        testAppointment.setPatient(testPatient);
        testAppointment.setDoctor(testDoctor);
        testAppointment.setDiagnoses("Hypertension");
        testAppointment.setStatus("completed");
        testAppointment.setVisitDate(OffsetDateTime.now());
    }

    @Test
    @DisplayName("GET /services/v1/questions - Should return all questions")
    void testGetAllQuestions() throws Exception {
        // Arrange
        List<Question> questions = Arrays.asList(testQuestion);
        when(questionService.getAllQuestions()).thenReturn(questions);

        // Act & Assert
        mockMvc.perform(get("/services/v1/questions"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("Hi [Patient First Name], on a scale of 1–10, would you recommend Dr [Doctor Last Name] to a friend or family member?"))
                .andExpect(jsonPath("$[0].type").value("scale"));
    }

    @Test
    @DisplayName("GET /services/v1/questions - Should return empty list when no questions exist")
    void testGetAllQuestionsEmptyList() throws Exception {
        // Arrange
        when(questionService.getAllQuestions()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/services/v1/questions"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /services/v1/questions?surveyId=1&appointmentId=1 - Should return questions with replaced variables")
    void testGetQuestionsBySurveyWithAppointment() throws Exception {
        // Arrange
        List<Question> questions = Arrays.asList(testQuestion);
        when(questionService.getQuestionsBySurvey(1L)).thenReturn(questions);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);

        // Act & Assert
        mockMvc.perform(get("/services/v1/questions")
                        .param("surveyId", "1")
                        .param("appointmentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("Hi John, on a scale of 1–10, would you recommend Dr Smith to a friend or family member?"))
                .andExpect(jsonPath("$[0].type").value("scale"));
    }


    @Test
    @DisplayName("GET /services/v1/questions?surveyId=1&appointmentId=1 - Should handle empty questions list")
    void testGetQuestionsBySurveyWithEmptyQuestions() throws Exception {
        // Arrange
        when(questionService.getQuestionsBySurvey(1L)).thenReturn(Collections.emptyList());
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);

        // Act & Assert
        mockMvc.perform(get("/services/v1/questions")
                        .param("surveyId", "1")
                        .param("appointmentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("POST /services/v1/questions - Should create question successfully")
    void testCreateQuestion() throws Exception {
        // Arrange
        QuestionController.QuestionRequest request = new QuestionController.QuestionRequest();
        request.surveyId = 1L;
        request.text = "How satisfied are you with your visit?";
        request.type = "scale";

        Question savedQuestion = new Question();
        savedQuestion.setId(2L);
        savedQuestion.setSurvey(testSurvey);
        savedQuestion.setText(request.text);
        savedQuestion.setType(request.type);
        savedQuestion.setCreatedAt(OffsetDateTime.now());

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(questionService.save(any(Question.class))).thenReturn(savedQuestion);

        // Act & Assert
        mockMvc.perform(post("/services/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.text").value("How satisfied are you with your visit?"))
                .andExpect(jsonPath("$.type").value("scale"));
    }

    @Test
    @DisplayName("POST /services/v1/questions - Should handle null request body")
    void testCreateQuestionNullRequestBody() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/services/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /services/v1/questions - Should handle invalid JSON")
    void testCreateQuestionInvalidJson() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/services/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /services/v1/questions - Should handle question with all variable types")
    void testCreateQuestionWithAllVariableTypes() throws Exception {
        // Arrange
        QuestionController.QuestionRequest request = new QuestionController.QuestionRequest();
        request.surveyId = 1L;
        request.text = "Hi [Patient First Name], Dr [Doctor Last Name] diagnosed you with [Diagnosis]. How do you feel?";
        request.type = "text";

        Question savedQuestion = new Question();
        savedQuestion.setId(3L);
        savedQuestion.setSurvey(testSurvey);
        savedQuestion.setText(request.text);
        savedQuestion.setType(request.type);
        savedQuestion.setCreatedAt(OffsetDateTime.now());

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(questionService.save(any(Question.class))).thenReturn(savedQuestion);

        // Act & Assert
        mockMvc.perform(post("/services/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.text").value("Hi [Patient First Name], Dr [Doctor Last Name] diagnosed you with [Diagnosis]. How do you feel?"))
                .andExpect(jsonPath("$.type").value("text"));
    }

    @Test
    @DisplayName("GET /services/v1/questions?surveyId=1&appointmentId=1 - Should handle appointment with null patient")
    void testGetQuestionsBySurveyWithNullPatient() throws Exception {
        // Arrange
        Appointment appointmentWithNullPatient = new Appointment();
        appointmentWithNullPatient.setId(1L);
        appointmentWithNullPatient.setPatient(null);
        appointmentWithNullPatient.setDoctor(testDoctor);
        appointmentWithNullPatient.setDiagnoses("Hypertension");

        List<Question> questions = Arrays.asList(testQuestion);
        when(questionService.getQuestionsBySurvey(1L)).thenReturn(questions);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(appointmentWithNullPatient);

        // Act & Assert
        mockMvc.perform(get("/services/v1/questions")
                        .param("surveyId", "1")
                        .param("appointmentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].text").value("Hi , on a scale of 1–10, would you recommend Dr Smith to a friend or family member?"));
    }

    @Test
    @DisplayName("GET /services/v1/questions?surveyId=1&appointmentId=1 - Should handle appointment with null doctor")
    void testGetQuestionsBySurveyWithNullDoctor() throws Exception {
        // Arrange
        Appointment appointmentWithNullDoctor = new Appointment();
        appointmentWithNullDoctor.setId(1L);
        appointmentWithNullDoctor.setPatient(testPatient);
        appointmentWithNullDoctor.setDoctor(null);
        appointmentWithNullDoctor.setDiagnoses("Hypertension");

        List<Question> questions = Arrays.asList(testQuestion);
        when(questionService.getQuestionsBySurvey(1L)).thenReturn(questions);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(appointmentWithNullDoctor);

        // Act & Assert
        mockMvc.perform(get("/services/v1/questions")
                        .param("surveyId", "1")
                        .param("appointmentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].text").value("Hi John, on a scale of 1–10, would you recommend Dr  to a friend or family member?"));
    }

    @Test
    @DisplayName("POST /services/v1/questions - Should handle different question types")
    void testCreateQuestionDifferentTypes() throws Exception {
        // Arrange
        QuestionController.QuestionRequest request = new QuestionController.QuestionRequest();
        request.surveyId = 1L;
        request.text = "Are you satisfied with your care?";
        request.type = "boolean";

        Question savedQuestion = new Question();
        savedQuestion.setId(4L);
        savedQuestion.setSurvey(testSurvey);
        savedQuestion.setText(request.text);
        savedQuestion.setType(request.type);
        savedQuestion.setCreatedAt(OffsetDateTime.now());

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(questionService.save(any(Question.class))).thenReturn(savedQuestion);

        // Act & Assert
        mockMvc.perform(post("/services/v1/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.text").value("Are you satisfied with your care?"))
                .andExpect(jsonPath("$.type").value("boolean"));
    }
}
