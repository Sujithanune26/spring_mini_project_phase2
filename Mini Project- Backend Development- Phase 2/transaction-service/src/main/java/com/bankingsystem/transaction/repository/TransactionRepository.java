package com.bankingsystem.transaction.repository;

import com.bankingsystem.transaction.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findBySourceAccount(String accNo);
}
