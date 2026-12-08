package com.iiitb.erp.dto;

import java.math.BigDecimal;

public record StudentResponse(
        Integer studentId,
        String rollNumber,
        String firstName,
        String lastName,
        String email,
        String photographPath,
        BigDecimal cgpa,
        Integer totalCredits,
        Integer graduationYear,
        DomainDto domain,
        SpecialisationDto specialisation,
        PlacementDto placement) {
}
