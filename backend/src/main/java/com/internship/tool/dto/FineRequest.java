package com.internship.tool.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FineRequest(
    @NotBlank String companyName,
    @NotBlank String regulation,
    @NotBlank String jurisdiction,
    @NotBlank String violationType,
    @Pattern(regexp = "LOW|MEDIUM|HIGH|CRITICAL") String severity,
    @NotNull LocalDate incidentDate,
    @DecimalMin("1.00") BigDecimal annualRevenue,
    @Min(0) Integer affectedRecords,
    Boolean repeatOffense,
    @Pattern(regexp = "LOW|MODERATE|HIGH") String cooperationLevel,
    @Pattern(regexp = "OPEN|UNDER_REVIEW|MITIGATED|CLOSED") String status
) {}

