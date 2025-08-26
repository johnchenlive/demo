package com.example.demo.controller;

import com.example.demo.dto.QuestionResponseDto;
import com.example.demo.model.Appointment;
import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import com.example.demo.model.Question;
import com.example.demo.model.Response;
import com.example.demo.model.Survey;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.QuestionService;
import com.example.demo.service.ResponseService;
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

@WebMvcTest(ResponseController.class)
class ResponseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ResponseService responseService;

    @MockBean
    private AppointmentService appointmentService;

    @MockBean
    private QuestionService questionService;

    private Survey testSurvey;
    private Question testQuestion;
    private Appointment testAppointment;
    private Patient testPatient;
    private Doctor testDoctor;
    private Response testResponse;
    private List<QuestionResponseDto> testQuestionResponses;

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

        testResponse = new Response();
        testResponse.setId(1L);
        testResponse.setQuestion(testQuestion);
        testResponse.setAppointment(testAppointment);
        testResponse.setText("9");
        testResponse.setCreatedAt(OffsetDateTime.now());

        testQuestionResponses = Arrays.asList(
            new QuestionResponseDto("Hi [Patient First Name], how satisfied are you?", "Very satisfied"),
            new QuestionResponseDto("Would you recommend Dr [Doctor Last Name]?", "Yes")
        );
    }

    @Test
    @DisplayName("POST /services/v1/responses - Should create response successfully")
    void testCreateResponse() throws Exception {
        // Arrange
        ResponseController.ResponseRequest request = new ResponseController.ResponseRequest();
        request.question_id = 1L;
        request.appointment_id = 1L;
        request.text = "9";

        Response savedResponse = new Response();
        savedResponse.setId(2L);
        savedResponse.setQuestion(testQuestion);
        savedResponse.setAppointment(testAppointment);
        savedResponse.setText("9");
        savedResponse.setCreatedAt(OffsetDateTime.now());

        when(questionService.findById(1L)).thenReturn(Optional.of(testQuestion));
        when(appointmentService.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(responseService.save(any(Response.class))).thenReturn(savedResponse);

        // Act & Assert
        mockMvc.perform(post("/services/v1/responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.text").value("9"));
    }


    @Test
    @DisplayName("POST /services/v1/responses - Should handle null request body")
    void testCreateResponseNullRequestBody() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/services/v1/responses")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /services/v1/responses - Should handle invalid JSON")
    void testCreateResponseInvalidJson() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/services/v1/responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid json }"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /services/v1/responses - Should handle empty text")
    void testCreateResponseWithEmptyText() throws Exception {
        // Arrange
        ResponseController.ResponseRequest request = new ResponseController.ResponseRequest();
        request.question_id = 1L;
        request.appointment_id = 1L;
        request.text = "";

        Response savedResponse = new Response();
        savedResponse.setId(3L);
        savedResponse.setQuestion(testQuestion);
        savedResponse.setAppointment(testAppointment);
        savedResponse.setText("");
        savedResponse.setCreatedAt(OffsetDateTime.now());

        when(questionService.findById(1L)).thenReturn(Optional.of(testQuestion));
        when(appointmentService.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(responseService.save(any(Response.class))).thenReturn(savedResponse);

        // Act & Assert
        mockMvc.perform(post("/services/v1/responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value(""));
    }

    @Test
    @DisplayName("GET /services/v1/responses?appointmentId=1&surveyId=1 - Should return responses with replaced variables")
    void testGetResponsesWithAppointmentAndSurvey() throws Exception {
        // Arrange
        when(responseService.getResponses(1L, 1L)).thenReturn(testQuestionResponses);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses")
                        .param("appointmentId", "1")
                        .param("surveyId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].questionText").value("Hi John, how satisfied are you?"))
                .andExpect(jsonPath("$[0].responseText").value("Very satisfied"))
                .andExpect(jsonPath("$[1].questionText").value("Would you recommend Dr Smith?"))
                .andExpect(jsonPath("$[1].responseText").value("Yes"));
    }


    @Test
    @DisplayName("GET /services/v1/responses?appointmentId=1&surveyId=1 - Should handle empty responses list")
    void testGetResponsesWithEmptyList() throws Exception {
        // Arrange
        when(responseService.getResponses(1L, 1L)).thenReturn(Collections.emptyList());
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses")
                        .param("appointmentId", "1")
                        .param("surveyId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /services/v1/responses?appointmentId=1&surveyId=1 - Should handle appointment with null patient")
    void testGetResponsesWithNullPatient() throws Exception {
        // Arrange
        Appointment appointmentWithNullPatient = new Appointment();
        appointmentWithNullPatient.setId(1L);
        appointmentWithNullPatient.setPatient(null);
        appointmentWithNullPatient.setDoctor(testDoctor);
        appointmentWithNullPatient.setDiagnoses("Hypertension");

        when(responseService.getResponses(1L, 1L)).thenReturn(testQuestionResponses);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(appointmentWithNullPatient);

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses")
                        .param("appointmentId", "1")
                        .param("surveyId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].questionText").value("Hi , how satisfied are you?"));
    }

    @Test
    @DisplayName("GET /services/v1/responses?appointmentId=1&surveyId=1 - Should handle appointment with null doctor")
    void testGetResponsesWithNullDoctor() throws Exception {
        // Arrange
        Appointment appointmentWithNullDoctor = new Appointment();
        appointmentWithNullDoctor.setId(1L);
        appointmentWithNullDoctor.setPatient(testPatient);
        appointmentWithNullDoctor.setDoctor(null);
        appointmentWithNullDoctor.setDiagnoses("Hypertension");

        when(responseService.getResponses(1L, 1L)).thenReturn(testQuestionResponses);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(appointmentWithNullDoctor);

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses")
                        .param("appointmentId", "1")
                        .param("surveyId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].questionText").value("Would you recommend Dr ?"));
    }

    @Test
    @DisplayName("GET /services/v1/responses - Should return all responses")
    void testGetAllResponses() throws Exception {
        // Arrange
        List<Response> responses = Arrays.asList(testResponse);
        when(responseService.getAllResponses()).thenReturn(responses);

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].text").value("9"));
    }

    @Test
    @DisplayName("GET /services/v1/responses - Should return empty list when no responses exist")
    void testGetAllResponsesEmptyList() throws Exception {
        // Arrange
        when(responseService.getAllResponses()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("POST /services/v1/responses - Should handle different response types")
    void testCreateResponseDifferentTypes() throws Exception {
        // Arrange
        ResponseController.ResponseRequest request = new ResponseController.ResponseRequest();
        request.question_id = 1L;
        request.appointment_id = 1L;
        request.text = "Very satisfied with the care provided";

        Response savedResponse = new Response();
        savedResponse.setId(4L);
        savedResponse.setQuestion(testQuestion);
        savedResponse.setAppointment(testAppointment);
        savedResponse.setText("Very satisfied with the care provided");
        savedResponse.setCreatedAt(OffsetDateTime.now());

        when(questionService.findById(1L)).thenReturn(Optional.of(testQuestion));
        when(appointmentService.findById(1L)).thenReturn(Optional.of(testAppointment));
        when(responseService.save(any(Response.class))).thenReturn(savedResponse);

        // Act & Assert
        mockMvc.perform(post("/services/v1/responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Very satisfied with the care provided"));
    }

    @Test
    @DisplayName("GET /services/v1/responses?appointmentId=1&surveyId=1 - Should handle multiple responses")
    void testGetResponsesWithMultipleResponses() throws Exception {
        // Arrange
        List<QuestionResponseDto> multipleResponses = Arrays.asList(
            new QuestionResponseDto("Hi [Patient First Name], how satisfied are you?", "Very satisfied"),
            new QuestionResponseDto("Would you recommend Dr [Doctor Last Name]?", "Yes"),
            new QuestionResponseDto("How was your experience with [Diagnosis]?", "Good")
        );

        when(responseService.getResponses(1L, 1L)).thenReturn(multipleResponses);
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);

        // Act & Assert
        mockMvc.perform(get("/services/v1/responses")
                        .param("appointmentId", "1")
                        .param("surveyId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].questionText").value("Hi John, how satisfied are you?"))
                .andExpect(jsonPath("$[1].questionText").value("Would you recommend Dr Smith?"))
                .andExpect(jsonPath("$[2].questionText").value("How was your experience with Hypertension?"));
    }
}
