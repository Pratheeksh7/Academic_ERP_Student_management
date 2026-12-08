package com.iiitb.erp.dto;

import java.util.List;

/** Values for the drop-downs on the edit form. */
public record LookupsResponse(List<DomainDto> domains,
                              List<SpecialisationDto> specialisations,
                              List<PlacementDto> placements) {
}
