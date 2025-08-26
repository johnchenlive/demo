package com.example.demo.util;

import com.example.demo.model.Appointment;
import com.example.demo.model.Doctor;
import com.example.demo.model.Patient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class DemoUtilTest {

    @Test
    @DisplayName("Should replace all variables when appointment has complete data")
    void testReplaceTextVariablesWithCompleteData() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "Hi [Patient First Name], on a scale of 1–10, would you recommend Dr [Doctor Last Name] to a friend or family member? You were diagnosed with [Diagnosis].";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        String expected = "Hi John, on a scale of 1–10, would you recommend Dr Smith to a friend or family member? You were diagnosed with Hypertension.";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should return empty string when text is null")
    void testReplaceTextVariablesWithNullText() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        // Act
        String result = DemoUtil.replaceTextVariables(null, appointment);
        
        // Assert
        assertEquals("", result);
    }

    @Test
    @DisplayName("Should return empty string when appointment is null")
    void testReplaceTextVariablesWithNullAppointment() {
        // Arrange
        String text = "Hi [Patient First Name], how are you?";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, null);
        
        // Assert
        assertEquals("", result);
    }

    @Test
    @DisplayName("Should replace variables with empty strings when patient is null")
    void testReplaceTextVariablesWithNullPatient() {
        // Arrange
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(null);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "Hi [Patient First Name], Dr [Doctor Last Name] diagnosed you with [Diagnosis].";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        String expected = "Hi , Dr Smith diagnosed you with Hypertension.";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should replace variables with empty strings when doctor is null")
    void testReplaceTextVariablesWithNullDoctor() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(null);
        appointment.setDiagnoses("Hypertension");
        
        String text = "Hi [Patient First Name], Dr [Doctor Last Name] diagnosed you with [Diagnosis].";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        String expected = "Hi John, Dr  diagnosed you with Hypertension.";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should replace variables with empty strings when diagnosis is null")
    void testReplaceTextVariablesWithNullDiagnosis() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses(null);
        
        String text = "Hi [Patient First Name], Dr [Doctor Last Name] diagnosed you with [Diagnosis].";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        String expected = "Hi John, Dr Smith diagnosed you with .";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should handle text with no variables")
    void testReplaceTextVariablesWithNoVariables() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "This is a simple text with no variables.";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        assertEquals(text, result);
    }

    @Test
    @DisplayName("Should handle text with only some variables")
    void testReplaceTextVariablesWithPartialVariables() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "Hi [Patient First Name], how are you today?";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        String expected = "Hi John, how are you today?";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should handle empty text")
    void testReplaceTextVariablesWithEmptyText() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        assertEquals("", result);
    }

    @Test
    @DisplayName("Should handle multiple occurrences of the same variable")
    void testReplaceTextVariablesWithMultipleOccurrences() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "Hi [Patient First Name], Dr [Doctor Last Name] will see you. [Patient First Name], please wait here.";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        String expected = "Hi John, Dr Smith will see you. John, please wait here.";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should handle case sensitivity correctly")
    void testReplaceTextVariablesCaseSensitivity() {
        // Arrange
        Patient patient = new Patient();
        patient.setFirstName("John");
        
        Doctor doctor = new Doctor();
        doctor.setLastName("Smith");
        
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDiagnoses("Hypertension");
        
        String text = "Hi [patient first name], Dr [doctor last name] diagnosed you with [diagnosis].";
        
        // Act
        String result = DemoUtil.replaceTextVariables(text, appointment);
        
        // Assert
        // Should not replace variables with different case
        String expected = "Hi [patient first name], Dr [doctor last name] diagnosed you with [diagnosis].";
        assertEquals(expected, result);
    }
}
