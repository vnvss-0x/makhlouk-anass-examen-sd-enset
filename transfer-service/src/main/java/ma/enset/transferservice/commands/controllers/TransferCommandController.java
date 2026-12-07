package ma.enset.transferservice.commands.controllers;

import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static ma.enset.transferservice.coreapi.TransferApi.*;

@RestController
@RequestMapping("/commands/transfers")
@RequiredArgsConstructor
public class TransferCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public CompletableFuture<String> create(@RequestBody TransferRequest r) {
        return commandGateway.send(new CreateTransferCommand(UUID.randomUUID().toString(), r.beneficiaryId(), r.sourceRib(),
                r.amount(), r.description(), LocalDate.now(), r.type()));
    }

    /** Changes the state: EXECUTED, REJECTED or CANCELED (only from PENDING). */
    @PutMapping("/{id}/status")
    public CompletableFuture<Void> changeStatus(@PathVariable String id, @RequestBody StatusRequest r) {
        return commandGateway.send(new ChangeTransferStatusCommand(id, r.status()));
    }

    /** Event Sourcing: the aggregate's event stream read from Axon Server. */
    @GetMapping("/{id}/events")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(m -> (Object) m.getPayload()).toList();
    }
}
