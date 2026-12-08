package com.iiitb.erp.service;

import com.iiitb.erp.dto.LookupsResponse;
import com.iiitb.erp.dto.StudentResponse;
import com.iiitb.erp.dto.StudentUpdateRequest;
import com.iiitb.erp.dto.UpdateResponse;
import com.iiitb.erp.entity.Domain;
import com.iiitb.erp.entity.Placement;
import com.iiitb.erp.entity.Specialisation;
import com.iiitb.erp.entity.Student;
import com.iiitb.erp.exception.ApiException;
import com.iiitb.erp.mapper.StudentMapper;
import com.iiitb.erp.repo.DomainRepo;
import com.iiitb.erp.repo.PlacementRepo;
import com.iiitb.erp.repo.SpecialisationRepo;
import com.iiitb.erp.repo.StudentRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.iiitb.erp.mapper.StudentMapper.label;

@Service
public class StudentService {

    private final StudentRepo studentRepo;
    private final DomainRepo domainRepo;
    private final SpecialisationRepo specialisationRepo;
    private final PlacementRepo placementRepo;
    private final PhotoStorageService photoStorage;
    private final StudentMapper mapper;

    public StudentService(StudentRepo studentRepo, DomainRepo domainRepo, SpecialisationRepo specialisationRepo,
                          PlacementRepo placementRepo, PhotoStorageService photoStorage, StudentMapper mapper) {
        this.studentRepo = studentRepo;
        this.domainRepo = domainRepo;
        this.specialisationRepo = specialisationRepo;
        this.placementRepo = placementRepo;
        this.photoStorage = photoStorage;
        this.mapper = mapper;
    }

    // ================================================================ read

