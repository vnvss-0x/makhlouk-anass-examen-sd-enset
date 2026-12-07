package ma.enset.transferservice.queries.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.transferservice.coreapi.TransferStatus;
import ma.enset.transferservice.coreapi.TransferType;

import java.time.LocalDate;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double amount;
    private String description;
    private LocalDate date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
}
