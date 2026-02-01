package io.github.vishalmysore.fraud.actions;

import com.t4a.annotations.Action;
import com.t4a.annotations.Agent;
import io.github.vishalmysore.fraud.domain.CustomerProfile;
import io.github.vishalmysore.fraud.domain.FraudRules;
import io.github.vishalmysore.fraud.domain.Transaction;
import io.github.vishalmysore.fraud.utils.RuleLoader;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Simple action class for analyzing individual transactions.
 * Pattern: Basic @Action methods similar to SimpleAction from agenticjava.
 */
@Agent(groupName = "Transaction Analysis", groupDescription = "Analyzes financial transactions for fraud patterns")
public class TransactionAnalysisAction {

    private static final SimpleLogger log = new SimpleLogger();

    private static class SimpleLogger {
        public void info(String msg) {
            System.out.println(msg);
        }

        public void warning(String msg) {
            System.err.println(msg);
        }

        public void severe(String msg) {
            System.err.println(msg);
        }
    }

    @Action(description = "Analyze a single transaction for fraud indicators")
    public String analyzeTransaction(Transaction transaction) {
        log.info("Analyzing transaction: " + transaction.getTransactionId());

        List<String> indicators = new ArrayList<>();
        FraudRules rules = RuleLoader.getRules();

        // Pattern 1: High amount
        if (transaction.getAmount() > rules.getHighAmountThreshold()) {
            indicators.add("HIGH_AMOUNT");
        }

        // Pattern 2: Unusual location
        if (transaction.getLocation() != null && isUnusualLocation(transaction.getLocation())) {
            indicators.add("UNUSUAL_LOCATION");
        }

        // Pattern 3: Odd timing
        if (transaction.getTimestamp() != null && isOddHourTransaction(transaction.getTimestamp())) {
            indicators.add("ODD_TIMING");
        }

        if (indicators.isEmpty()) {
            return "Transaction appears normal";
        } else {
            return "⚠️ FRAUD INDICATORS DETECTED: " + String.join(", ", indicators);
        }
    }

    @Action(description = "Check if transaction location matches customer profile")
    public Boolean verifyLocation(String transactionLocation, CustomerProfile profile) {
        if (profile.getTypicalLocations() == null || transactionLocation == null) {
            return false;
        }
        return profile.getTypicalLocations().stream()
                .anyMatch(loc -> loc.equalsIgnoreCase(transactionLocation));
    }

    private boolean isUnusualLocation(String location) {
        String loc = location.toLowerCase();
        FraudRules rules = RuleLoader.getRules();
        if (rules.getHighRiskLocations() == null)
            return false;
        return rules.getHighRiskLocations().stream()
                .anyMatch(unusual -> loc.contains(unusual.toLowerCase()));
    }

    private boolean isOddHourTransaction(String timestampStr) {
        if (timestampStr == null)
            return false;
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date timestamp = sdf.parse(timestampStr);
            Calendar cal = Calendar.getInstance();
            cal.setTime(timestamp);
            int hour = cal.get(Calendar.HOUR_OF_DAY);
            FraudRules rules = RuleLoader.getRules();
            // Check if hour is between nightStartHour and nightEndHour
            // e.g. 23 to 6 means hour >= 23 OR hour < 6
            if (rules.getNightStartHour() > rules.getNightEndHour()) {
                return hour >= rules.getNightStartHour() || hour < rules.getNightEndHour();
            } else {
                return hour >= rules.getNightStartHour() && hour < rules.getNightEndHour();
            }
        } catch (java.text.ParseException e) {
            log.warning("Could not parse timestamp: " + timestampStr);
            return false;
        }
    }
}
