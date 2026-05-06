package com.wallet.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Mirrors the POST /transfers request body.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransferRequest {

    // snake_case to match what the API actually expects
    @JsonProperty("source_wallet_id")
    private String sourceWalletId;
    @JsonProperty("destination_wallet_id")
    private String destinationWalletId;
    @JsonProperty("amount")
    private BigDecimal amount;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("reference")
    private String reference;
}
