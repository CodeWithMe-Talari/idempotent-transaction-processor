package com.assessment.transaction.service;

import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.exception.TransientProcessingException;
import com.assessment.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionProcessorTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionExecutionService transactionExecutionService;

    @InjectMocks
    private TransactionProcessor transactionProcessor;

    @Test
    void shouldMarkTransactionRetryPendingAfterTransientFailure() {

        // Arrange
        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(1L);
        transaction.setTransactionId("TXN-RETRY-TEST");
        transaction.setRetryCount(0);
        transaction.setStatus(TransactionStatus.RECEIVED);

        when(transactionRepository.findByStatusIn(anyList()))
                .thenReturn(new ArrayList<>(List.of(transaction)));

        doThrow(new TransientProcessingException("Temporary failure"))
                .when(transactionExecutionService)
                .processTransaction(1L);

        // Act
        transactionProcessor.processReceivedTransactions();

        // Assert
        assertEquals(1, transaction.getRetryCount());
        assertEquals(TransactionStatus.RETRY_PENDING, transaction.getStatus());

        verify(transactionRepository).save(transaction);
        verify(transactionExecutionService).processTransaction(1L);
    }

    @Test
    void shouldMarkTransactionFailedAfterMaximumAttempts() {

        // Arrange
        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(2L);
        transaction.setTransactionId("TXN-RETRY-TEST-002");
        transaction.setSequenceNumber(2L);
        transaction.setRetryCount(2);
        transaction.setStatus(TransactionStatus.RETRY_PENDING);

        when(transactionRepository.findByStatusIn(anyList()))
                .thenReturn(new ArrayList<>(List.of(transaction)));

        doThrow(new TransientProcessingException("Temporary failure"))
                .when(transactionExecutionService)
                .processTransaction(2L);

        // Act
        transactionProcessor.processReceivedTransactions();

        // Assert
        assertEquals(3, transaction.getRetryCount());
        assertEquals(TransactionStatus.FAILED, transaction.getStatus());

        verify(transactionRepository).save(transaction);
        verify(transactionExecutionService).processTransaction(2L);
    }
}