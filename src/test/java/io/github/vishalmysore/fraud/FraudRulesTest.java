package io.github.vishalmysore.fraud;

import io.github.vishalmysore.fraud.domain.FraudRules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FraudRulesTest {

    @Test
    public void testRuleValidation() {
        FraudRules rules = new FraudRules();
        rules.setHighAmountThreshold(5000);
        rules.setNightStartHour(22);
        rules.setNightEndHour(7);

        assertTrue(rules.isValid(), "Rules should be valid with proper values");
    }

    @Test
    public void testInvalidRuleValidation() {
        FraudRules rules = new FraudRules();
        rules.setHighAmountThreshold(-100); // Invalid amount
        rules.setNightStartHour(25); // Invalid hour

        assertFalse(rules.isValid(), "Rules should be invalid with negative threshold or wrong hours");
    }
}
