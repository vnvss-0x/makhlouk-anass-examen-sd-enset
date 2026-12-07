package ma.enset.transferservice.commands.aggregates;

import ma.enset.transferservice.coreapi.TransferStatus;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static ma.enset.transferservice.coreapi.TransferApi.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {
    static final double MIN_AMOUNT = 100;
    /** POC: simulated balance of every source account, in DH. */
    static final double SIMULATED_BALANCE = 50_000;

    @AggregateIdentifier
    private String id;
    private TransferStatus status;

    protected TransferAggregate() {}

    @CommandHandler
    public TransferAggregate(CreateTransferCommand cmd) {
        if (cmd.beneficiaryId() == null || cmd.beneficiaryId().isBlank()) throw new IllegalArgumentException("Le bénéficiaire est obligatoire");
        if (cmd.sourceRib() == null || cmd.sourceRib().isBlank()) throw new IllegalArgumentException("Le RIB du compte débité est obligatoire");
        if (cmd.type() == null) throw new IllegalArgumentException("Le type de virement est obligatoire (NORMAL ou INSTANTANE)");
        if (cmd.amount() <= MIN_AMOUNT) throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");
        if (!balanceCovers(cmd.sourceRib(), cmd.amount()))
            throw new IllegalArgumentException("Solde insuffisant sur le compte " + cmd.sourceRib());
        apply(new TransferCreatedEvent(cmd.id(), cmd.beneficiaryId(), cmd.sourceRib(), cmd.amount(),
                cmd.description(), cmd.date(), cmd.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ChangeTransferStatusCommand cmd) {
        if (cmd.status() == null || !status.canMoveTo(cmd.status()))
            throw new IllegalStateException("Transition interdite : " + status + " -> " + cmd.status());
        apply(new TransferStatusChangedEvent(id, status, cmd.status()));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent e) { id = e.id(); status = e.status(); }

    @EventSourcingHandler
    public void on(TransferStatusChangedEvent e) { status = e.to(); }

    /** Simulates the call to the account service that checks the balance of the source account. */
    private boolean balanceCovers(String sourceRib, double amount) {
        return SIMULATED_BALANCE >= amount;
    }
}
