package in.codekerdos.ledger.controller;

import in.codekerdos.ledger.dto.LedgerEntryResponse;
import in.codekerdos.ledger.service.LedgerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** GET /ledger-entries?settlementId= is also the "getLedgerEntries" AI Ops tool. */
@RestController
@RequestMapping("/ledger-entries")
public class LedgerEntryController {

    private final LedgerService ledgerService;

    public LedgerEntryController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    public List<LedgerEntryResponse> getBySettlementId(@RequestParam Long settlementId) {
        return ledgerService.getBySettlementId(settlementId).stream().map(LedgerEntryResponse::from).toList();
    }
}
