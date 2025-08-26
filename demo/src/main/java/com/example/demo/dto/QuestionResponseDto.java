package com.example.demo.dto;

public class QuestionResponseDto {
    private  String questionText;
    private final String responseText;

    public QuestionResponseDto(String questionText, String responseText) {
        this.questionText = questionText;
        this.responseText = responseText;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getResponseText() {
        return responseText;
    }

    public void setQuestionText(String replace) {
        this.questionText = replace;
    }
}
