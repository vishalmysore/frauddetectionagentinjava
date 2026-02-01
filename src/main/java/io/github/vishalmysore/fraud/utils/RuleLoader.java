package io.github.vishalmysore.fraud.utils;

import com.t4a.transform.OpenAIPromptTransformer;
import com.t4a.processor.AIProcessingException;
import io.github.vishalmysore.fraud.domain.FraudRules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class RuleLoader {
    private static FraudRules cachedRules;

    public static FraudRules getRules() {
        if (cachedRules == null) {
            cachedRules = loadRules();
        }
        return cachedRules;
    }

    private static FraudRules loadRules() {
        System.out.println("Audit: Attempting to load and transform fraud rules...");
        try {
            String unstructuredRules = new String(
                    Files.readAllBytes(Paths.get("src/main/resources/fruaddetectionrules.txt")));
            OpenAIPromptTransformer transformer = new OpenAIPromptTransformer();
            FraudRules rules = (FraudRules) transformer.transformIntoPojo(unstructuredRules, FraudRules.class);

            if (rules != null && rules.isValid()) {
                System.out.println("Audit: Rules successfully transformed and validated.");
                return rules;
            } else {
                System.err.println("Audit Warning: Transformed rules failed validation or are null. Using defaults.");
                return createDefaultRules();
            }
        } catch (IOException | AIProcessingException e) {
            System.err.println("Audit Error: Failed to load rules due to: " + e.getMessage());
            return createDefaultRules();
        }
    }

    private static FraudRules createDefaultRules() {
        FraudRules defaultRules = new FraudRules();
        defaultRules.setHighAmountThreshold(10000);
        defaultRules.setNightStartHour(23);
        defaultRules.setNightEndHour(6);
        return defaultRules;
    }
}
