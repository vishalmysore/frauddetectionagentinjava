package io.github.vishalmysore.fraud.actions;

import com.t4a.annotations.Action;
import com.t4a.annotations.Agent;
import com.t4a.api.ActionRisk;
import com.t4a.annotations.Prompt;
import io.github.vishalmysore.fraud.domain.CustomerProfile;
import io.github.vishalmysore.fraud.domain.FraudAlert;
import io.github.vishalmysore.fraud.domain.Transaction;
import java.util.logging.Logger;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Multi-action fraud detection with risk scoring.
 * Pattern: Multiple @Action methods with HIGH risk annotations.
 */
@Agent(groupName = "Fraud Detection", groupDescription = "Detects and responds to fraudulent transactions", prompt = "Use this for fraud detection but always get human approval before blocking accounts")
public class FraudDetectionAction {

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

    @Action(description = "Calculate fraud risk score for transaction and customer")
    public FraudAlert assessFraudRisk(Transaction transaction, CustomerProfile customer) {
        log.info("Assessing fraud risk for account: " + customer.getCustomerId());

        FraudAlert alert = new FraudAlert();
        alert.setAlertId("ALERT-" + System.currentTimeMillis());
        alert.setSuspiciousTransaction(transaction);
        alert.setCustomer(customer);
        alert.setAlertTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

        List<String> indicators = new ArrayList<>();
        double riskScore = 0.0;

        // Risk Factor 1: Transaction size vs average spending
        // Risk Factor 1: Transaction size vs average spending
        if (transaction.getAmount() > customer.getAverageMonthlySpending() * 2) {
            indicators.add("AMOUNT_EXCEEDS_PATTERN");
            riskScore += 30;
        }

        // Risk Factor 2: Location mismatch
        if (customer.getTypicalLocations() != null && transaction.getLocation() != null) {
            boolean locationMatch = customer.getTypicalLocations().stream()
                    .anyMatch(loc -> transaction.getLocation().toLowerCase().contains(loc.toLowerCase()));
            if (!locationMatch) {
                indicators.add("LOCATION_ANOMALY");
                riskScore += 25;
            }
        }

        // Risk Factor 3: Velocity check (placeholder)
        indicators.add("VELOCITY_CHECK");
        riskScore += 15;

        // Risk Factor 4: Account age
        if (customer.getAccountOpenDate() != null) {
            try {
                Date openDate = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(customer.getAccountOpenDate());
                long accountAgeDays = ChronoUnit.DAYS.between(
                        openDate.toInstant(),
                        new Date().toInstant());
                if (accountAgeDays < 30) {
                    indicators.add("NEW_ACCOUNT");
                    riskScore += 20;
                }
            } catch (java.text.ParseException e) {
                log.warning("Could not parse account open date: " + customer.getAccountOpenDate());
            }
        }

        alert.setFraudIndicators(indicators);
        alert.setRiskScore(riskScore);

        // Determine risk level and action
        if (riskScore > 70) {
            alert.setRiskLevel("HIGH");
            alert.setRecommendedAction("BLOCK");
        } else if (riskScore > 40) {
            alert.setRiskLevel("MEDIUM");
            alert.setRecommendedAction("REVIEW");
        } else {
            alert.setRiskLevel("LOW");
            alert.setRecommendedAction("ALLOW");
        }

        log.info("Risk assessment complete: " + alert.getRiskLevel() + " (" + riskScore + "/100)");
        return alert;
    }


}
