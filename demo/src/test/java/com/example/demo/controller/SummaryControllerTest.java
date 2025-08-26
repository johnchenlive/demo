package com.example.demo.controller;

import com.example.demo.dto.QuestionResponseDto;
import com.example.demo.model.Appointment;
import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import com.example.demo.model.Summary;
import com.example.demo.model.Survey;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.ResponseService;
import com.example.demo.service.SummaryService;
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

import java.time.Instant;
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

@WebMvcTest(SummaryController.class)
class SummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SummaryService summaryService;

    @MockBean
    private SurveyService surveyService;

    @MockBean
    private AppointmentService appointmentService;

    @MockBean
    private ResponseService responseService;

    private Survey testSurvey;
    private Appointment testAppointment;
    private Patient testPatient;
    private Doctor testDoctor;
    private Summary testSummary;
    private List<QuestionResponseDto> testResponses;

    @BeforeEach
    void setUp() {
        // Setup test data
        testSurvey = new Survey();
        testSurvey.setId(1L);
        testSurvey.setName("Patient Satisfaction Survey");
        testSurvey.setStatus("active");
        testSurvey.setCreatedBy("admin");
        testSurvey.setCreatedAt(OffsetDateTime.now());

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

        testSummary = new Summary();
        testSummary.setId(1L);
        testSummary.setSurvey(testSurvey);
        testSummary.setAppointment(testAppointment);
        testSummary.setSummaryText("Question: How satisfied are you? Response: Very satisfied");
        testSummary.setSentiment("positive");
        testSummary.setCreatedAt(Instant.now());

        testResponses = Arrays.asList(
            new QuestionResponseDto("Hi [Patient First Name], how satisfied are you?", "Very satisfied"),
            new QuestionResponseDto("Would you recommend Dr [Doctor Last Name]?", "Yes")
        );
    }

    @Test
    @DisplayName("POST /services/v1/summaries - Should create summary successfully")
    void testCreateSummary() throws Exception {
        // Arrange
        SummaryController.SummaryRequest request = new SummaryController.SummaryRequest();
        request.survey_id = 1L;
        request.appointment_id = 1L;
        request.summary_text = "Optional summary text";
        request.sentiment = "positive";

        Summary savedSummary = new Summary();
        savedSummary.setId(2L);
        savedSummary.setSurvey(testSurvey);
        savedSummary.setAppointment(testAppointment);
        savedSummary.setSummaryText("Question: Hi John, how satisfied are you?\nResponse: Very satisfied\nQuestion: Would you recommend Dr Smith?\nResponse: Yes");
        savedSummary.setSentiment("positive");
        savedSummary.setCreatedAt(Instant.now());

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);
        when(responseService.getResponses(1L, 1L)).thenReturn(testResponses);
        when(summaryService.save(any(Summary.class))).thenReturn(savedSummary);

        // Act & Assert
        mockMvc.perform(post("/services/v1/summaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.sentiment").value("positive"));
    }


    @Test
    @DisplayName("POST /services/v1/summaries - Should handle null sentiment")
    void testCreateSummaryWithNullSentiment() throws Exception {
        // Arrange
        SummaryController.SummaryRequest request = new SummaryController.SummaryRequest();
        request.survey_id = 1L;
        request.appointment_id = 1L;
        request.sentiment = null;

        Summary savedSummary = new Summary();
        savedSummary.setId(3L);
        savedSummary.setSurvey(testSurvey);
        savedSummary.setAppointment(testAppointment);
        savedSummary.setSummaryText("Question: Hi John, how satisfied are you?\nResponse: Very satisfied");
        savedSummary.setSentiment("neutral");
        savedSummary.setCreatedAt(Instant.now());

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);
        when(responseService.getResponses(1L, 1L)).thenReturn(testResponses);
        when(summaryService.save(any(Summary.class))).thenReturn(savedSummary);

        // Act & Assert
        mockMvc.perform(post("/services/v1/summaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sentiment").value("neutral"));
    }

    @Test
    @DisplayName("POST /services/v1/summaries - Should handle empty responses list")
    void testCreateSummaryWithEmptyResponses() throws Exception {
        // Arrange
        SummaryController.SummaryRequest request = new SummaryController.SummaryRequest();
        request.survey_id = 1L;
        request.appointment_id = 1L;
        request.sentiment = "neutral";

        Summary savedSummary = new Summary();
        savedSummary.setId(4L);
        savedSummary.setSurvey(testSurvey);
        savedSummary.setAppointment(testAppointment);
        savedSummary.setSummaryText("");
        savedSummary.setSentiment("neutral");
        savedSummary.setCreatedAt(Instant.now());

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(testAppointment);
        when(responseService.getResponses(1L, 1L)).thenReturn(Collections.emptyList());
        when(summaryService.save(any(Summary.class))).thenReturn(savedSummary);

        // Act & Assert
        mockMvc.perform(post("/services/v1/summaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summaryText").value(""));
    }

    @Test
    @DisplayName("POST /services/v1/summaries - Should handle null request body")
    void testCreateSummaryNullRequestBody() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/services/v1/summaries")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /services/v1/summaries - Should return all summaries")
    void testGetAllSummaries() throws Exception {
        // Arrange
        List<Summary> summaries = Arrays.asList(testSummary);
        when(summaryService.findAll()).thenReturn(summaries);

        // Act & Assert
        mockMvc.perform(get("/services/v1/summaries"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].sentiment").value("positive"));
    }

    @Test
    @DisplayName("GET /services/v1/summaries - Should return empty list when no summaries exist")
    void testGetAllSummariesEmptyList() throws Exception {
        // Arrange
        when(summaryService.findAll()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/services/v1/summaries"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isEmpty());
    }


    @Test
    @DisplayName("GET /services/v1/summaries/{id} - Should return 404 when summary not found")
    void testGetSummaryByIdNotFound() throws Exception {
        // Arrange
        when(summaryService.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/services/v1/summaries/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /services/v1/summaries - Should handle appointment with null patient")
    void testCreateSummaryWithNullPatient() throws Exception {
        // Arrange
        Appointment appointmentWithNullPatient = new Appointment();
        appointmentWithNullPatient.setId(1L);
        appointmentWithNullPatient.setPatient(null);
        appointmentWithNullPatient.setDoctor(testDoctor);
        appointmentWithNullPatient.setDiagnoses("Hypertension");

        SummaryController.SummaryRequest request = new SummaryController.SummaryRequest();
        request.survey_id = 1L;
        request.appointment_id = 1L;
        request.sentiment = "neutral";

        Summary savedSummary = new Summary();
        savedSummary.setId(5L);
        savedSummary.setSurvey(testSurvey);
        savedSummary.setAppointment(appointmentWithNullPatient);
        savedSummary.setSummaryText("Question: Hi , how satisfied are you?\nResponse: Very satisfied");
        savedSummary.setSentiment("neutral");

        when(surveyService.findById(1L)).thenReturn(Optional.of(testSurvey));
        when(appointmentService.getAppointmentWithPatientAndDoctor(1L)).thenReturn(appointmentWithNullPatient);
        when(responseService.getResponses(1L, 1L)).thenReturn(testResponses);
        when(summaryService.save(any(Summary.class))).thenReturn(savedSummary);

        // Act & Assert
        mockMvc.perform(post("/services/v1/summaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
