package in.codekerdos.reconciliation.entity;

import jakarta.persistence.*;

import java.time.Instant;

/** One row per @Scheduled sweep execution — a self-audit log of the reconciliation job itself. */
@Entity
@Table(name = "sweep_runs")
public class SweepRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant startedAt = Instant.now();

    private Instant finishedAt;

    @Column(nullable = false)
    private int settlementsChecked = 0;

    @Column(nullable = false)
    private int driftFound = 0;

    @Column(length = 2000)
    private String details;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public int getSettlementsChecked() { return settlementsChecked; }
    public void setSettlementsChecked(int settlementsChecked) { this.settlementsChecked = settlementsChecked; }
    public int getDriftFound() { return driftFound; }
    public void setDriftFound(int driftFound) { this.driftFound = driftFound; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
