package com.assessment.transaction.service;

import com.assessment.transaction.dto.TransactionRequest;
import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.enums.TransactionType;
import com.assessment.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldRejectDuplicateTransaction() {

        TransactionRequest request = new TransactionRequest(
                "TXN-DUP-001",
                "ACC01",
                TransactionType.CREDIT,
                new BigDecimal("100.00"),
                "INR",
                1L,
                "REQ-DUP-001"
        );

        when(transactionRepository.existsByTransactionId("TXN-DUP-001"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.submitTransaction(request));

        verify(transactionRepository, never()).save(any(TransactionEntity.class));
    }

    @Test
    void shouldSubmitTransactionSuccessfully() {

        TransactionRequest request = new TransactionRequest(
                "TXN-NEW-001",
                "ACC01",
                TransactionType.CREDIT,
                new BigDecimal("250.00"),
                "INR",
                1L,
                "REQ-NEW-001"
        );

        when(transactionRepository.existsByTransactionId("TXN-NEW-001"))
                .thenReturn(false);

        when(transactionRepository.save(any(TransactionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionEntity result = transactionService.submitTransaction(request);

        assertNotNull(result);
        assertEquals("TXN-NEW-001", result.getTransactionId());
        assertEquals("ACC01", result.getAccountId());
        assertEquals(TransactionType.CREDIT, result.getTransactionType());
        assertEquals(new BigDecimal("250.00"), result.getAmount());
        assertEquals(TransactionStatus.RECEIVED, result.getStatus());

        verify(transactionRepository).save(any(TransactionEntity.class));
    }
}