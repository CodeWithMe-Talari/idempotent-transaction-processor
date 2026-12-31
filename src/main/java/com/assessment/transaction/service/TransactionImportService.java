package com.assessment.transaction.service;

import com.assessment.transaction.dto.TransactionImportResult;
import com.assessment.transaction.dto.TransactionRequest;
import com.assessment.transaction.input.TransactionInputSource;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TransactionImportService {

    private final TransactionInputSource inputSource;
    private final TransactionService transactionService;
    private final Validator validator;

    public TransactionImportService(
            TransactionInputSource inputSource,
            TransactionService transactionService, Validator validator) {
        this.inputSource = inputSource;
        this.transactionService = transactionService;
        this.validator = validator;
    }

    public TransactionImportResult importTransactions() {

        List<TransactionRequest> transactions =
                inputSource.readTransactions();

        int importedCount = 0;
        List<String> errors = new ArrayList<>();

        for (TransactionRequest request : transactions) {

            try {
                Set<ConstraintViolation<TransactionRequest>> violations =
                        validator.validate(request);

                if (!violations.isEmpty()) {
                    String validationErrors = violations.stream()
                            .map(ConstraintViolation::getMessage)
                            .collect(Collectors.joining(", "));

                    errors.add(request.transactionId() + ": " + validationErrors);
                    continue;
                }
                transactionService.submitTransaction(request);
                importedCount++;

            } catch (Exception exception) {
                errors.add(
                        request.transactionId() + ": " + exception.getMessage()
                );
            }
        }

        return new TransactionImportResult(
                importedCount,
                errors.size(),
                errors
        );
    }
}