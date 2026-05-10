package com.internship.tool.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.internship.tool.dto.FineRequest;
import com.internship.tool.dto.StatsResponse;
import com.internship.tool.entity.RegulatoryFine;
import com.internship.tool.exception.NotFoundException;
import com.internship.tool.repository.RegulatoryFineRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.util.Map;
import java.util.LinkedHashMap;
import static java.util.Map.entry;

@Service
public class FineService {
    private final RegulatoryFineRepository repository;
    private final AuditService auditService;
    private final AiServiceClient aiClient;
    private final InputGuard inputGuard;
    private final ObjectMapper objectMapper;

    public FineService(RegulatoryFineRepository repository, AuditService auditService, AiServiceClient aiClient, InputGuard inputGuard, ObjectMapper objectMapper) {
        this.repository = repository;
        this.auditService = auditService;
        this.aiClient = aiClient;
        this.inputGuard = inputGuard;
        this.objectMapper = objectMapper;
    }

    public Page<RegulatoryFine> list(Pageable pageable) {
        return repository.findByDeletedFalse(pageable);
    }

    public Page<RegulatoryFine> search(String q, String status, Pageable pageable) {
        String cleanQ = blankToNull(q);
        String cleanStatus = blankToNull(status);
        if (cleanQ != null && cleanStatus != null) return repository.searchTextAndStatus(cleanQ, cleanStatus, pageable);
        if (cleanQ != null) return repository.searchText(cleanQ, pageable);
        if (cleanStatus != null) return repository.findByDeletedFalseAndStatus(cleanStatus, pageable);
        return repository.findByDeletedFalse(pageable);
    }

    public RegulatoryFine get(Long id) {
        RegulatoryFine fine = repository.findById(id).orElseThrow(() -> new NotFoundException("Fine record not found"));
        if (fine.getDeleted()) throw new NotFoundException("Fine record not found");
        return fine;
    }

    @Transactional
    public RegulatoryFine create(FineRequest request, Principal principal) {
        inputGuard.validate(request.companyName(), request.regulation(), request.jurisdiction(), request.violationType());
        RegulatoryFine fine = apply(new RegulatoryFine(), request);
        fine.setCreatedBy(principal.getName());
        RegulatoryFine saved = repository.save(fine);
        auditService.record(principal.getName(), "CREATE", "RegulatoryFine", saved.getId(), saved.getCompanyName());
        enrichAsync(saved.getId());
        return saved;
    }

