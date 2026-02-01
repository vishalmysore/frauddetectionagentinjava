package io.github.vishalmysore.fraud.callback;

import com.t4a.detect.ActionCallback;
import com.t4a.detect.ActionState;
import java.util.logging.Logger;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Callback for fraud monitoring with audit trail.
 * Pattern: Same as LongRunningCallback from agenticjava.
 */
public class FraudMonitoringCallback implements ActionCallback {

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

    private AtomicReference<Object> context = null;
    private List<String> statusHistory = new ArrayList<>();

    @Override
    public void setContext(AtomicReference<Object> context) {
        this.context = context;
    }

    @Override
    public AtomicReference<Object> getContext() {
        return context;
    }

    @Override
    public String getType() {
        return "fraud-monitoring-callback";
    }

    @Override
    public void sendtStatus(String status, ActionState state) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String logMessage = String.format("[%s] %s - %s", timestamp, state, status);

        statusHistory.add(logMessage);
        log.warning(logMessage); // Use WARNING level for visibility

        // In production: Write to dashboard, Kafka, Audit logs
    }

    public List<String> getStatusHistory() {
        return new ArrayList<>(statusHistory);
    }

    public void printAuditTrail() {
        log.info("\n=== FRAUD MONITORING AUDIT TRAIL ===");
        statusHistory.forEach(log::info);
        log.info("=== END AUDIT TRAIL ===\n");
    }
}
