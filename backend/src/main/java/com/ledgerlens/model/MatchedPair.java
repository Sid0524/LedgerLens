package com.ledgerlens.model;

public class MatchedPair {

    private Transaction bankTransaction;
    private Transaction internalTransaction;
    private String matchNote;

    public MatchedPair() {}

    public MatchedPair(Transaction bankTransaction, Transaction internalTransaction, String matchNote) {
        this.bankTransaction = bankTransaction;
        this.internalTransaction = internalTransaction;
        this.matchNote = matchNote;
    }

    public Transaction getBankTransaction() { return bankTransaction; }
    public void setBankTransaction(Transaction bankTransaction) { this.bankTransaction = bankTransaction; }

    public Transaction getInternalTransaction() { return internalTransaction; }
    public void setInternalTransaction(Transaction internalTransaction) { this.internalTransaction = internalTransaction; }

    public String getMatchNote() { return matchNote; }
    public void setMatchNote(String matchNote) { this.matchNote = matchNote; }
}
