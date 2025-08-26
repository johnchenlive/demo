package com.example.demo.service;

import com.example.demo.model.Question;
import com.example.demo.model.Survey;
import com.example.demo.repository.QuestionRepository;
import com.example.demo.repository.SurveyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class QuestionService {

    private final QuestionRepository repository;

    public QuestionService(QuestionRepository repository, SurveyRepository surveyRepository) {
        this.repository = repository;
    }

    public Optional<Question> findById(Long id) {
        return repository.findById(id);
    }

    public List<Question> getAllQuestions() {
        return repository.findAll();
    }

    public List<Question> getQuestionsBySurvey(Long surveyId) {
        return repository.findAllBySurveyId(surveyId);
    }

    public Question save(Question question) {
        return repository.save(question);
    }
}
