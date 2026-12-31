package com.assessment.transaction.service;

import com.assessment.transaction.dto.TransactionRequest;
import com.assessment.transaction.enums.TransactionType;
import com.assessment.transaction.input.TransactionInputSource;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionImportServiceTest {

    @Test
    void shouldImportValidTransactionsSuccessfully() {

        TransactionInputSource inputSource =
                mock(TransactionInputSource.class);

        TransactionService transactionService =
                mock(TransactionService.class);

        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        Validator validator = factory.getValidator();

        TransactionImportService importService =
                new TransactionImportService(
                        inputSource,
                        transactionService,
                        validator
                );

        TransactionRequest request = new TransactionRequest(
                "FILE-TXN-TEST-001",
                "ACC01",
                com.assessment.transaction.enums.TransactionType.CREDIT,
                new BigDecimal("100.00"),
                "INR",
                1L,
                "FILE-REQ-TEST-001"
        );

        when(inputSource.readTransactions())
                .thenReturn(List.of(request));

        var result = importService.importTransactions();

        assertEquals(1, result.importedCount());
        assertEquals(0, result.rejectedCount());
        assertTrue(result.errors().isEmpty());

        verify(transactionService, times(1))
                .submitTransaction(request);

        factory.close();
    }


    @Test
    void shouldRejectInvalidTransactionAndContinueImporting() {

        TransactionInputSource inputSource =
                mock(TransactionInputSource.class);

        TransactionService transactionService =
                mock(TransactionService.class);

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            TransactionImportService importService =
                    new TransactionImportService(
                            inputSource,
                            transactionService,
                            validator
                    );

            TransactionRequest invalidRequest = new TransactionRequest(
                    "FILE-TXN-INVALID",
                    "ACC01",
                    TransactionType.CREDIT,
                    new BigDecimal("-100.00"),
                    "INR",
                    1L,
                    "FILE-REQ-INVALID"
            );

            TransactionRequest validRequest = new TransactionRequest(
                    "FILE-TXN-VALID",
                    "ACC01",
                    TransactionType.CREDIT,
                    new BigDecimal("200.00"),
                    "INR",
                    2L,
                    "FILE-REQ-VALID"
            );

            when(inputSource.readTransactions())
                    .thenReturn(List.of(invalidRequest, validRequest));

            var result = importService.importTransactions();

            assertEquals(1, result.importedCount());
            assertEquals(1, result.rejectedCount());

            verify(transactionService, never())
                    .submitTransaction(invalidRequest);

            verify(transactionService, times(1))
                    .submitTransaction(validRequest);
        }
    }

    @Test
    void shouldRejectDuplicateTransactionAndContinueImporting() {

        TransactionInputSource inputSource =
                mock(TransactionInputSource.class);

        TransactionService transactionService =
                mock(TransactionService.class);

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            TransactionImportService importService =
                    new TransactionImportService(
                            inputSource,
                            transactionService,
                            validator
                    );

            TransactionRequest duplicateRequest = new TransactionRequest(
                    "FILE-TXN-DUPLICATE",
                    "ACC01",
                    TransactionType.CREDIT,
                    new BigDecimal("100.00"),
                    "INR",
                    1L,
                    "FILE-REQ-DUPLICATE"
            );

            TransactionRequest validRequest = new TransactionRequest(
                    "FILE-TXN-NEW",
                    "ACC01",
                    TransactionType.CREDIT,
                    new BigDecimal("200.00"),
                    "INR",
                    2L,
                    "FILE-REQ-NEW"
            );

            when(inputSource.readTransactions())
                    .thenReturn(List.of(duplicateRequest, validRequest));

            doThrow(new IllegalArgumentException("Transaction already exists"))
                    .when(transactionService)
                    .submitTransaction(duplicateRequest);

            var result = importService.importTransactions();

            assertEquals(1, result.importedCount());
            assertEquals(1, result.rejectedCount());

            verify(transactionService, times(1))
                    .submitTransaction(duplicateRequest);

            verify(transactionService, times(1))
                    .submitTransaction(validRequest);
        }
    }
}