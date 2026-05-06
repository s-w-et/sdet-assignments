package com.wallet.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Mirrors the GET /wallets/{id} response payload.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WalletResponse {

    @JsonProperty("id")
    private String id;
    @JsonProperty("ownerName")
    private String ownerName;
    @JsonProperty("balance")
    private BigDecimal balance;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("updatedAt")
    private Instant updatedAt;
}
