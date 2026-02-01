package io.github.vishalmysore.fraud;

import com.t4a.detect.FeedbackLoop;
import com.t4a.detect.HumanInLoop;
import com.t4a.predict.PredictionLoader;
import com.t4a.processor.AIProcessingException;
import com.t4a.processor.AIProcessor;
import io.github.vishalmysore.fraud.callback.FraudMonitoringCallback;
import lombok.extern.java.Log;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;

/**
 * Fraud Detection System Example Runner.
 * Demonstrates all patterns: simple actions, callbacks, HITL, and action
 * chaining.
 */
public class FraudDetectionExample {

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

    public static void main(String[] args) {
        System.setProperty("tools4ai.properties.path",
                "io/github/vishalmysore/fraud/tools4ai.properties");

        AIProcessor processor = PredictionLoader.getInstance().createOrGetAIProcessor();
        log.info("╔═══════════════════════════════════════════════════════════════╗");
        log.info("║     Fraud Detection System - Powered by tools4ai             ║");
        log.info("╚═══════════════════════════════════════════════════════════════╝\n");

        try {
            // SCENARIO 1: Simple transaction analysis
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("SCENARIO 1: Simple Transaction Analysis");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            String result = (String) processor.processSingleAction(
                    "Analyze transaction of $25000 from Oakhaven at 2am");
            log.info("Result: " + result + "\n");

            // SCENARIO 2: Full investigation with callback monitoring
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("SCENARIO 2: Full Investigation with Real-Time Monitoring");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            FraudMonitoringCallback callback = new FraudMonitoringCallback();
            AtomicReference<Object> context = new AtomicReference<>();
            context.set("Investigation-" + System.currentTimeMillis());
            callback.setContext(context);

            String investigation = (String) processor.processSingleAction(
                    "Investigate suspicious transaction $50000 from Shadowreach for new account opened 5 days ago",
                    callback);

            log.info(investigation);
            callback.printAuditTrail();

            // SCENARIO 3: Account freeze with Human-in-the-Loop
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("SCENARIO 3: Account Freeze with Human Approval (HITL)");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            FraudMonitoringCallback freezeCallback = new FraudMonitoringCallback();
            AtomicReference<Object> freezeContext = new AtomicReference<>();
            freezeContext.set("Account-Freeze-Operation");
            freezeCallback.setContext(freezeContext);

            String freezeResult = (String) processor.processSingleAction(
                    "Freeze account ACC-12345 due to fraudulent wire transfer from Veridiania",
                    new HumanInLoop() {
                        @Override
                        public FeedbackLoop allow(String promptText, String methodName,
                                Map<String, Object> params) {
                            log.warning("\n╔═══════════════════════════════════════════════════════════════╗");
                            log.warning("║  🚨 HUMAN APPROVAL REQUIRED 🚨                                ║");
                            log.warning("╚═══════════════════════════════════════════════════════════════╝");
                            log.warning("Method to Execute: " + methodName);
                            log.warning("User Query: " + promptText);
                            log.warning("Parameters: " + params);
                            log.warning("\n⏸️  System paused - Awaiting fraud analyst approval...\n");

                            // In production, this would:
                            // 1. Pause execution
                            // 2. Send alert to fraud analyst dashboard
                            // 3. Wait for approval via API/UI
                            // 4. Return approval decision

                            // Simulate approval decision
                            try {
                                Thread.sleep(1000); // Simulate human review time
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }

                            return new FeedbackLoop() {
                                @Override
                                public boolean isAIResponseValid() {
                                    log.info("✓ Fraud Analyst APPROVED account freeze operation\n");
                                    return true; // true = approve, false = reject
                                }
                            };
                        }

                        @Override
                        public FeedbackLoop allow(String promptText, String methodName, String params) {
                            return allow(promptText, methodName, Map.of("params", params));
                        }
                    },
                    freezeCallback);

            log.info(freezeResult);
            freezeCallback.printAuditTrail();

            // SCENARIO 4: Risk assessment
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("SCENARIO 4: Fraud Risk Assessment");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

            Object riskResult = processor.processSingleAction(
                    "Calculate fraud risk for customer CUST-789 with $15000 transaction from Frostholm, " +
                            "account opened 2 weeks ago, average monthly spending is $3000");
            log.info("Risk Assessment: " + riskResult + "\n");

            log.info("╔═══════════════════════════════════════════════════════════════╗");
            log.info("║     All Scenarios Completed Successfully                     ║");
            log.info("╚═══════════════════════════════════════════════════════════════╝");

        } catch (AIProcessingException e) {
            log.severe("❌ Error in fraud detection: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