    @Transactional(readOnly = true)
    public List<StudentResponse> search(String text, Integer domainId) {
        String q = text == null || text.isBlank() ? null : "%" + text.trim().toLowerCase() + "%";
        return studentRepo.search(q, domainId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Integer studentId) {
        return mapper.toResponse(findStudent(studentId));
    }

    /** For the logged-in student (USER role): their own record, found by Google email. */
    @Transactional(readOnly = true)
    public StudentResponse getByEmail(String email) {
        Student s = studentRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No student record for " + email));
        return mapper.toResponse(s);
    }

    /** Values for the Domain / Specialisation / Placement drop-downs. */
    @Transactional(readOnly = true)
    public LookupsResponse lookups() {
        return new LookupsResponse(
                domainRepo.findAllByOrderByProgramAscBatchAsc().stream().map(mapper::toDto).toList(),
                specialisationRepo.findAllByOrderByNameAsc().stream().map(mapper::toDto).toList(),
                placementRepo.findAllWithOrganisation().stream().map(mapper::toDto).toList());
    }

    // ================================================================ update (the use case)

    /**
     * Modifies all details of a student: roll number, name, email, CGPA, credits, graduation year,
     * photograph, and the references to Domain, Specialisation and Placement.
     *
     * Everything runs in ONE transaction, so either every change is saved or none is.
     *
     * Roll number: other tables (Student_Courses, Student_Payment, Hostel, Alumni, Placement_Student,
     * Course_TA, Swap_Application ...) reference students.student_id, not the roll number,
     * so they stay linked to the same student automatically.
     *
     * Referenced tables checked before the FK columns are changed:
     *   - domains        : must exist; the new domain must not be at its capacity
     *   - specialisation : must exist (optional)
     *   - placement      : must exist (optional); CGPA must meet minimum_grade;
     *                      a new placement must not be at its intake
     *
     * Photograph: the new file is written to disk first. After COMMIT the old file is deleted.
     * After ROLLBACK the new file is deleted. Only the path is stored in the database.
     */
    @Transactional
    public UpdateResponse update(Integer studentId, StudentUpdateRequest req, MultipartFile photograph) {
        req.normalize();
        Student s = findStudent(studentId);
        List<String> changes = new ArrayList<>();

        // ---------- unique columns ----------
        if (studentRepo.existsByRollNumberIgnoreCaseAndStudentIdNot(req.getRollNumber(), studentId)) {
            throw ApiException.conflict("rollNumber",
                    "Roll number " + req.getRollNumber() + " is already assigned to another student");
        }
        if (studentRepo.existsByEmailIgnoreCaseAndStudentIdNot(req.getEmail(), studentId)) {
            throw ApiException.conflict("email", "Email " + req.getEmail() + " is already used by another student");
        }

        // ---------- referenced table: domains ----------
        Domain newDomain = domainRepo.findById(req.getDomainId())
                .orElseThrow(() -> ApiException.badField("domainId", "Selected domain does not exist"));
        boolean domainChanged = !newDomain.getDomainId().equals(s.getDomain().getDomainId());
        if (domainChanged) {
            long enrolled = studentRepo.countByDomain_DomainId(newDomain.getDomainId());
            if (enrolled >= newDomain.getCapacity()) {
                throw ApiException.conflict("domainId", "Domain " + label(newDomain) + " is full ("
                        + enrolled + " of " + newDomain.getCapacity() + " seats taken)");
            }
        }

        // ---------- referenced table: specialisation ----------
        Specialisation newSpec = null;
        if (req.getSpecialisationId() != null) {
            newSpec = specialisationRepo.findById(req.getSpecialisationId())
                    .orElseThrow(() -> ApiException.badField("specialisationId", "Selected specialisation does not exist"));
        }

        // ---------- referenced table: placement ----------
        Placement newPlacement = null;
        if (req.getPlacementId() != null) {
            newPlacement = placementRepo.findById(req.getPlacementId())
                    .orElseThrow(() -> ApiException.badField("placementId", "Selected placement does not exist"));
            BigDecimal min = newPlacement.getMinimumGrade();
            if (min != null && req.getCgpa().compareTo(min) < 0) {
                throw ApiException.badField("placementId", "CGPA " + req.getCgpa()
                        + " is below the minimum grade " + min + " for " + label(newPlacement));
            }
            boolean placementChanged = s.getPlacement() == null
                    || !s.getPlacement().getId().equals(newPlacement.getId());
            if (placementChanged && newPlacement.getIntake() != null) {
                long placed = studentRepo.countByPlacement_Id(newPlacement.getId());
                if (placed >= newPlacement.getIntake()) {
                    throw ApiException.conflict("placementId", label(newPlacement) + " has no vacancy ("
                            + placed + " of " + newPlacement.getIntake() + " filled)");
                }
            }
        }

        // ---------- photograph (all checks passed, now touch the disk) ----------
        String oldPhoto = s.getPhotographPath();
        String uploaded = photograph != null && !photograph.isEmpty() ? photoStorage.store(photograph) : null;
        String finalPhoto = uploaded != null ? uploaded : req.isRemovePhotograph() ? null : oldPhoto;
        registerPhotoCleanup(oldPhoto, uploaded, finalPhoto);

        // ---------- record what changed ----------
        diff(changes, "Roll number", s.getRollNumber(), req.getRollNumber());
        diff(changes, "First name", s.getFirstName(), req.getFirstName());
        diff(changes, "Last name", s.getLastName(), req.getLastName());
        diff(changes, "Email", s.getEmail(), req.getEmail());
        if (s.getCgpa() == null || s.getCgpa().compareTo(req.getCgpa()) != 0) {
            changes.add("CGPA: " + s.getCgpa() + " -> " + req.getCgpa());
        }
        diff(changes, "Total credits", s.getTotalCredits(), req.getTotalCredits());
        diff(changes, "Graduation year", s.getGraduationYear(), req.getGraduationYear());
        diff(changes, "Domain", label(s.getDomain()), label(newDomain));
        diff(changes, "Specialisation", label(s.getSpecialisation()), label(newSpec));
        diff(changes, "Placement", label(s.getPlacement()), label(newPlacement));
        if (!Objects.equals(oldPhoto, finalPhoto)) {
            changes.add(finalPhoto == null ? "Photograph removed" : "Photograph replaced");
        }

        // ---------- apply ----------
        s.setRollNumber(req.getRollNumber());
        s.setFirstName(req.getFirstName());
        s.setLastName(req.getLastName());
        s.setEmail(req.getEmail());
        s.setCgpa(req.getCgpa());
        s.setTotalCredits(req.getTotalCredits());
        s.setGraduationYear(req.getGraduationYear());
        s.setDomain(newDomain);
        s.setSpecialisation(newSpec);
        s.setPlacement(newPlacement);
        s.setPhotographPath(finalPhoto);

        studentRepo.saveAndFlush(s); // flush now so DB constraint errors surface inside this method

        String message = changes.isEmpty()
                ? "No changes were made"
                : "Student " + s.getRollNumber() + " updated (" + changes.size() + " change"
                  + (changes.size() == 1 ? "" : "s") + ")";
        return new UpdateResponse(message, changes, mapper.toResponse(s));
    }

    // ================================================================ helpers

    private Student findStudent(Integer studentId) {
        return studentRepo.findById(studentId)
                .orElseThrow(() -> ApiException.notFound("No student with id " + studentId));
    }

    /** Keeps the upload folder in step with the database outcome. */
    private void registerPhotoCleanup(String oldPhoto, String uploaded, String finalPhoto) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    if (!Objects.equals(oldPhoto, finalPhoto)) {
                        photoStorage.delete(oldPhoto);
                    }
                } else {
                    photoStorage.delete(uploaded);
                }
            }
        });
    }

    private static void diff(List<String> changes, String field, Object before, Object after) {
        if (!Objects.equals(before, after)) {
            changes.add(field + ": " + (before == null ? "none" : before) + " -> " + (after == null ? "none" : after));
        }
    }
}
