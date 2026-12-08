package com.iiitb.erp.dto;

import java.math.BigDecimal;

public record PlacementDto(Integer id, String organisation, String profile, Integer intake, BigDecimal minimumGrade) {
}
