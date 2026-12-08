package com.iiitb.erp.controller;

import com.iiitb.erp.dto.StudentResponse;
import com.iiitb.erp.service.StudentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Normal User (student): read-only view of their own record. */
@RestController
@RequestMapping("/api/me")
public class MyProfileController {

    private final StudentService studentService;

    public MyProfileController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/profile")
    public StudentResponse myProfile(Authentication auth) {
        return studentService.getByEmail(auth.getName());
    }
}
