package in.codekerdos.aiops.entity;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * One row per signal-events message this service diagnosed. summary is the
 * Groq-generated root-cause explanation; action records whether AI Ops
 * auto-remediated (called settlement/payout's /internal/* endpoint itself)
 * or escalated (left it for a human, exposed via GET /incidents/{id}).
 */
@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long settlementId;

    /** The signal-dispatcher/reconciliation incidentId this diagnosis is for, if the signal carried one. */
    private Long sourceIncidentId;

    @Column(nullable = false, length = 32)
    private String signalType;

    @Column(length = 1000)
    private String signalDetails;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IncidentAction action;

    @Column(length = 2000)
    private String summary;

    @Column(length = 500)
    private String remediationResult;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSettlementId() { return settlementId; }
    public void setSettlementId(Long settlementId) { this.settlementId = settlementId; }
    public Long getSourceIncidentId() { return sourceIncidentId; }
    public void setSourceIncidentId(Long sourceIncidentId) { this.sourceIncidentId = sourceIncidentId; }
    public String getSignalType() { return signalType; }
    public void setSignalType(String signalType) { this.signalType = signalType; }
    public String getSignalDetails() { return signalDetails; }
    public void setSignalDetails(String signalDetails) { this.signalDetails = signalDetails; }
    public IncidentAction getAction() { return action; }
    public void setAction(IncidentAction action) { this.action = action; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getRemediationResult() { return remediationResult; }
    public void setRemediationResult(String remediationResult) { this.remediationResult = remediationResult; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
