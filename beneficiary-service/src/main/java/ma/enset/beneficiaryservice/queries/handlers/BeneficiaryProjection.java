package ma.enset.beneficiaryservice.queries.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import ma.enset.beneficiaryservice.queries.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import static ma.enset.beneficiaryservice.coreapi.BeneficiaryApi.*;

// Collection queries return arrays (queried as instanceOf(X[].class)): Axon's Jackson serializer loses a List's element type.
/** Read model: keeps the H2 table in sync with the event stream and answers queries. */
@Component
@RequiredArgsConstructor
public class BeneficiaryProjection {
    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent e) {
        repository.save(new Beneficiary(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent e) {
        repository.save(new Beneficiary(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent e) {
        repository.deleteById(e.id());
    }

    @QueryHandler
    public Beneficiary[] handle(GetAllBeneficiariesQuery q) { return repository.findAll().toArray(Beneficiary[]::new); }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery q) { return repository.findById(q.id()).orElse(null); }

    @QueryHandler
    public Beneficiary[] handle(SearchBeneficiariesQuery q) {
        return repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(q.keyword(), q.keyword()).toArray(Beneficiary[]::new);
    }
}
