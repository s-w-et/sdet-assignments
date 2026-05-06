package com.wallet.utils;

import com.wallet.db.TransferRepository;
import com.wallet.db.WalletRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reconciliation utilities for a financial transaction system.
 *
 * Two levels of reconciliation:
 *  1. Simple value comparison (reconcileBalances, reconcileEventCounts, reconcileStatus)
 *     — used when you already have the values from all systems.
 *  2. Wired reconciliation (assertTransferReconciled, assertWalletBalancesReconciled)
 *     — reads directly from DB and asserts consistency.
 *     In a full system this would also read from Kafka/queue, but here we verify
 *     at minimum: DB transfer row + wallet balances + outbox event are all consistent.
 */
public class ReconciliationUtils {

    // -------------------------------------------------------------------------
    //  Simple value-level comparisons (pass values in manually)
    // -------------------------------------------------------------------------

    /**
     * Compares balances across DB, outbox and queue.
     * Returns true only if all three agree exactly.
     */
    public static boolean reconcileBalances(BigDecimal dbBalance, BigDecimal outboxBalance, BigDecimal queueBalance) {
        return dbBalance.compareTo(outboxBalance) == 0 && dbBalance.compareTo(queueBalance) == 0;
    }

    /**
     * Returns true only if DB, outbox and queue all report the same event count.
     */
    public static boolean reconcileEventCounts(int dbEvents, int outboxEvents, int queueEvents) {
        return dbEvents == outboxEvents && dbEvents == queueEvents;
    }

    /**
     * Returns true only if the DB status map and queue status map are identical.
     */
    public static boolean reconcileStatus(Map<String, String> dbStatus, Map<String, String> queueStatus) {
        return dbStatus.equals(queueStatus);
    }

    // -------------------------------------------------------------------------
    //  Wired reconciliation — reads directly from real DB data
    // -------------------------------------------------------------------------

    /**
     * Full transfer reconciliation wired to real DB data.
     *
     * Verifies that after a completed transfer:
     *  - the transfer row exists and is COMPLETED
     *  - source wallet was debited by the correct amount
     *  - destination wallet was credited by the correct amount
     *  - conservation of funds holds (total money unchanged)
     *  - at least one outbox event exists (downstream will be notified)
     *
     * This is the main reconciliation assertion for the financial correctness of a transfer.
     */
    public static void assertTransferReconciled(String transferId,
                                                 TransferRepository transferRepo,
                                                 WalletRepository walletRepo,
                                                 String sourceId,
                                                 String destId,
                                                 BigDecimal expectedSourceBalance,
                                                 BigDecimal expectedDestBalance) {

        // 1. transfer row must exist and be COMPLETED
        Optional<Map<String, Object>> transfer = transferRepo.findById(transferId);
        assertThat(transfer)
                .as("Transfer [%s] must exist in DB for reconciliation", transferId)
                .isPresent();
        assertThat(transfer.get().get("status"))
                .as("Transfer [%s] must be COMPLETED for reconciliation", transferId)
                .isEqualTo("COMPLETED");

        // 2. wallet balances must match expected values
        BigDecimal actualSource = walletRepo.getBalance(sourceId);
        BigDecimal actualDest   = walletRepo.getBalance(destId);

        assertThat(actualSource)
                .as("Source wallet [%s] balance mismatch during reconciliation", sourceId)
                .isEqualByComparingTo(expectedSourceBalance);

        assertThat(actualDest)
                .as("Destination wallet [%s] balance mismatch during reconciliation", destId)
                .isEqualByComparingTo(expectedDestBalance);

        // 3. conservation of funds — total across both wallets must equal sum of expected balances
        assertThat(actualSource.add(actualDest))
                .as("Conservation of funds violated: total balance mismatch during reconciliation")
                .isEqualByComparingTo(expectedSourceBalance.add(expectedDestBalance));

        // 4. outbox event must exist — downstream systems must be notifiable
        List<Map<String, Object>> outbox = transferRepo.findOutboxByTransferId(transferId);
        assertThat(outbox)
                .as("Transfer [%s] must have at least one outbox event for downstream reconciliation", transferId)
                .isNotEmpty();
    }

    /**
     * Wallet balance reconciliation — checks that the actual DB balances match expected values.
     * Use this for a quick balance-only check without needing the transfer id.
     */
    public static void assertWalletBalancesReconciled(WalletRepository walletRepo,
                                                       String sourceId,
                                                       String destId,
                                                       BigDecimal expectedSourceBalance,
                                                       BigDecimal expectedDestBalance) {
        BigDecimal actualSource = walletRepo.getBalance(sourceId);
        BigDecimal actualDest   = walletRepo.getBalance(destId);

        assertThat(actualSource)
                .as("Source wallet [%s] balance reconciliation failed", sourceId)
                .isEqualByComparingTo(expectedSourceBalance);

        assertThat(actualDest)
                .as("Destination wallet [%s] balance reconciliation failed", destId)
                .isEqualByComparingTo(expectedDestBalance);

        // conservation check — total must be preserved
        assertThat(actualSource.add(actualDest))
                .as("Conservation of funds violated during wallet reconciliation")
                .isEqualByComparingTo(expectedSourceBalance.add(expectedDestBalance));
    }
}

