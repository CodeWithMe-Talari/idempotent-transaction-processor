package com.assessment.transaction.dto;

import java.util.List;

public record TransactionImportResult(
        int importedCount,
        int rejectedCount,
        List<String> errors
) {}
