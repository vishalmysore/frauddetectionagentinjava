package io.github.vishalmysore.fraud.domain;

import com.t4a.annotations.ListType;
import com.t4a.annotations.Prompt;
import lombok.*;

import java.util.List;

/**
 * Customer profile containing behavioral patterns and account history.
 * Used for risk assessment by comparing transactions against typical behavior.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomerProfile {
    private String customerId;
    private String name;
    private String accountType; // personal, business

    @Prompt(describe = "average monthly transaction volume")
    private double averageMonthlySpending;

    @Prompt(describe = "usual transaction locations")
    @ListType(String.class)
    private List<String> typicalLocations;

    @Prompt(describe = "account open date, format yyyy-MM-dd")
    private String accountOpenDate;

    private boolean isPremiumCustomer;
}
