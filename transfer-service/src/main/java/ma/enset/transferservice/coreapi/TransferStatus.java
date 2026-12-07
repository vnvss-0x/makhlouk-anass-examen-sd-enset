package ma.enset.transferservice.coreapi;

import java.util.Map;
import java.util.Set;

public enum TransferStatus {
    PENDING, EXECUTED, REJECTED, CANCELED;

    /** Business rule: only a PENDING transfer can change state; EXECUTED, REJECTED and CANCELED are final. */
    private static final Map<TransferStatus, Set<TransferStatus>> TRANSITIONS = Map.of(
            PENDING, Set.of(EXECUTED, REJECTED, CANCELED),
            EXECUTED, Set.of(),
            REJECTED, Set.of(),
            CANCELED, Set.of());

    public boolean canMoveTo(TransferStatus next) { return TRANSITIONS.get(this).contains(next); }
}
