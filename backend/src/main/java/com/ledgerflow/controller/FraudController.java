package com.ledgerflow.controller;

import com.ledgerflow.dto.FraudAlertResponse;
import com.ledgerflow.exception.ResourceNotFoundException;
import com.ledgerflow.model.FraudAlert;
import com.ledgerflow.repository.FraudAlertRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/fraud")
public class FraudController {

    private final FraudAlertRepository fraudAlertRepository;

    public FraudController(FraudAlertRepository fraudAlertRepository) {
        this.fraudAlertRepository = fraudAlertRepository;
    }

    @GetMapping("/alerts")
    public List<FraudAlertResponse> listAlerts(@RequestParam(required = false) FraudAlert.Status status) {
        List<FraudAlert> alerts = status == null
                ? fraudAlertRepository.findAllByOrderByCreatedAtDesc()
                : fraudAlertRepository.findByStatusOrderByCreatedAtDesc(status);
        return alerts.stream().map(FraudAlertResponse::from).toList();
    }

    @PatchMapping("/alerts/{id}")
    public FraudAlertResponse updateAlertStatus(@PathVariable UUID id,
                                                @RequestParam FraudAlert.Status status) {
        FraudAlert alert = fraudAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fraud alert not found: " + id));
        alert.setStatus(status);
        return FraudAlertResponse.from(fraudAlertRepository.save(alert));
    }

    /** Small summary used by the dashboard. Kept here to avoid a fourth controller. */
    @GetMapping("/alerts/summary")
    public Map<String, Long> summary() {
        return Map.of(
                "open", (long) fraudAlertRepository.findByStatusOrderByCreatedAtDesc(FraudAlert.Status.OPEN).size(),
                "total", fraudAlertRepository.count());
    }
}
