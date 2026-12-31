package com.assessment.transaction.service;

import com.assessment.transaction.dto.TransactionRequest;
import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionEntity submitTransaction(TransactionRequest request) {

        // 1. Check duplicate transaction
        if (transactionRepository.existsByTransactionId(
                request.transactionId())) {
            throw new IllegalArgumentException(
                    "Transaction already exists: " + request.transactionId());
        }

        // 2. Convert DTO into Entity
        TransactionEntity transaction = new TransactionEntity();

        transaction.setTransactionId(request.transactionId());
        transaction.setAccountId(request.accountId());
        transaction.setTransactionType(request.transactionType());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setSequenceNumber(request.sequenceNumber());
        transaction.setRequestId(request.requestId());

        // 3. Set initial status
        transaction.setStatus(TransactionStatus.RECEIVED);
        transaction.setRetryCount(0);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUpdatedAt(LocalDateTime.now());

        // 4. Persist transaction
        return transactionRepository.save(transaction);
    }
}
