package com.internship.tool.dto;

import java.math.BigDecimal;

public record StatsResponse(
    long totalCases,
    long openCases,
    long underReviewCases,
    BigDecimal totalExposureMin,
    BigDecimal totalExposureMax,
    double averageRiskScore
) {}

