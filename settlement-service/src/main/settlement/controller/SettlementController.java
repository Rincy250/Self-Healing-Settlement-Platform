package in.codekerdos.settlement.controller;

import in.codekerdos.settlement.dto.CreateSettlementRequest;
import in.codekerdos.settlement.dto.SettlementResponse;
import in.codekerdos.settlement.entity.Settlement;
import in.codekerdos.settlement.service.SettlementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public read/write API. GET /settlements/{id} is also one of the "tools"
 * AI Ops calls (getSettlementById) via WebClient during root-cause diagnosis.
 */
@RestController
@RequestMapping("/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping
    public ResponseEntity<SettlementResponse> create(@Valid @RequestBody CreateSettlementRequest request) {
        Settlement settlement = settlementService.createSettlement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(SettlementResponse.from(settlement));
    }

    @GetMapping("/{id}")
    public SettlementResponse getById(@PathVariable Long id) {
        return SettlementResponse.from(settlementService.getById(id));
    }

    @GetMapping
    public List<SettlementResponse> getAll() {
        return settlementService.getAll().stream().map(SettlementResponse::from).toList();
    }
}
