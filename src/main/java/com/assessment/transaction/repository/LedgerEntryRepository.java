package com.assessment.transaction.repository;

import com.assessment.transaction.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, Long> {

    boolean existsByTransactionId(String transactionId);
}
