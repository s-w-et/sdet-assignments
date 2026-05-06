package com.wallet.assertions;

import com.wallet.db.TransferRepository;
import com.wallet.db.WalletRepository;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * DB-level assertions — verifies what actually got persisted.
 * Checks wallet balances, transfer rows, idempotency keys, audit events and outbox events.
 */
public class DatabaseAssertions {

    private final WalletRepository      wallets;
    private final TransferRepository    transfers;

    public DatabaseAssertions(WalletRepository wallets,
                               TransferRepository transfers
                               ) {
        this.wallets     = wallets;
        this.transfers   = transfers;
    }

    // -- Wallet balance ---------------------------------------------------

    public DatabaseAssertions walletBalanceEquals(String walletId, BigDecimal expected) {
        BigDecimal actual = wallets.getBalance(walletId);
        assertThat(actual)
                .as("Wallet [%s] balance: expected %s but was %s", walletId, expected, actual)
                .isEqualByComparingTo(expected);
        return this;
    }

    public DatabaseAssertions walletBalanceDecreasedBy(String walletId, BigDecimal before, BigDecimal amount) {
        return walletBalanceEquals(walletId, before.subtract(amount));
    }

    public DatabaseAssertions walletBalanceIncreasedBy(String walletId, BigDecimal before, BigDecimal amount) {
        return walletBalanceEquals(walletId, before.add(amount));
    }

    public DatabaseAssertions walletBalanceUnchanged(String walletId, BigDecimal before) {
        return walletBalanceEquals(walletId, before);
    }

    // -- Transfer rows ----------------------------------------------------

    public DatabaseAssertions transferExistsWithStatus(String transferId, String status) {
        Optional<Map<String, Object>> row = transfers.findById(transferId);
        assertThat(row).as("Transfer [%s] must exist in DB", transferId).isPresent();
        assertThat(row.get().get("status"))
                .as("Transfer [%s] status", transferId)
                .isEqualTo(status);
        return this;
    }

    public DatabaseAssertions transferDoesNotExist(String transferId) {
        assertThat(transfers.findById(transferId))
                .as("Transfer [%s] should NOT exist in DB", transferId)
                .isEmpty();
        return this;
    }

    public DatabaseAssertions onlyOneTransferExistsForIdempotencyKey(String key) {
        assertThat(transfers.findByIdempotencyKey(key))
                .as("Exactly 1 transfer row must exist for idempotency key [%s]", key)
                .hasSize(1);
        return this;
    }

    public DatabaseAssertions noTransferExistsForIdempotencyKey(String key) {
        assertThat(transfers.findByIdempotencyKey(key))
                .as("No transfer row should exist for idempotency key [%s]", key)
                .isEmpty();
        return this;
    }

    // -- Audit / event / outbox -------------------------------------------

    public DatabaseAssertions transferHasEvent(String transferId, String eventType) {
        List<Map<String, Object>> events = transfers.findEventsByTransferId(transferId);
        boolean found = events.stream().anyMatch(e -> eventType.equals(e.get("event_type")));
        assertThat(found)
                .as("Transfer [%s] should have event [%s]. Found: %s", transferId, eventType, events)
                .isTrue();
        return this;
    }

    public DatabaseAssertions transferHasExactlyOneOutboxEvent(String transferId) {
        assertThat(transfers.findOutboxByTransferId(transferId))
                .as("Transfer [%s] should have exactly 1 outbox event", transferId)
                .hasSize(1);
        return this;
    }

    public DatabaseAssertions outboxEventTypeEquals(String transferId, String eventType) {
        List<Map<String, Object>> outbox = transfers.findOutboxByTransferId(transferId);
        assertThat(outbox).as("No outbox events found for transfer [%s]", transferId).isNotEmpty();
        assertThat(outbox.get(0).get("event_type"))
                .as("Outbox event_type for transfer [%s]", transferId)
                .isEqualTo(eventType);
        return this;
    }

    // -- State machine transition assertions --------------------------------

    /**
     * Verifies that the transfer events appear in the expected order.
     * For a successful transfer: TRANSFER_INITIATED → TRANSFER_COMPLETED
     * For a failed transfer:     TRANSFER_INITIATED → TRANSFER_FAILED
     * This catches cases where a step was skipped or recorded in the wrong order.
     */
    public DatabaseAssertions transferEventsInOrder(String transferId, String... expectedEventTypes) {
        List<Map<String, Object>> events = transfers.findEventsByTransferId(transferId);
        List<String> actualTypes = events.stream()
                .map(e -> (String) e.get("event_type"))
                .collect(Collectors.toList());

        assertThat(actualTypes)
                .as("Transfer [%s] state machine events out of order.\nExpected sequence: %s\nActual: %s",
                        transferId, Arrays.asList(expectedEventTypes), actualTypes)
                .containsSequence(expectedEventTypes);
        return this;
    }

    /**
     * Asserts the transfer ended in the expected terminal state.
     * Useful after both success and failure paths to confirm the state machine stopped correctly.
     */
    public DatabaseAssertions transferFinalStateIs(String transferId, String expectedFinalStatus) {
        Optional<Map<String, Object>> row = transfers.findById(transferId);
        assertThat(row).as("Transfer [%s] must exist in DB", transferId).isPresent();
        assertThat(row.get().get("status"))
                .as("Transfer [%s] final state should be [%s]", transferId, expectedFinalStatus)
                .isEqualTo(expectedFinalStatus);
        return this;
    }

    /**
     * Asserts that TRANSFER_INITIATED was recorded before TRANSFER_COMPLETED.
     * Convenience wrapper for the most common success-path state check.
     */
    public DatabaseAssertions transferFollowsSuccessStateMachine(String transferId) {
        return transferEventsInOrder(transferId, "TRANSFER_INITIATED", "TRANSFER_COMPLETED");
    }

    /**
     * Asserts that TRANSFER_INITIATED was recorded before TRANSFER_FAILED.
     * Convenience wrapper for the most common failure-path state check.
     */
    public DatabaseAssertions transferFollowsFailureStateMachine(String transferId) {
        return transferEventsInOrder(transferId, "TRANSFER_INITIATED", "TRANSFER_FAILED");
    }
}
