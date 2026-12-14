package in.codekerdos.payout.repository;

import in.codekerdos.payout.entity.Payout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PayoutRepository extends JpaRepository<Payout, Long> {
    Optional<Payout> findBySettlementId(Long settlementId);
}
