package io.github.vishalmysore.fraud.domain;

import lombok.Data;
import java.util.List;

@Data
public class FraudRules {
    private List<String> highRiskLocations;
    private double highAmountThreshold;
    private int nightStartHour;
    private int nightEndHour;

    public boolean isValid() {
        return highAmountThreshold > 0
                && nightStartHour >= 0 && nightStartHour <= 23
                && nightEndHour >= 0 && nightEndHour <= 23;
    }
}
