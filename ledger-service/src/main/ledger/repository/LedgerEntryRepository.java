package in.codekerdos.ledger.repository;

import in.codekerdos.ledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findBySettlementId(Long settlementId);
    Optional<LedgerEntry> findFirstBySettlementId(Long settlementId);
}
