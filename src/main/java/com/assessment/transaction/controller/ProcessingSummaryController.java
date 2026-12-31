package com.assessment.transaction.controller;

import com.assessment.transaction.dto.ProcessingSummaryDTO;
import com.assessment.transaction.service.ProcessingSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/processing")
public class ProcessingSummaryController {

    private final ProcessingSummaryService processingSummaryService;

    public ProcessingSummaryController(ProcessingSummaryService processingSummaryService) {
        this.processingSummaryService = processingSummaryService;
    }

    @GetMapping("/summary")
    public ProcessingSummaryDTO getSummary() {
        return processingSummaryService.getSummary();
    }
}