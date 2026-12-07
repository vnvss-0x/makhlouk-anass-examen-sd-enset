package ma.enset.beneficiaryservice;

import ma.enset.beneficiaryservice.commands.aggregates.BeneficiaryAggregate;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static ma.enset.beneficiaryservice.coreapi.BeneficiaryApi.*;
import static ma.enset.beneficiaryservice.coreapi.PersonType.MORALE;
import static ma.enset.beneficiaryservice.coreapi.PersonType.PHYSIQUE;

class BeneficiaryAggregateTest {
    private static final String VALID_RIB = "011780000001234567890187";
    private AggregateTestFixture<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() { fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class); }

    @Test
    void createsBeneficiaryWithValidRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Makhlouk", "Anass", VALID_RIB, PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryCreatedEvent("b1", "Makhlouk", "Anass", VALID_RIB, PHYSIQUE));
    }

    @Test
    void rejectsRibWithWrongKey() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "ENSET", null, "011780000001234567890188", MORALE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsRibWithWrongLength() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", "Makhlouk", "Anass", "12345", PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void rejectsMissingName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand("b1", " ", "Anass", VALID_RIB, PHYSIQUE))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void updatesThenDeletes() {
        fixture.given(new BeneficiaryCreatedEvent("b1", "Makhlouk", "Anass", VALID_RIB, PHYSIQUE))
                .when(new UpdateBeneficiaryCommand("b1", "Makhlouk", "Anass", "230780000009876543210060", PHYSIQUE))
                .expectEvents(new BeneficiaryUpdatedEvent("b1", "Makhlouk", "Anass", "230780000009876543210060", PHYSIQUE));
        fixture.given(new BeneficiaryCreatedEvent("b1", "Makhlouk", "Anass", VALID_RIB, PHYSIQUE))
                .when(new DeleteBeneficiaryCommand("b1"))
                .expectEvents(new BeneficiaryDeletedEvent("b1"));
    }
}
