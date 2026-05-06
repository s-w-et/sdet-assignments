package com.wallet.utils;

/**
 * Sentinel IDs that activate specific WireMock stubs defined in
 * src/test/resources/wiremock/mappings/.
 *
 * How it works:
 *   Each JSON mapping file uses a body pattern, URL pattern, or header matcher
 *   keyed on one of these constants.  Tests just plug the right constant into
 *   their request and the correct stub fires automatically — no Java stub
 *   registration needed.
 *
 * Example:
 *   TransferRequest req = new TransferRequestBuilder()
 *       .from(WireMockStubConstants.SOURCE_INSUFFICIENT_BALANCE)
 *       ...
 *       .build();
 *   // → WireMock returns 422 because the mapping file matches on that wallet ID
 */
public final class WireMockStubConstants {

    private WireMockStubConstants() {}

    // ── POST /transfers — triggered by source_wallet_id ──────────────────────

    /** Use as sourceWalletId to get a 422 Insufficient Balance response. */
    public static final String SOURCE_INSUFFICIENT_BALANCE = "insufficient-balance";

    /** Use as sourceWalletId to get a 500 Internal Server Error response. */
    public static final String SOURCE_ERROR = "error-wallet";

    /** Use as sourceWalletId to get a 201 but with a 5-second delay (timeout tests). */
    public static final String SOURCE_SLOW = "slow-wallet";

    /**
     * Use as both sourceWalletId AND destinationWalletId to get a 400 self-transfer error.
     * Works with {@code aTransfer().from(SELF_WALLET).withSameSourceAndDestination()}.
     */
    public static final String SELF_WALLET = "self-wallet";

    /**
     * Use as sourceWalletId to get a 400 currency-mismatch error
     * (represents a USD wallet being used with a non-USD transfer request).
     */
    public static final String SOURCE_USD_WALLET = "usd-wallet";

    /**
     * Use as sourceWalletId to get a 400 wallet-currency-mismatch error
     * (represents a source wallet whose currency differs from the destination wallet).
     */
    public static final String SOURCE_CROSS_CURRENCY = "cross-currency-source";

    // ── POST /transfers — triggered by Idempotency-Key header ────────────────

    /** Send this as the Idempotency-Key header to get a 409 Conflict response. */
    public static final String IDEMPOTENCY_KEY_DUPLICATE = "duplicate-key";

    // ── GET /transfers/{id} ──────────────────────────────────────────────────

    /** Use as transferId to get a 404 Not Found response. */
    public static final String TRANSFER_NOT_FOUND = "not-found-transfer";

    /** Use as transferId to get a 200 response with status=FAILED. */
    public static final String TRANSFER_FAILED = "failed-transfer";

    // ── GET /wallets/{id} ────────────────────────────────────────────────────

    /** Use as walletId to get a 404 Not Found response. */
    public static final String WALLET_NOT_FOUND = "not-found-wallet";

    /** Use as walletId to get a 200 response with balance=0.00. */
    public static final String WALLET_EMPTY = "empty-wallet";
}
