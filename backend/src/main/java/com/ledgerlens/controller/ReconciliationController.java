package com.ledgerlens.controller;

import com.ledgerlens.model.ReconciliationResult;
import com.ledgerlens.model.Transaction;
import com.ledgerlens.service.ReconciliationService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/reconcile")
@CrossOrigin(origins = "http://localhost:3000")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    public ReconciliationController(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    @PostMapping
    public ResponseEntity<?> reconcile(
            @RequestParam("bankFile") MultipartFile bankFile,
            @RequestParam("internalFile") MultipartFile internalFile) {

        if (bankFile.isEmpty() || internalFile.isEmpty()) {
            return ResponseEntity.badRequest().body("Both files are required.");
        }

        try {
            ReconciliationResult result = reconciliationService.reconcile(bankFile, internalFile);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error processing files: " + e.getMessage());
        }
    }

    @GetMapping("/results/{sessionId}")
    public ResponseEntity<?> getResults(@PathVariable String sessionId) {
        try {
            ReconciliationResult result = reconciliationService.getResults(sessionId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching results: " + e.getMessage());
        }
    }

    @GetMapping("/export/{sessionId}")
    public void exportMismatches(@PathVariable String sessionId,
                                  HttpServletResponse response) throws IOException {

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"mismatch_report_" + sessionId.substring(0, 8) + ".csv\"");

        ReconciliationResult result = reconciliationService.getResults(sessionId);

        try (PrintWriter writer = response.getWriter()) {
            writer.println("source,date,description,amount,type,reason");

            List<Transaction> allUnmatched = new ArrayList<>();
            allUnmatched.addAll(result.getUnmatchedBank());
            allUnmatched.addAll(result.getUnmatchedInternal());

            for (Transaction t : allUnmatched) {
                writer.printf("%s,%s,\"%s\",%s,%s,No matching transaction found%n",
                        t.getSource(),
                        t.getDate(),
                        t.getDescription().replace("\"", "\"\""),
                        t.getAmount(),
                        t.getType());
            }
        }
    }
}
