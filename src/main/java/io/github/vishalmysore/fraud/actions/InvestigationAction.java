package io.github.vishalmysore.fraud.actions;

import com.t4a.annotations.Action;
import com.t4a.annotations.Agent;
import com.t4a.detect.ActionCallback;
import com.t4a.detect.ActionState;
import com.t4a.processor.AIProcessingException;
import com.t4a.processor.ActionCallbackAware;
import com.t4a.processor.ProcessorAware;
import io.github.vishalmysore.fraud.domain.CustomerProfile;
import io.github.vishalmysore.fraud.domain.FraudAlert;
import io.github.vishalmysore.fraud.domain.Transaction;
import java.util.logging.Logger;

import java.util.Map;

/**
 * Orchestrates complex fraud investigations with action chaining.
 * Pattern: ProcessorAware + ActionCallbackAware (like FoodPrepareAction).
 */
@Agent(groupName = "Fraud Investigation", groupDescription = "Orchestrates multi-step fraud investigations")
public class InvestigationAction implements ProcessorAware, ActionCallbackAware {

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

    @Action(description = "Run full fraud investigation on suspicious transaction")
    public String investigateFraudCase(Transaction transaction, CustomerProfile customer)
            throws AIProcessingException {

        ActionCallback callback = getCallback();
        StringBuilder report = new StringBuilder();
        report.append("╔═══════════════════════════════════════════════════════════════╗\n");
        report.append("║          FRAUD INVESTIGATION REPORT                           ║\n");
        report.append("╚═══════════════════════════════════════════════════════════════╝\n\n");

        // Step 1: Analyze transaction
        callback.sendtStatus("Step 1: Analyzing transaction patterns...", ActionState.WORKING);
        String analysisResult = (String) getProcessor().processSingleAction(
                String.format("Analyze transaction %s for %s at %s for amount $%.2f",
                        transaction.getTransactionId(),
                        transaction.getMerchant() != null ? transaction.getMerchant() : "unknown merchant",
                        transaction.getLocation() != null ? transaction.getLocation() : "unknown location",
                        transaction.getAmount()));
        report.append("📊 Transaction Analysis:\n");
        report.append("   ").append(analysisResult).append("\n\n");

        // Step 2: Assess risk
        callback.sendtStatus("Step 2: Calculating risk score...", ActionState.WORKING);
        FraudAlert alert = (FraudAlert) getProcessor().processSingleAction(
                String.format("Calculate fraud risk for customer %s transaction $%.2f from %s",
                        customer.getCustomerId(),
                        transaction.getAmount(),
                        transaction.getLocation()));
        report.append("🎯 Risk Assessment:\n");
        report.append("   Risk Score: ").append(alert.getRiskScore()).append("/100\n");
        report.append("   Risk Level: ").append(alert.getRiskLevel()).append("\n");
        report.append("   Indicators: ").append(alert.getFraudIndicators()).append("\n");
        report.append("   Recommendation: ").append(alert.getRecommendedAction()).append("\n\n");

        // Step 3: Get transaction history
        callback.sendtStatus("Step 3: Reviewing transaction history...", ActionState.WORKING);
        Map<String, Object> history = (Map<String, Object>) getProcessor().processSingleAction(
                "Get transaction history for customer with customer id " + customer.getCustomerId() + " last 30 days");
        report.append("📜 Transaction History (30 days):\n");
        report.append("   Total Transactions: ").append(history.get("totalTransactions")).append("\n");
        report.append("   Previous Flags: ").append(history.get("flaggedTransactions")).append("\n\n");

        // Step 4: Final Decision
        report.append("╔═══════════════════════════════════════════════════════════════╗\n");
        report.append("║          FINAL DECISION                                       ║\n");
        report.append("╚═══════════════════════════════════════════════════════════════╝\n");

        if (alert.getRiskScore() > 70) {
            callback.sendtStatus("⚠️ HIGH RISK - Awaiting human approval to freeze account",
                    ActionState.WORKING);
            report.append("🚨 HIGH RISK DETECTED\n");
            report.append("   Recommendation: FREEZE ACCOUNT\n");
            report.append("   Action Required: HUMAN_REVIEW_REQUIRED\n");
        } else if (alert.getRiskScore() > 40) {
            report.append("⚠️ MEDIUM RISK DETECTED\n");
            report.append("   Recommendation: FLAG FOR REVIEW\n");
            report.append("   Action Required: MONITOR\n");
        } else {
            report.append("✓ LOW RISK DETECTED\n");
            report.append("   Recommendation: ALLOW TRANSACTION\n");
            report.append("   Action Required: NONE\n");
        }

        callback.sendtStatus("Investigation complete", ActionState.COMPLETED);

        String finalReport = report.toString();
        log.info("\n" + finalReport);
        return finalReport;
    }
}
