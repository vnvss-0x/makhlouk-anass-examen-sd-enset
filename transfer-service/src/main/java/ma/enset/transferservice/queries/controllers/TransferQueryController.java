package ma.enset.transferservice.queries.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.transferservice.coreapi.TransferStatus;
import ma.enset.transferservice.queries.entities.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

import static ma.enset.transferservice.coreapi.TransferApi.*;

@RestController
@RequestMapping("/queries/transfers")
@RequiredArgsConstructor
public class TransferQueryController {
    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<Transfer[]> all(@RequestParam(required = false) String beneficiaryId,
                                             @RequestParam(required = false) TransferStatus status) {
        Object query = beneficiaryId != null ? new GetTransfersByBeneficiaryQuery(beneficiaryId)
                : status != null ? new GetTransfersByStatusQuery(status)
                : new GetAllTransfersQuery();
        return queryGateway.query(query, ResponseTypes.instanceOf(Transfer[].class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class));
    }
}
