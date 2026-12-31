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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class TransactionExecutionIntegrationTest {

    @Autowired
    private TransactionExecutionService transactionExecutionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @MockitoSpyBean
    private LedgerEntryRepository ledgerEntryRepository;

    @Test
    void shouldRollbackTransactionWhenLedgerInsertionFails() {

        String accountId = "ACC-ROLLBACK-" + UUID.randomUUID();
        String businessTransactionId = "TXN-ROLLBACK-" + UUID.randomUUID();

        // Arrange: Create account
        AccountEntity account = new AccountEntity();
        account.setAccountId(accountId);
        account.setBalance(new BigDecimal("500.00"));
        account.setNextExpectedSequence(1L);

        accountRepository.save(account);

        // Arrange: Create transaction
        TransactionEntity transaction = new TransactionEntity();

        transaction.setTransactionId(businessTransactionId);
        transaction.setAccountId(accountId);
        transaction.setTransactionType(TransactionType.CREDIT);
        transaction.setAmount(new BigDecimal("300.00"));
        transaction.setCurrency("INR");
        transaction.setSequenceNumber(1L);
        transaction.setRequestId("REQ-ROLLBACK-001");
        transaction.setRetryCount(0);
        transaction.setStatus(TransactionStatus.RECEIVED);

        transaction = transactionRepository.save(transaction);

        Long transactionId = transaction.getId();

        doThrow(new RuntimeException("Simulated ledger failure"))
                .when(ledgerEntryRepository)
                .save(any(LedgerEntry.class));

        assertThrows(RuntimeException.class,
                () -> transactionExecutionService.processTransaction(transactionId));

        // Verify account balance remains unchanged
        AccountEntity updatedAccount = accountRepository
                .findByAccountId("ACC-ROLLBACK")
                .orElseThrow();

        assertEquals(new BigDecimal("500.00"), updatedAccount.getBalance());

        // Verify no ledger entry was persisted
        assertFalse(ledgerEntryRepository.existsByTransactionId("TXN-ROLLBACK-001"));

        // Verify transaction status was not changed to PROCESSED
        TransactionEntity updatedTransaction = transactionRepository
                .findById(transactionId)
                .orElseThrow();

        assertEquals(TransactionStatus.RECEIVED, updatedTransaction.getStatus());
    }

    @Test
    void shouldPreventDuplicateLedgerEntries() {
        String accountId = "ACC-ROLLBACK-" + UUID.randomUUID();
        String businessTransactionId =
                "TXN-LEDGER-DUP-" + UUID.randomUUID();
        LedgerEntry firstEntry = new LedgerEntry();
        firstEntry.setTransactionId(businessTransactionId);
        firstEntry.setAccountId(accountId);
        firstEntry.setTransactionType(TransactionType.CREDIT);
        firstEntry.setAmount(new BigDecimal("100.00"));
        firstEntry.setBalanceAfter(new BigDecimal("600.00"));

        ledgerEntryRepository.saveAndFlush(firstEntry);

        LedgerEntry duplicateEntry = new LedgerEntry();
        duplicateEntry.setTransactionId(businessTransactionId);
        duplicateEntry.setAccountId(accountId);
        duplicateEntry.setTransactionType(TransactionType.CREDIT);
        duplicateEntry.setAmount(new BigDecimal("100.00"));
        duplicateEntry.setBalanceAfter(new BigDecimal("700.00"));

        assertThrows(RuntimeException.class,
                () -> ledgerEntryRepository.saveAndFlush(duplicateEntry));
    }
}
