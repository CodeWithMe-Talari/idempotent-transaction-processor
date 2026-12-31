package com.assessment.transaction.service;

import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.exception.TransientProcessingException;
import com.assessment.transaction.repository.AccountRepository;
import com.assessment.transaction.repository.LedgerEntryRepository;
import com.assessment.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TransactionProcessor {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransactionExecutionService transactionExecutionService;

    public TransactionProcessor(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerEntryRepository,
            TransactionExecutionService transactionExecutionService) {

        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.transactionExecutionService = transactionExecutionService;
    }

    public void processReceivedTransactions() {

        List<TransactionEntity> transactions =
                transactionRepository.findByStatusIn(
                        List.of(
                                TransactionStatus.RECEIVED,
                                TransactionStatus.PENDING,
                                TransactionStatus.RETRY_PENDING
                        )
                );

        //to sort before processing
        transactions.sort(
                Comparator.comparing(TransactionEntity::getSequenceNumber)
        );

        for(TransactionEntity transaction : transactions){
            try {
                transactionExecutionService.processTransaction(
                        transaction.getId()
                );

            } catch (TransientProcessingException exception) {

                handleTransientFailure(transaction, exception);

            } catch (Exception exception) {

                transaction.setStatus(TransactionStatus.FAILED);
                transaction.setFailureReason(exception.getMessage());
                transaction.setUpdatedAt(LocalDateTime.now());

                transactionRepository.save(transaction);
            }
        }

    }

    private static final int MAX_ATTEMPTS = 3;

    private void handleTransientFailure(
            TransactionEntity transaction,
            TransientProcessingException exception) {

        int retryCount = transaction.getRetryCount() + 1;

        transaction.setRetryCount(retryCount);
        transaction.setFailureReason(exception.getMessage());
        transaction.setUpdatedAt(LocalDateTime.now());

        if (retryCount >= MAX_ATTEMPTS) {
            transaction.setStatus(TransactionStatus.FAILED);
        } else {
            transaction.setStatus(TransactionStatus.RETRY_PENDING);
        }

        transactionRepository.save(transaction);
    }
}
