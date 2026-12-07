package ma.enset.beneficiaryservice.commands.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

import static ma.enset.beneficiaryservice.coreapi.BeneficiaryApi.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static org.axonframework.modelling.command.AggregateLifecycle.markDeleted;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String id;

    protected BeneficiaryAggregate() {}

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand cmd) {
        validate(cmd.nom(), cmd.rib(), cmd.type() != null);
        apply(new BeneficiaryCreatedEvent(cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand cmd) {
        validate(cmd.nom(), cmd.rib(), cmd.type() != null);
        apply(new BeneficiaryUpdatedEvent(cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand cmd) {
        apply(new BeneficiaryDeletedEvent(cmd.id()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent e) { this.id = e.id(); }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent e) { markDeleted(); }

    private void validate(String nom, String rib, boolean hasType) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom est obligatoire");
        if (!hasType) throw new IllegalArgumentException("Le type de personne est obligatoire (PHYSIQUE ou MORALE)");
        if (!ribIsValid(rib)) throw new IllegalArgumentException("RIB invalide : " + rib);
    }

    /**
     * Simulates the answer of the external REST service that validates RIBs.
     * Moroccan RIB: 24 digits (bank 3 + city 3 + account 16 + key 2), valid when the 24-digit number mod 97 == 0.
     */
    private boolean ribIsValid(String rib) {
        if (rib == null) return false;
        String digits = rib.replace(" ", "");
        return digits.matches("\\d{24}") && new BigInteger(digits).mod(BigInteger.valueOf(97)).signum() == 0;
    }
}
