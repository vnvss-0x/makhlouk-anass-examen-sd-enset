package ma.enset.transferservice;

import ma.enset.transferservice.commands.aggregates.TransferAggregate;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;

import static ma.enset.transferservice.coreapi.TransferApi.*;
import static ma.enset.transferservice.coreapi.TransferStatus.*;
import static ma.enset.transferservice.coreapi.TransferType.NORMAL;

class TransferAggregateTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);
    private static final String RIB = "011780000001234567890187";
    private AggregateTestFixture<TransferAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(TransferAggregate.class); }

    private static TransferCreatedEvent created() {
        return new TransferCreatedEvent("t1", "b1", RIB, 500, "Loyer", TODAY, NORMAL, PENDING);
    }

    @Test
    void createsPendingTransfer() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, 500, "Loyer", TODAY, NORMAL))
                .expectEvents(created());
    }

    @Test
    void rejectsAmountOf100OrLess() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, 100, "x", TODAY, NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsAmountAboveBalance() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand("t1", "b1", RIB, 50_000.01, "x", TODAY, NORMAL))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("Solde insuffisant sur le compte " + RIB);
    }

    @ParameterizedTest
    @EnumSource(names = {"EXECUTED", "REJECTED", "CANCELED"})
    void pendingCanMoveToAFinalState(ma.enset.transferservice.coreapi.TransferStatus to) {
        fixture.given(created())
                .when(new ChangeTransferStatusCommand("t1", to))
                .expectEvents(new TransferStatusChangedEvent("t1", PENDING, to));
    }

    @ParameterizedTest
    @EnumSource(names = {"EXECUTED", "REJECTED", "CANCELED"})
    void finalStatesCannotChange(ma.enset.transferservice.coreapi.TransferStatus finalState) {
        fixture.given(created(), new TransferStatusChangedEvent("t1", PENDING, finalState))
                .when(new ChangeTransferStatusCommand("t1", PENDING))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void executedTransferCannotBeCanceled() {
        fixture.given(created(), new TransferStatusChangedEvent("t1", PENDING, EXECUTED))
                .when(new ChangeTransferStatusCommand("t1", CANCELED))
                .expectException(IllegalStateException.class);
    }
}
