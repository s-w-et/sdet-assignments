package com.wallet.assertions;

import com.wallet.db.WalletRepository;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Business-level assertions — checks that money moved correctly (or didn't move at all).
 * Answers: "did the transfer do what it was supposed to financially?"
 */
public class BusinessAssertions {

    private final WalletRepository wallets;

    public BusinessAssertions(WalletRepository wallets) {
        this.wallets = wallets;
    }

    /** Checks source was debited, dest was credited, and total money is conserved. */
    public BusinessAssertions verifySuccessfulTransfer(String sourceId, String destId,
                                                        BigDecimal transferAmount,
                                                        BigDecimal sourceBalanceBefore,
                                                        BigDecimal destBalanceBefore) {
        BigDecimal sourceNow = wallets.getBalance(sourceId);
        BigDecimal destNow   = wallets.getBalance(destId);

        assertThat(sourceNow)
                .as("Source wallet [%s] should be debited by %s", sourceId, transferAmount)
                .isEqualByComparingTo(sourceBalanceBefore.subtract(transferAmount));

        assertThat(destNow)
                .as("Destination wallet [%s] should be credited by %s", destId, transferAmount)
                .isEqualByComparingTo(destBalanceBefore.add(transferAmount));

        // conservation of funds — money must not appear from nowhere or vanish
        assertThat(sourceNow.add(destNow))
                .as("Total balance across source and destination must be conserved")
                .isEqualByComparingTo(sourceBalanceBefore.add(destBalanceBefore));

        return this;
    }

    /** Asserts that a failed transfer left both wallets completely untouched. */
    public BusinessAssertions verifyNoBalanceMutation(String sourceId, String destId,
                                                       BigDecimal sourceBalanceBefore,
                                                       BigDecimal destBalanceBefore) {
        assertThat(wallets.getBalance(sourceId))
                .as("Source wallet [%s] balance must be unchanged after rejection", sourceId)
                .isEqualByComparingTo(sourceBalanceBefore);

        assertThat(wallets.getBalance(destId))
                .as("Destination wallet [%s] balance must be unchanged after rejection", destId)
                .isEqualByComparingTo(destBalanceBefore);

        return this;
    }

    /** Asserts the wallet never went negative and never exceeded its starting balance. */
    public BusinessAssertions verifyNoOverdraft(String sourceId, BigDecimal initialBalance) {
        BigDecimal current = wallets.getBalance(sourceId);

        assertThat(current)
                .as("Wallet [%s] must not have a negative balance (overdraft)", sourceId)
                .isGreaterThanOrEqualTo(BigDecimal.ZERO);

        assertThat(current)
                .as("Wallet [%s] balance must not exceed initial balance %s", sourceId, initialBalance)
                .isLessThanOrEqualTo(initialBalance);

        return this;
    }
}
