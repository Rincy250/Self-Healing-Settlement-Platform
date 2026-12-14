package in.codekerdos.reconciliation.controller;

import in.codekerdos.reconciliation.dto.SweepRunResponse;
import in.codekerdos.reconciliation.repository.SweepRunRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** GET /sweep-runs — sweep history, the self-audit log of the @Scheduled reconciliation job. */
@RestController
public class SweepRunController {

    private final SweepRunRepository sweepRunRepository;

    public SweepRunController(SweepRunRepository sweepRunRepository) {
        this.sweepRunRepository = sweepRunRepository;
    }

    @GetMapping("/sweep-runs")
    public List<SweepRunResponse> getHistory(@RequestParam(defaultValue = "20") int limit) {
        return sweepRunRepository.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "id")))
                .stream().map(SweepRunResponse::from).toList();
    }
}
