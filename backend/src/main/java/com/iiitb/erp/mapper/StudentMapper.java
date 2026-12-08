package com.iiitb.erp.mapper;

import com.iiitb.erp.dto.DomainDto;
import com.iiitb.erp.dto.PlacementDto;
import com.iiitb.erp.dto.SpecialisationDto;
import com.iiitb.erp.dto.StudentResponse;
import com.iiitb.erp.entity.Domain;
import com.iiitb.erp.entity.Placement;
import com.iiitb.erp.entity.Specialisation;
import com.iiitb.erp.entity.Student;
import org.springframework.stereotype.Component;

/** Entity -> DTO conversion. Call inside a transaction (associations are lazy). */
@Component
public class StudentMapper {

    public StudentResponse toResponse(Student s) {
        return new StudentResponse(
                s.getStudentId(),
                s.getRollNumber(),
                s.getFirstName(),
                s.getLastName(),
                s.getEmail(),
                s.getPhotographPath(),
                s.getCgpa(),
                s.getTotalCredits(),
                s.getGraduationYear(),
                toDto(s.getDomain()),
                toDto(s.getSpecialisation()),
                toDto(s.getPlacement()));
    }

    public DomainDto toDto(Domain d) {
        return d == null ? null
                : new DomainDto(d.getDomainId(), d.getProgram(), d.getBatch(), d.getCapacity(), d.getQualification());
    }

    public SpecialisationDto toDto(Specialisation sp) {
        return sp == null ? null
                : new SpecialisationDto(sp.getSpecialisationId(), sp.getCode(), sp.getName(), sp.getYear(),
                sp.getCreditsRequired());
    }

    public PlacementDto toDto(Placement p) {
        return p == null ? null
                : new PlacementDto(p.getId(), p.getOrganisation().getName(), p.getProfile(), p.getIntake(),
                p.getMinimumGrade());
    }

    /** Text used in the "what changed" list. */
    public static String label(Domain d) {
        return d == null ? "none" : d.getProgram() + " " + d.getBatch();
    }

    public static String label(Specialisation sp) {
        return sp == null ? "none" : sp.getName();
    }

    public static String label(Placement p) {
        return p == null ? "none" : p.getOrganisation().getName() + " - " + p.getProfile();
    }
}
