package io.github.vishalmysore.fraud.domain;

import com.t4a.annotations.Prompt;
import lombok.*;

/**
 * Represents a financial transaction with AI-guided field extraction.
 * Uses @Prompt annotations to guide the AI in extracting transaction details
 * from natural language.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Transaction {
    private String transactionId;
    private String accountId;

    @Prompt(describe = "transaction amount in USD")
    private double amount;

    @Prompt(describe = "merchant or vendor name")
    private String merchant;

    @Prompt(describe = "city or country where transaction occurred")
    private String location;

    @Prompt(describe = "when transaction occurred, format yyyy-MM-dd HH:mm:ss")
    private String timestamp;

    @Prompt(describe = "card, wire transfer, ACH, etc")
    private String transactionType;

    @Prompt(ignore = true)
    private String ipAddress;
}
