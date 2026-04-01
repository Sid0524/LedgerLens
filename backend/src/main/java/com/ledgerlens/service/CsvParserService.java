package com.ledgerlens.service;

import com.ledgerlens.model.Transaction;
import com.ledgerlens.model.TransactionSource;
import com.ledgerlens.model.TransactionType;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvParserService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<Transaction> parse(MultipartFile file, TransactionSource source, String sessionId)
            throws IOException, CsvException {

        List<Transaction> transactions = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            List<String[]> rows = reader.readAll();

            // Skip header row
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                if (row.length < 4) continue;

                try {
                    LocalDate date = LocalDate.parse(row[0].trim(), DATE_FORMATTER);
                    String description = row[1].trim();
                    BigDecimal amount = new BigDecimal(row[2].trim());
                    TransactionType type = TransactionType.valueOf(row[3].trim().toUpperCase());

                    transactions.add(new Transaction(date, description, amount, type, source, sessionId));
                } catch (DateTimeParseException | IllegalArgumentException e) {
                    // Skip malformed rows
                }
            }
        }

        return transactions;
    }
}
