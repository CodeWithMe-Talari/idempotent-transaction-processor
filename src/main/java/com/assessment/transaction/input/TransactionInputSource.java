package com.assessment.transaction.input;

import com.assessment.transaction.dto.TransactionRequest;

import java.util.List;

public interface TransactionInputSource {

    List<TransactionRequest> readTransactions();
}