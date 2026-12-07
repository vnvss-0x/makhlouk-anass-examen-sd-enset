package ma.enset.beneficiaryservice.commands.controllers;

import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static ma.enset.beneficiaryservice.coreapi.BeneficiaryApi.*;

@RestController
@RequestMapping("/commands/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody BeneficiaryRequest r) {
        return commandGateway.send(new CreateBeneficiaryCommand(UUID.randomUUID().toString(), r.nom(), r.prenom(), r.rib(), r.type()));
    }

    @PutMapping("/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody BeneficiaryRequest r) {
        return commandGateway.send(new UpdateBeneficiaryCommand(id, r.nom(), r.prenom(), r.rib(), r.type()));
    }

    @DeleteMapping("/{id}")
    public CompletableFuture<Void> delete(@PathVariable String id) {
        return commandGateway.send(new DeleteBeneficiaryCommand(id));
    }

    /** Event Sourcing: the aggregate's event stream read from Axon Server. */
    @GetMapping("/{id}/events")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(m -> (Object) m.getPayload()).toList();
    }
}
