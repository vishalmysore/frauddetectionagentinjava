package io.github.vishalmysore.fraud.actions;

import com.t4a.annotations.Action;
import com.t4a.annotations.Agent;
import com.t4a.api.ActionRisk;
import com.t4a.detect.ActionCallback;
import com.t4a.detect.ActionState;
import com.t4a.processor.ActionCallbackAware;
import java.util.logging.Logger;

/**
 * Account management actions with real-time status callbacks.
 * Pattern: ActionCallbackAware for long-running operations (like
 * DatabaseProcessingAction).
 */
@Agent(groupName = "Account Management", groupDescription = "Manages account security actions")
public class AccountManagementAction implements ActionCallbackAware {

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

    @Action(description = "Freeze account due to fraud", riskLevel = ActionRisk.HIGH)
    public String freezeAccount(String accountId, String reason) {
        ActionCallback callback = getCallback();

        log.info("Initiating account freeze for: " + accountId);
        callback.sendtStatus("Validating account: " + accountId, ActionState.SUBMITTED);

        try {
            // Simulate multi-step process with status updates
            Thread.sleep(500);
            callback.sendtStatus("Checking active transactions...", ActionState.WORKING);

            Thread.sleep(500);
            callback.sendtStatus("Notifying fraud department...", ActionState.WORKING);

            Thread.sleep(500);
            callback.sendtStatus("Updating account status to FROZEN", ActionState.WORKING);

            Thread.sleep(500);
            callback.sendtStatus("Sending customer notification...", ActionState.WORKING);

            Thread.sleep(500);
            callback.sendtStatus("Account freeze completed", ActionState.COMPLETED);

            String result = String.format(
                    "✓ Account %s FROZEN\n  Reason: %s\n  Customer notified via email/SMS",
                    accountId, reason);
            log.info(result);
            return result;

        } catch (InterruptedException e) {
            callback.sendtStatus("Error freezing account", ActionState.FAILED);
            Thread.currentThread().interrupt();
            return "❌ FAILED to freeze account: " + e.getMessage();
        }
    }

    @Action(description = "Unfreeze account after verification")
    public String unfreezeAccount(String accountId, String verifiedBy) {
        log.info(String.format("Unfreezing account %s verified by %s", accountId, verifiedBy));
        return String.format("✓ Account %s UNFROZEN by %s", accountId, verifiedBy);
    }

    @Action(description = "Send fraud alert to customer")
    public Boolean sendFraudAlert(String accountId, String message) {
        log.info("Sending fraud alert for account: " + accountId);
        log.info("Alert message: " + message);
        // Simulate SMS/Email notification
        return true;
    }
}
