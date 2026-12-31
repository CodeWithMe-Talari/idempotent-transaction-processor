package com.assessment.transaction.service;

import com.assessment.transaction.dto.ProcessingSummaryDTO;
import com.assessment.transaction.enums.TransactionStatus;
import com.assessment.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class ProcessingSummaryService {

    private final TransactionRepository transactionRepository;

    public ProcessingSummaryService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public ProcessingSummaryDTO getSummary() {

        long received = transactionRepository.countByStatus(TransactionStatus.RECEIVED);
        long processing = transactionRepository.countByStatus(TransactionStatus.PROCESSING);
        long processed = transactionRepository.countByStatus(TransactionStatus.PROCESSED);
        long pending = transactionRepository.countByStatus(TransactionStatus.PENDING);
        long retryPending = transactionRepository.countByStatus(TransactionStatus.RETRY_PENDING);
        long failed = transactionRepository.countByStatus(TransactionStatus.FAILED);
        long duplicate = transactionRepository.countByStatus(TransactionStatus.DUPLICATE);

        long total = received + processing + processed + pending
                + retryPending + failed + duplicate;

        return new ProcessingSummaryDTO(
                total, received, processing, processed,
                pending, retryPending, failed, duplicate
        );
    }
}