    @Transactional
    public RegulatoryFine update(Long id, FineRequest request, Principal principal) {
        inputGuard.validate(request.companyName(), request.regulation(), request.jurisdiction(), request.violationType());
        RegulatoryFine fine = apply(get(id), request);
        RegulatoryFine saved = repository.save(fine);
        auditService.record(principal.getName(), "UPDATE", "RegulatoryFine", saved.getId(), saved.getCompanyName());
        enrichAsync(saved.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id, Principal principal) {
        RegulatoryFine fine = get(id);
        fine.setDeleted(true);
        repository.save(fine);
        auditService.record(principal.getName(), "DELETE", "RegulatoryFine", id, fine.getCompanyName());
    }

    public StatsResponse stats() {
        var fines = repository.findByDeletedFalse(Pageable.unpaged()).getContent();
        BigDecimal min = fines.stream().map(RegulatoryFine::getEstimatedFineMin).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal max = fines.stream().map(RegulatoryFine::getEstimatedFineMax).reduce(BigDecimal.ZERO, BigDecimal::add);
        double avgRisk = fines.stream().mapToInt(RegulatoryFine::getRiskScore).average().orElse(0);
        return new StatsResponse(
            fines.size(),
            repository.countByDeletedFalseAndStatus("OPEN"),
            repository.countByDeletedFalseAndStatus("UNDER_REVIEW"),
            min,
            max,
            Math.round(avgRisk * 10.0) / 10.0
        );
    }

    public String csv() {
        StringBuilder csv = new StringBuilder("id,company,regulation,jurisdiction,severity,status,risk_score,fine_min,fine_max\n");
        repository.findByDeletedFalse(Pageable.unpaged()).forEach(f -> csv.append(String.format("%d,%s,%s,%s,%s,%s,%d,%s,%s%n",
            f.getId(), cleanCsv(f.getCompanyName()), cleanCsv(f.getRegulation()), cleanCsv(f.getJurisdiction()),
            f.getSeverity(), f.getStatus(), f.getRiskScore(), f.getEstimatedFineMin(), f.getEstimatedFineMax())));
        return csv.toString();
    }

    public Map<String, Object> report(Long id) {
        Map<String, Object> report = aiClient.report(get(id));
        return report == null ? Map.of("is_fallback", true, "summary", "AI report unavailable. Review the record details and mitigation plan manually.") : report;
    }

    public Map<String, Object> analysis(Long id) {
        RegulatoryFine fine = get(id);
        Map<String, Object> description = aiClient.describe(fine);
        Map<String, Object> recommendations = aiClient.recommend(fine);
        Map<String, Object> report = aiClient.report(fine);
        if (description == null) description = fallbackDescription(fine);
        if (recommendations == null) recommendations = fallbackRecommendations();
        if (report == null) report = Map.of("is_fallback", true, "summary", "AI report unavailable. Review the record details and mitigation plan manually.");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("record_id", fine.getId());
        result.put("company_name", fine.getCompanyName());
        result.put("risk_score", fine.getRiskScore());
        result.put("fine_min", fine.getEstimatedFineMin());
        result.put("fine_max", fine.getEstimatedFineMax());
        result.put("description", description);
        result.put("recommendations", recommendations);
        result.put("report", report);
        return result;
    }

    public RegulatoryFine updateCalculatedForSeed(RegulatoryFine fine) {
        calculate(fine);
        return fine;
    }

    @Async
    public void enrichAsync(Long id) {
        repository.findById(id).ifPresent(fine -> {
            try {
                Map<String, Object> description = aiClient.describe(fine);
                Map<String, Object> recommendations = aiClient.recommend(fine);
                if (description != null) fine.setAiDescription(objectMapper.writeValueAsString(description));
                if (recommendations != null) fine.setAiRecommendations(objectMapper.writeValueAsString(recommendations));
                repository.save(fine);
            } catch (Exception ignored) {
            }
        });
    }

    private RegulatoryFine apply(RegulatoryFine fine, FineRequest request) {
        fine.setCompanyName(request.companyName().trim());
        fine.setRegulation(request.regulation().trim());
        fine.setJurisdiction(request.jurisdiction().trim());
        fine.setViolationType(request.violationType().trim());
        fine.setSeverity(request.severity());
        fine.setIncidentDate(request.incidentDate());
        fine.setAnnualRevenue(request.annualRevenue());
        fine.setAffectedRecords(request.affectedRecords());
        fine.setRepeatOffense(Boolean.TRUE.equals(request.repeatOffense()));
        fine.setCooperationLevel(request.cooperationLevel());
        fine.setStatus(request.status());
        calculate(fine);
        return fine;
    }

    private void calculate(RegulatoryFine fine) {
        BigDecimal severityRate = switch (fine.getSeverity()) {
            case "CRITICAL" -> new BigDecimal("0.045");
            case "HIGH" -> new BigDecimal("0.025");
            case "MEDIUM" -> new BigDecimal("0.010");
            default -> new BigDecimal("0.003");
        };
        BigDecimal recordImpact = BigDecimal.valueOf(fine.getAffectedRecords()).multiply(new BigDecimal("8.50"));
        BigDecimal base = fine.getAnnualRevenue().multiply(severityRate).add(recordImpact);
        if (Boolean.TRUE.equals(fine.getRepeatOffense())) base = base.multiply(new BigDecimal("1.35"));
        if ("HIGH".equals(fine.getCooperationLevel())) base = base.multiply(new BigDecimal("0.75"));
        if ("LOW".equals(fine.getCooperationLevel())) base = base.multiply(new BigDecimal("1.20"));
        fine.setEstimatedFineMin(base.multiply(new BigDecimal("0.65")).setScale(2, RoundingMode.HALF_UP));
        fine.setEstimatedFineMax(base.multiply(new BigDecimal("1.35")).setScale(2, RoundingMode.HALF_UP));
        int risk = switch (fine.getSeverity()) {
            case "CRITICAL" -> 82;
            case "HIGH" -> 66;
            case "MEDIUM" -> 44;
            default -> 22;
        };
        if (fine.getRepeatOffense()) risk += 10;
        if ("LOW".equals(fine.getCooperationLevel())) risk += 8;
        fine.setRiskScore(Math.min(100, risk));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private String cleanCsv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private Map<String, Object> fallbackDescription(RegulatoryFine fine) {
        return Map.ofEntries(
            entry("is_fallback", true),
            entry("risk_band", fine.getRiskScore() >= 80 ? "critical" : fine.getRiskScore() >= 60 ? "high" : fine.getRiskScore() >= 35 ? "moderate" : "low"),
            entry("description", fine.getCompanyName() + " has a regulatory exposure requiring compliance review."),
            entry("key_factors", java.util.List.of(fine.getSeverity() + " severity", fine.getAffectedRecords() + " affected records", fine.getRegulation() + " obligation"))
        );
    }

    private Map<String, Object> fallbackRecommendations() {
        return Map.of(
            "is_fallback", true,
            "recommendations", java.util.List.of(
                Map.of("action_type", "containment", "description", "Assign an owner and document containment actions.", "priority", "HIGH"),
                Map.of("action_type", "regulatory_response", "description", "Prepare an impact assessment and response chronology.", "priority", "HIGH"),
                Map.of("action_type", "control_improvement", "description", "Review controls and track remediation milestones.", "priority", "MEDIUM")
            )
        );
    }
}
