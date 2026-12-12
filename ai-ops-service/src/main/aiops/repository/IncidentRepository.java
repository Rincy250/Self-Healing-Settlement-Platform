package in.codekerdos.aiops.repository;

import in.codekerdos.aiops.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findTop10BySettlementIdOrderByCreatedAtDesc(Long settlementId);
}
