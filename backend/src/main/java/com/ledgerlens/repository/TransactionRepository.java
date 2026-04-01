package com.ledgerlens.repository;

import com.ledgerlens.model.Transaction;
import com.ledgerlens.model.TransactionSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findBySessionId(String sessionId);

    List<Transaction> findBySessionIdAndSource(String sessionId, TransactionSource source);
}
