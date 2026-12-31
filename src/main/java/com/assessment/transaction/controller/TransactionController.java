package com.assessment.transaction.controller;

import com.assessment.transaction.dto.TransactionImportResult;
import com.assessment.transaction.dto.TransactionRequest;
import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.repository.TransactionRepository;
import com.assessment.transaction.service.TransactionImportService;
import com.assessment.transaction.service.TransactionProcessor;
import com.assessment.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionProcessor transactionProcessor;
    private final TransactionImportService transactionImportService;
    private final TransactionRepository transactionRepository;

    public TransactionController(TransactionService transactionService, TransactionProcessor transactionProcessor
    ,TransactionImportService transactionImportService,TransactionRepository transactionRepository) {
        this.transactionService = transactionService;
        this.transactionProcessor = transactionProcessor;
        this.transactionImportService =transactionImportService;
        this.transactionRepository= transactionRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionEntity submitTransaction(
            @Valid @RequestBody TransactionRequest request) {

        return transactionService.submitTransaction(request);
    }

    @PostMapping("/process")
    @ResponseStatus(HttpStatus.OK)
    public String processTransactions() {

        transactionProcessor.processReceivedTransactions();

        return "Transaction processing triggered";
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.OK)
    public TransactionImportResult importTransactions() {
        return transactionImportService.importTransactions();
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<TransactionEntity> getAllTransactions(){
        return transactionRepository.findAll();
    }
}
