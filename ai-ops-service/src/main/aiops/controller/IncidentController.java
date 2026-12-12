package in.codekerdos.aiops.controller;

import in.codekerdos.aiops.dto.IncidentResponse;
import in.codekerdos.aiops.entity.Incident;
import in.codekerdos.aiops.exception.ResourceNotFoundException;
import in.codekerdos.aiops.repository.IncidentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class IncidentController {

    private final IncidentRepository incidentRepository;

    public IncidentController(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @GetMapping("/incidents")
    public List<IncidentResponse> getAll() {
        return incidentRepository.findAll().stream().map(IncidentResponse::from).toList();
    }

    @GetMapping("/incidents/{id}")
    public IncidentResponse getById(@PathVariable Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + id));
        return IncidentResponse.from(incident);
    }
}
