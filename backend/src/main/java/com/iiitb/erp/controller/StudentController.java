package com.iiitb.erp.controller;

import com.iiitb.erp.dto.LookupsResponse;
import com.iiitb.erp.dto.StudentResponse;
import com.iiitb.erp.dto.StudentUpdateRequest;
import com.iiitb.erp.dto.UpdateResponse;
import com.iiitb.erp.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Admin only (see SecurityConfig). */
@RestController
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /** GET /api/students?search=mt2026&domainId=1 */
    @GetMapping("/api/students")
    public List<StudentResponse> list(@RequestParam(required = false) String search,
                                      @RequestParam(required = false) Integer domainId) {
        return studentService.search(search, domainId);
    }

    @GetMapping("/api/students/{studentId}")
    public StudentResponse get(@PathVariable Integer studentId) {
        return studentService.getById(studentId);
    }

    /**
     * PUT /api/students/{studentId}  (multipart/form-data)
     * Modify all details incl. roll number, photograph and domain.
     */
    @PutMapping(value = "/api/students/{studentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UpdateResponse update(@PathVariable Integer studentId,
                                 @Valid @ModelAttribute StudentUpdateRequest request,
                                 @RequestParam(value = "photograph", required = false) MultipartFile photograph) {
        return studentService.update(studentId, request, photograph);
    }

    /** Drop-down values: domains, specialisations, placements. */
    @GetMapping("/api/lookups")
    public LookupsResponse lookups() {
        return studentService.lookups();
    }
}
