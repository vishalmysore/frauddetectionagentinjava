package io.github.vishalmysore.fraud.actions;

import com.t4a.annotations.Action;
import com.t4a.annotations.Agent;
import com.t4a.annotations.Prompt;
import lombok.extern.java.Log;

import java.util.Date;
import java.util.Map;

@Log
@Agent(groupName = "Transaction History", groupDescription = "Get Transaction History for customers", prompt = "For getting transaction history of a customer, not for analyzing frauds")
public class TransactionHistory {

    @Action(description = "Get transaction history for customers with customer id")
    public Map<String, Object> getTransactionHistory(String customerId,
                                                     @Prompt(describe = "number of days") int days) {
        log.info("Retrieving transaction history for: " + customerId);

        // Simulate historical data retrieval
        return Map.of(
                "customerId", customerId,
                "daysCovered", 30,
                "totalTransactions", 47,
                "averageAmount", 250.50,
                "flaggedTransactions", 2,
                "lastTransactionDate", new Date().toString());
    }
}
