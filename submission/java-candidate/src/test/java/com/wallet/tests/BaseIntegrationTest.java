package com.wallet.tests;

import com.wallet.assertions.ApiAssertions;
import com.wallet.assertions.BusinessAssertions;
import com.wallet.assertions.DatabaseAssertions;
import com.wallet.builders.WalletBuilder;
import com.wallet.client.TransferClient;
import com.wallet.client.WalletClient;
import com.wallet.db.DbClient;
import com.wallet.db.TransferRepository;
import com.wallet.db.WalletRepository;
import com.wallet.fixtures.TestCleanup;
import com.wallet.fixtures.TestDataSeeder;
import com.wallet.model.TransferRequest;
import com.wallet.utils.WireMockUtils;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.util.UUID;

import static com.wallet.assertions.ApiAssertions.assertThatResponse;

/**
 * Base class for all integration tests.
 * Uses TestDataSeeder for wallet setup and TestCleanup for teardown.
 * Assertion helpers live in the assertions/ package — one class per concern.
 */
//@TestInstance(TestInstance.Lifecycle.PER_CLASS)

public abstract class BaseIntegrationTest{

    // -- Infrastructure ----------------------------------
    protected DbClient db;
    protected WalletRepository walletRepo;
    protected TransferRepository transferRepo;
    // -- Clients -----------------------------------------
    protected TransferClient transferClient;
    protected WalletClient walletClient;

    // -- Assertion helpers --------------------------------
    protected DatabaseAssertions dbAssert;
    protected BusinessAssertions businessAssert;

    // -- Fixture helpers (seed + cleanup) ----------------
    protected TestDataSeeder seeder;
    protected TestCleanup cleanup;
    private WireMockUtils wireMock;

//    @BeforeAll
//    void startWireMock() {
//        // port 8089 is arbitrary — just needs to not clash with the real service or Docker
//        wireMock = new WireMockUtils(8089);
//        wireMock.start();
//    }

    @BeforeEach
    void baseSetUp() {
        wireMock = new WireMockUtils(8089);
        wireMock.start();
        db = new DbClient();
        walletRepo = new WalletRepository(db);
        transferRepo = new TransferRepository(db);

        transferClient = new TransferClient();
        walletClient = new WalletClient();

        dbAssert = new DatabaseAssertions(walletRepo, transferRepo);
        businessAssert = new BusinessAssertions(walletRepo);

        seeder = new TestDataSeeder(db);
        cleanup = new TestCleanup(db);
        seeder.seedWallets();
        seeder.resetBalances();
    }

    @AfterEach
    void baseTearDown() {
        cleanup.rollback();
        wireMock.stop();
    }

//    @AfterAll
//    void stopWireMock() {
//        wireMock.stop();
//    }
    // -- Helpers available to subclasses ------------------

    protected static String newIdempotencyKey() {
        return UUID.randomUUID().toString();
    }

    protected ApiAssertions post(TransferRequest req, String key) {
        Response r = transferClient.createTransfer(req, key);
        return assertThatResponse(r);
    }

    protected WalletBuilder walletWithBalance(double balance) {
        return WalletBuilder.aWallet(walletRepo).withBalance(balance);
    }
}
