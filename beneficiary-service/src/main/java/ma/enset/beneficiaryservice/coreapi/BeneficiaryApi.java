package ma.enset.beneficiaryservice.coreapi;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commands, events and queries of the Beneficiary bounded context. */
public final class BeneficiaryApi {
    private BeneficiaryApi() {}

    public record BeneficiaryRequest(String nom, String prenom, String rib, PersonType type) {}

    // ---- commands ----
    public record CreateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom, String rib, PersonType type) {}
    public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier String id, String nom, String prenom, String rib, PersonType type) {}
    public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier String id) {}

    // ---- events ----
    public record BeneficiaryCreatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}
    public record BeneficiaryUpdatedEvent(String id, String nom, String prenom, String rib, PersonType type) {}
    public record BeneficiaryDeletedEvent(String id) {}

    // ---- queries ----
    public record GetAllBeneficiariesQuery() {}
    public record GetBeneficiaryByIdQuery(String id) {}
    public record SearchBeneficiariesQuery(String keyword) {}
}
