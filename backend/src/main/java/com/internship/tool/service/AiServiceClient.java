package com.internship.tool.service;

import com.internship.tool.entity.RegulatoryFine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import static java.util.Map.entry;

@Service
public class AiServiceClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public AiServiceClient(RestTemplate restTemplate, @Value("${app.ai.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public Map<String, Object> describe(RegulatoryFine fine) {
        return post("/describe", payload(fine));
    }

    public Map<String, Object> recommend(RegulatoryFine fine) {
        return post("/recommend", payload(fine));
    }

    public Map<String, Object> report(RegulatoryFine fine) {
        return post("/generate-report", payload(fine));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> post(String path, Map<String, Object> payload) {
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(baseUrl + path, payload, Map.class);
            return response.getBody();
        } catch (Exception ex) {
            return null;
        }
    }

    private Map<String, Object> payload(RegulatoryFine fine) {
        return Map.ofEntries(
            entry("company_name", fine.getCompanyName()),
            entry("regulation", fine.getRegulation()),
            entry("jurisdiction", fine.getJurisdiction()),
            entry("violation_type", fine.getViolationType()),
            entry("severity", fine.getSeverity()),
            entry("annual_revenue", fine.getAnnualRevenue()),
            entry("affected_records", fine.getAffectedRecords()),
            entry("repeat_offense", fine.getRepeatOffense()),
            entry("cooperation_level", fine.getCooperationLevel()),
            entry("risk_score", fine.getRiskScore()),
            entry("estimated_fine_min", fine.getEstimatedFineMin()),
            entry("estimated_fine_max", fine.getEstimatedFineMax())
        );
    }
}
