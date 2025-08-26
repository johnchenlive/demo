package com.example.demo.service;

import com.example.demo.model.Summary;
import com.example.demo.repository.SummaryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SummaryService {

    private final SummaryRepository summaryRepository;

    public SummaryService(SummaryRepository summaryRepository) {
        this.summaryRepository = summaryRepository;
    }

    public Summary save(Summary summary) {
        return summaryRepository.save(summary);
    }

    public Optional<Summary> findById(Long id) {
        return summaryRepository.findById(id);
    }

    public List<Summary> findAll() {
        return summaryRepository.findAll();
    }

    public void deleteById(Long id) {
        summaryRepository.deleteById(id);
    }
}

