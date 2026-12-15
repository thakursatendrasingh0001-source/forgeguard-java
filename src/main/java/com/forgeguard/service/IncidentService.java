package com.forgeguard.service;

import com.forgeguard.domain.Incident;
import com.forgeguard.domain.PowerSample;
import com.forgeguard.engine.PowerQualityAnalyzer;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class IncidentService {
    private static final int MAX_HISTORY = 500;
    private final PowerQualityAnalyzer analyzer;
    private final ConcurrentLinkedDeque<Incident> history = new ConcurrentLinkedDeque<>();
    public IncidentService(PowerQualityAnalyzer analyzer) { this.analyzer = analyzer; }
    public List<Incident> ingest(PowerSample sample) {
        List<Incident> incidents = analyzer.analyze(sample);
        incidents.forEach(history::addFirst);
        while (history.size() > MAX_HISTORY) history.pollLast();
        return incidents;
    }
    public List<Incident> recent() { return List.copyOf(history); }
}
