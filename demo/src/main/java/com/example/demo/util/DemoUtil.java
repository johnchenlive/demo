package com.example.demo.util;

import com.example.demo.model.Appointment;

public class DemoUtil {

    /**
     * Replace text variables in the question text with actual values from the appointment.
     *
     * Examples of original text with variables -
     *   1 Hi [Patient First Name], on a scale of 1–10, would you recommend Dr [Doctor Last Name] to a friend or family member?
     *   2 Thank you. You were diagnosed with [Diagnosis]. Did Dr [Doctor Last Name] explain how to manage this diagnosis in a way you could understand?
     *   3 We appreciate the feedback. One last question: how do you feel about being diagnosed with [Diagnosis]
     * @param text - original text with variables
     * @param appointment - appointment with patient and doctor
     * @return replaced text
     */
    public static String replaceTextVariables(String text,  Appointment appointment){
        if (text == null || appointment == null) {
            return "";
        }

        String patientFirstName = appointment.getPatient() != null ? appointment.getPatient().getFirstName() : "";
        String doctorLastName   = appointment.getDoctor() != null ? appointment.getDoctor().getLastName() : "";
        String diagnosis        = appointment.getDiagnoses() != null ? appointment.getDiagnoses() : "";

        String replaced = text
                .replace("[Patient First Name]", patientFirstName)
                .replace("[Doctor Last Name]", doctorLastName)
                .replace("[Diagnosis]", diagnosis);
        return replaced;
    }
}
