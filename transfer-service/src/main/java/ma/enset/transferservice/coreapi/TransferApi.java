package ma.enset.transferservice.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.LocalDate;

/** Commands, events and queries of the Transfer bounded context. */
public final class TransferApi {
    private TransferApi() {}

    public record TransferRequest(String beneficiaryId, String sourceRib, double amount, String description, TransferType type) {}
    public record StatusRequest(TransferStatus status) {}

    // ---- commands ----
    public record CreateTransferCommand(@TargetAggregateIdentifier String id, String beneficiaryId, String sourceRib, double amount,
                                        String description, LocalDate date, TransferType type) {}
    public record ChangeTransferStatusCommand(@TargetAggregateIdentifier String id, TransferStatus status) {}

    // ---- events ----
    public record TransferCreatedEvent(String id, String beneficiaryId, String sourceRib, double amount,
                                       String description, LocalDate date, TransferType type, TransferStatus status) {}
    public record TransferStatusChangedEvent(String id, TransferStatus from, TransferStatus to) {}

    // ---- queries ----
    public record GetAllTransfersQuery() {}
    public record GetTransferByIdQuery(String id) {}
    public record GetTransfersByBeneficiaryQuery(String beneficiaryId) {}
    public record GetTransfersByStatusQuery(TransferStatus status) {}
}
