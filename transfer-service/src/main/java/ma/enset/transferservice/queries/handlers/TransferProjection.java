package ma.enset.transferservice.queries.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.transferservice.queries.entities.Transfer;
import ma.enset.transferservice.queries.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import static ma.enset.transferservice.coreapi.TransferApi.*;

// Collection queries return arrays (queried as instanceOf(X[].class)): Axon's Jackson serializer loses a List's element type.
/** Read model: keeps the H2 table in sync with the event stream and answers queries. */
@Component
@RequiredArgsConstructor
public class TransferProjection {
    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent e) {
        repository.save(new Transfer(e.id(), e.beneficiaryId(), e.sourceRib(), e.amount(), e.description(), e.date(), e.type(), e.status()));
    }

    @EventHandler
    public void on(TransferStatusChangedEvent e) {
        repository.findById(e.id()).ifPresent(t -> { t.setStatus(e.to()); repository.save(t); });
    }

    @QueryHandler
    public Transfer[] handle(GetAllTransfersQuery q) { return repository.findAll().toArray(Transfer[]::new); }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery q) { return repository.findById(q.id()).orElse(null); }

    @QueryHandler
    public Transfer[] handle(GetTransfersByBeneficiaryQuery q) { return repository.findByBeneficiaryId(q.beneficiaryId()).toArray(Transfer[]::new); }

    @QueryHandler
    public Transfer[] handle(GetTransfersByStatusQuery q) { return repository.findByStatus(q.status()).toArray(Transfer[]::new); }
}
