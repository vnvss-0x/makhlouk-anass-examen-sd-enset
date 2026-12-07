package ma.enset.beneficiaryservice.queries.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;
import ma.enset.beneficiaryservice.coreapi.PersonType;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Beneficiary {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;
}
