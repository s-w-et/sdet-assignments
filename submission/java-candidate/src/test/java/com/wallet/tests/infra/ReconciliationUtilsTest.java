package com.wallet.tests.infra;

import com.wallet.utils.ReconciliationUtils;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class ReconciliationUtilsTest {

    @Test
    void reconcileBalances_returnsTrueWhenAllMatch() {
        assertThat(ReconciliationUtils.reconcileBalances(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN)).isTrue();
    }

    @Test
    void reconcileBalances_returnsFalseWhenMismatch() {
        assertThat(ReconciliationUtils.reconcileBalances(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN)).isFalse();
    }

    @Test
    void reconcileEventCounts_returnsTrueWhenAllMatch() {
        assertThat(ReconciliationUtils.reconcileEventCounts(2, 2, 2)).isTrue();
    }

    @Test
    void reconcileEventCounts_returnsFalseWhenMismatch() {
        assertThat(ReconciliationUtils.reconcileEventCounts(2, 1, 2)).isFalse();
    }

    @Test
    void reconcileStatus_returnsTrueWhenEqual() {
        assertThat(ReconciliationUtils.reconcileStatus(Map.of("id", "ok"), Map.of("id", "ok"))).isTrue();
    }

    @Test
    void reconcileStatus_returnsFalseWhenNotEqual() {
        assertThat(ReconciliationUtils.reconcileStatus(Map.of("id", "ok"), Map.of("id", "fail"))).isFalse();
    }
}

