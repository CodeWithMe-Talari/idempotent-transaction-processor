package com.assessment.transaction.input;

import com.assessment.transaction.dto.TransactionRequest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileTransactionInputSourceTest {

    @Test
    void shouldReadTransactionsFromJsonFile() {

        JsonFileTransactionInputSource inputSource =
                new JsonFileTransactionInputSource(new ObjectMapper());

        List<TransactionRequest> transactions =
                inputSource.readTransactions();

        assertEquals(2, transactions.size());
        assertEquals("FILE-TXN-001", transactions.get(0).transactionId());
        assertEquals("FILE-TXN-002", transactions.get(1).transactionId());
    }
}