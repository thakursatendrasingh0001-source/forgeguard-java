package com.forgeguard.api;

import com.forgeguard.domain.Incident;
import com.forgeguard.domain.PowerSample;
import com.forgeguard.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PowerQualityController {
    private final IncidentService service;
    public PowerQualityController(IncidentService service) { this.service = service; }
    @PostMapping("/samples")
    public Map<String, Object> ingest(@Valid @RequestBody PowerSample sample) {
        List<Incident> incidents = service.ingest(sample);
        return Map.of("accepted", true, "incidentCount", incidents.size(), "incidents", incidents);
    }
    @GetMapping("/incidents") public List<Incident> incidents() { return service.recent(); }
    @GetMapping("/summary") public Map<String, Object> summary() {
        List<Incident> all = service.recent();
        long critical = all.stream().filter(i -> i.severity() == Incident.Severity.CRITICAL).count();
        long warning = all.stream().filter(i -> i.severity() == Incident.Severity.WARNING).count();
        return Map.of("totalEvents", all.size(), "criticalEvents", critical, "warningEvents", warning,
                "infoEvents", all.size() - critical - warning);
    }
}
