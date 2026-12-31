package com.assessment.transaction.repository;

import com.assessment.transaction.entity.TransactionEntity;
import com.assessment.transaction.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity , Long> {

    boolean existsByTransactionId(String transactionId);

    Optional<TransactionEntity> findByTransactionId(String transactionId);

    List<TransactionEntity> findByStatus(TransactionStatus status);

    List<TransactionEntity> findByStatusIn(
            List<TransactionStatus> statuses
    );

    long countByStatus(TransactionStatus status);
}
