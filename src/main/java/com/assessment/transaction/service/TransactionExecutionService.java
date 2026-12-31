package com.assessment.transaction.service;

import com.assessment.transaction.entity.AccountEntity;
import com.assessment.transaction.entity.LedgerEntry;
import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.exception.TransientProcessingException;
import com.assessment.transaction.repository.AccountRepository;
import com.assessment.transaction.repository.LedgerEntryRepository;
import com.assessment.transaction.repository.TransactionRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionExecutionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransactionExecutionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerEntryRepository) {

        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public void processTransaction(Long transactionId) {

        TransactionEntity transaction = transactionRepository
                .findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found: " + transactionId));

        if (transaction.getStatus() != TransactionStatus.RECEIVED
                && transaction.getStatus() != TransactionStatus.PENDING
                && transaction.getStatus() != TransactionStatus.RETRY_PENDING) {

            throw new IllegalStateException(
                    "Transaction is not eligible for processing"
            );
        }

        AccountEntity account = accountRepository
                .findByAccountId(transaction.getAccountId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Account not found: " + transaction.getAccountId()));

        if (transaction.getSequenceNumber()
                > account.getNextExpectedSequence()) {

            transaction.setStatus(TransactionStatus.PENDING);
            transaction.setUpdatedAt(LocalDateTime.now());
            transactionRepository.save(transaction);

            return;
        }

        if (transaction.getSequenceNumber()
                < account.getNextExpectedSequence()) {

            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason("Stale transaction sequence");
            transaction.setUpdatedAt(LocalDateTime.now());

            transactionRepository.save(transaction);
            return;
        }

        BigDecimal currentBalance = account.getBalance();
        BigDecimal amount = transaction.getAmount();

        BigDecimal newBalance;

        switch (transaction.getTransactionType()) {

            case CREDIT:
                newBalance = currentBalance.add(amount);
                break;

            case DEBIT:
                newBalance = currentBalance.subtract(amount);

                if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalStateException(
                            "Insufficient account balance");
                }
                break;

            case REVERSAL:
                // We will implement reversal rules separately.
                throw new UnsupportedOperationException(
                        "Reversal processing is not implemented yet");

            default:
                throw new IllegalArgumentException(
                        "Unsupported transaction type");
        }
        //to save the value in DB
        account.setBalance(newBalance);

        //to update the record/ rollback in ledger
        LedgerEntry ledgerEntry = new LedgerEntry();

        ledgerEntry.setTransactionId(transaction.getTransactionId());
        ledgerEntry.setAccountId(transaction.getAccountId());
        ledgerEntry.setTransactionType(transaction.getTransactionType());
        ledgerEntry.setAmount(transaction.getAmount());
        ledgerEntry.setBalanceAfter(newBalance);

        ledgerEntryRepository.save(ledgerEntry);


        //increment the sequence
        account.setNextExpectedSequence(
                account.getNextExpectedSequence() + 1
        );

        transaction.setFailureReason(null);
        transaction.setStatus(TransactionStatus.PROCESSED);
        transaction.setUpdatedAt(LocalDateTime.now());

        accountRepository.save(account);
        transactionRepository.save(transaction);
    }
}