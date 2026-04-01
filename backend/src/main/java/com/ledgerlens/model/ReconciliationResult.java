package com.ledgerlens.model;

import java.util.List;

public class ReconciliationResult {

    private String sessionId;
    private double healthScore;
    private int totalBank;
    private int totalInternal;
    private int totalMatched;
    private List<MatchedPair> matchedTransactions;
    private List<Transaction> unmatchedBank;
    private List<Transaction> unmatchedInternal;

    public ReconciliationResult() {}

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public double getHealthScore() { return healthScore; }
    public void setHealthScore(double healthScore) { this.healthScore = healthScore; }

    public int getTotalBank() { return totalBank; }
    public void setTotalBank(int totalBank) { this.totalBank = totalBank; }

    public int getTotalInternal() { return totalInternal; }
    public void setTotalInternal(int totalInternal) { this.totalInternal = totalInternal; }

    public int getTotalMatched() { return totalMatched; }
    public void setTotalMatched(int totalMatched) { this.totalMatched = totalMatched; }

    public List<MatchedPair> getMatchedTransactions() { return matchedTransactions; }
    public void setMatchedTransactions(List<MatchedPair> matchedTransactions) { this.matchedTransactions = matchedTransactions; }

    public List<Transaction> getUnmatchedBank() { return unmatchedBank; }
    public void setUnmatchedBank(List<Transaction> unmatchedBank) { this.unmatchedBank = unmatchedBank; }

    public List<Transaction> getUnmatchedInternal() { return unmatchedInternal; }
    public void setUnmatchedInternal(List<Transaction> unmatchedInternal) { this.unmatchedInternal = unmatchedInternal; }
}
