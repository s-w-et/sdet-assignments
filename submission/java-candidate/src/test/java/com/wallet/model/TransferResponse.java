package com.wallet.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Mirrors the service's transfer response payload.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransferResponse {

    @JsonProperty("transferId")
    private String transferId;
    @JsonProperty("sourceWalletId")
    private String sourceWalletId;
    @JsonProperty("destinationWalletId")
    private String destinationWalletId;
    @JsonProperty("amount")
    private BigDecimal amount;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("reference")
    private String reference;
    @JsonProperty("status")
    private String status;
    @JsonProperty("failureReason")
    private String failureReason;
    @JsonProperty("createdAt")
    private Instant createdAt;
}
