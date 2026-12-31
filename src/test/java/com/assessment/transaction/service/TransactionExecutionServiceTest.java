package com.assessment.transaction.service;

import com.assessment.transaction.entity.AccountEntity;
import com.assessment.transaction.entity.LedgerEntry;
import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.enums.TransactionType;
import com.assessment.transaction.repository.AccountRepository;
import com.assessment.transaction.repository.LedgerEntryRepository;
import com.assessment.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TransactionExecutionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private LedgerEntryRepository ledgerEntryRepository;

    @InjectMocks
    private TransactionExecutionService transactionExecutionService;

    @Test
    void shouldProcessCreditTransactionSuccessfully() {

        // Arrange
        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(1L);
        transaction.setTransactionId("TXN-TEST-001");
        transaction.setAccountId("ACC-TEST-001");
        transaction.setTransactionType(TransactionType.CREDIT);
        transaction.setAmount(new BigDecimal("200.00"));
        transaction.setSequenceNumber(1L);
        transaction.setRetryCount(0);
        transaction.setStatus(TransactionStatus.RECEIVED);

        AccountEntity account = new AccountEntity();
        account.setAccountId("ACC-TEST-001");
        account.setBalance(new BigDecimal("500.00"));
        account.setNextExpectedSequence(1L);

        when(transactionRepository.findById(1L))
                .thenReturn(Optional.of(transaction));

        when(accountRepository.findByAccountId("ACC-TEST-001"))
                .thenReturn(Optional.of(account));

        // Act
        transactionExecutionService.processTransaction(1L);

        // Assert
        assertEquals(new BigDecimal("700.00"), account.getBalance());
        assertEquals(2L, account.getNextExpectedSequence());
        assertEquals(TransactionStatus.PROCESSED, transaction.getStatus());

        verify(accountRepository).save(account);
        verify(ledgerEntryRepository).save(any(LedgerEntry.class));
    }

    @Test
    void shouldRejectDebitWhenInsufficientBalance() {

        // Arrange
        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(2L);
        transaction.setTransactionId("TXN-TEST-002");
        transaction.setAccountId("ACC-TEST-001");
        transaction.setTransactionType(TransactionType.DEBIT);
        transaction.setAmount(new BigDecimal("700.00"));
        transaction.setSequenceNumber(1L);
        transaction.setRetryCount(0);
        transaction.setStatus(TransactionStatus.RECEIVED);

        AccountEntity account = new AccountEntity();
        account.setAccountId("ACC-TEST-001");
        account.setBalance(new BigDecimal("500.00"));
        account.setNextExpectedSequence(1L);

        when(transactionRepository.findById(2L))
                .thenReturn(Optional.of(transaction));

        when(accountRepository.findByAccountId("ACC-TEST-001"))
                .thenReturn(Optional.of(account));

        // Act & Assert
        assertThrows(IllegalStateException.class,
                () -> transactionExecutionService.processTransaction(2L));

        // Verify
        assertEquals(new BigDecimal("500.00"), account.getBalance());

        verify(accountRepository, never()).save(any(AccountEntity.class));
        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void shouldMarkTransactionPendingWhenSequenceIsFuture() {

        // Arrange
        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(3L);
        transaction.setTransactionId("TXN-TEST-003");
        transaction.setAccountId("ACC-TEST-001");
        transaction.setTransactionType(TransactionType.CREDIT);
        transaction.setAmount(new BigDecimal("200.00"));
        transaction.setSequenceNumber(3L);
        transaction.setRetryCount(0);
        transaction.setStatus(TransactionStatus.RECEIVED);

        AccountEntity account = new AccountEntity();
        account.setAccountId("ACC-TEST-001");
        account.setBalance(new BigDecimal("500.00"));
        account.setNextExpectedSequence(2L);

        when(transactionRepository.findById(3L))
                .thenReturn(Optional.of(transaction));

        when(accountRepository.findByAccountId("ACC-TEST-001"))
                .thenReturn(Optional.of(account));

        // Act
        transactionExecutionService.processTransaction(3L);

        // Assert
        assertEquals(TransactionStatus.PENDING, transaction.getStatus());

        assertEquals(new BigDecimal("500.00"), account.getBalance());

        assertEquals(2L, account.getNextExpectedSequence());

        verify(accountRepository, never()).save(any(AccountEntity.class));

        verify(ledgerEntryRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void shouldRejectTransactionWhenAccountDoesNotExist() {

        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(4L);
        transaction.setTransactionId("TXN-UNKNOWN-001");
        transaction.setAccountId("ACC-UNKNOWN");
        transaction.setTransactionType(TransactionType.CREDIT);
        transaction.setAmount(new BigDecimal("100.00"));
        transaction.setSequenceNumber(1L);
        transaction.setStatus(TransactionStatus.RECEIVED);

        when(transactionRepository.findById(4L))
                .thenReturn(Optional.of(transaction));

        when(accountRepository.findByAccountId("ACC-UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> transactionExecutionService.processTransaction(4L));

        verify(accountRepository, never()).save(any());
        verify(ledgerEntryRepository, never()).save(any());
    }
}