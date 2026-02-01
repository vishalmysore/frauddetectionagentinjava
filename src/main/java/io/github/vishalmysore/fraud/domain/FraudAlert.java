package io.github.vishalmysore.fraud.domain;

import com.t4a.annotations.Prompt;
import lombok.*;

import java.util.List;

/**
 * Fraud alert containing risk assessment results.
 * Combines transaction data, customer profile, and computed risk indicators.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FraudAlert {
    private String alertId;
    private Transaction suspiciousTransaction;
    private CustomerProfile customer;

    @Prompt(describe = "HIGH, MEDIUM, LOW")
    private String riskLevel;

    @Prompt(describe = "list of fraud indicators found")
    private List<String> fraudIndicators;

    private double riskScore; // 0-100

    @Prompt(describe = "time of alert, format yyyy-MM-dd HH:mm:ss")
    private String alertTime;

    private String recommendedAction; // BLOCK, REVIEW, ALLOW
}
