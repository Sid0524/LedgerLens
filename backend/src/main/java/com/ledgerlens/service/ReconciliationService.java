package com.ledgerlens.service;

import com.ledgerlens.model.*;
import com.ledgerlens.repository.TransactionRepository;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ReconciliationService {

    private static final int DATE_TOLERANCE_DAYS = 2;

    private final TransactionRepository transactionRepository;
    private final CsvParserService csvParserService;

    public ReconciliationService(TransactionRepository transactionRepository,
                                 CsvParserService csvParserService) {
        this.transactionRepository = transactionRepository;
        this.csvParserService = csvParserService;
    }

    public ReconciliationResult reconcile(MultipartFile bankFile, MultipartFile internalFile)
            throws IOException, CsvException {

        String sessionId = UUID.randomUUID().toString();

        List<Transaction> bankTransactions = csvParserService.parse(bankFile, TransactionSource.BANK, sessionId);
        List<Transaction> internalTransactions = csvParserService.parse(internalFile, TransactionSource.INTERNAL, sessionId);

        transactionRepository.saveAll(bankTransactions);
        transactionRepository.saveAll(internalTransactions);

        return performReconciliation(sessionId, bankTransactions, internalTransactions);
    }

    public ReconciliationResult getResults(String sessionId) {
        List<Transaction> bankTransactions = transactionRepository
                .findBySessionIdAndSource(sessionId, TransactionSource.BANK);
        List<Transaction> internalTransactions = transactionRepository
                .findBySessionIdAndSource(sessionId, TransactionSource.INTERNAL);

        return performReconciliation(sessionId, bankTransactions, internalTransactions);
    }

    private ReconciliationResult performReconciliation(String sessionId,
                                                        List<Transaction> bankList,
                                                        List<Transaction> internalList) {

        List<MatchedPair> matched = new ArrayList<>();
        Set<Long> matchedInternalIds = new HashSet<>();

        List<Transaction> mutableInternal = new ArrayList<>(internalList);

        for (Transaction bank : bankList) {
            Transaction bestMatch = null;
            long bestDayDiff = Long.MAX_VALUE;

            for (Transaction internal : mutableInternal) {
                if (matchedInternalIds.contains(internal.getId())) continue;

                if (bank.getAmount().compareTo(internal.getAmount()) != 0) continue;

                long dayDiff = Math.abs(ChronoUnit.DAYS.between(bank.getDate(), internal.getDate()));
                if (dayDiff <= DATE_TOLERANCE_DAYS && dayDiff < bestDayDiff) {
                    bestMatch = internal;
                    bestDayDiff = dayDiff;
                }
            }

            if (bestMatch != null) {
                String note = bestDayDiff == 0
                        ? "Exact date match"
                        : "Date matched within " + bestDayDiff + " day(s)";
                matched.add(new MatchedPair(bank, bestMatch, note));
                matchedInternalIds.add(bestMatch.getId());
            }
        }

        List<Transaction> unmatchedBank = bankList.stream()
                .filter(b -> matched.stream().noneMatch(p -> p.getBankTransaction().getId() != null
                        && p.getBankTransaction().getId().equals(b.getId())))
                .toList();

        List<Transaction> unmatchedInternal = internalList.stream()
                .filter(i -> !matchedInternalIds.contains(i.getId()))
                .toList();

        int bankCount = bankList.size();
        int internalCount = internalList.size();
        int matchedCount = matched.size();
        int maxCount = Math.max(bankCount, internalCount);
        double healthScore = maxCount > 0 ? Math.round((double) matchedCount / maxCount * 10000.0) / 100.0 : 0.0;

        ReconciliationResult result = new ReconciliationResult();
        result.setSessionId(sessionId);
        result.setHealthScore(healthScore);
        result.setTotalBank(bankCount);
        result.setTotalInternal(internalCount);
        result.setTotalMatched(matchedCount);
        result.setMatchedTransactions(matched);
        result.setUnmatchedBank(unmatchedBank);
        result.setUnmatchedInternal(unmatchedInternal);

        return result;
    }
}
