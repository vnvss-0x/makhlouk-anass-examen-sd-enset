package ma.enset.beneficiaryservice.queries.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

import static ma.enset.beneficiaryservice.coreapi.BeneficiaryApi.*;

@RestController
@RequestMapping("/queries/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryQueryController {
    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<Beneficiary[]> all(@RequestParam(required = false) String keyword) {
        Object query = keyword == null || keyword.isBlank() ? new GetAllBeneficiariesQuery() : new SearchBeneficiariesQuery(keyword);
        return queryGateway.query(query, ResponseTypes.instanceOf(Beneficiary[].class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(Beneficiary.class));
    }
}
