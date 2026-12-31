package com.assessment.transaction.input;


import com.assessment.transaction.dto.TransactionRequest;
import com.assessment.transaction.exception.TransactionInputException;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.type.TypeReference;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
public class JsonFileTransactionInputSource implements TransactionInputSource {

    private final ObjectMapper objectMapper;

    public JsonFileTransactionInputSource(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public List<TransactionRequest> readTransactions() {

        try {
            return objectMapper.readValue(
                    new File("input/transactions.json"),
                    new TypeReference<List<TransactionRequest>>() {}
            );
        } catch (JacksonException exception) {
            throw new TransactionInputException(
                    "Failed to read transaction input file: "
                            + exception.getMessage(),
                    exception
            );
        }

    }
}