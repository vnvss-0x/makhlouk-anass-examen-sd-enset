package ma.enset.transferservice.queries.repositories;

import ma.enset.transferservice.coreapi.TransferStatus;
import ma.enset.transferservice.queries.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);
    List<Transfer> findByStatus(TransferStatus status);
}
