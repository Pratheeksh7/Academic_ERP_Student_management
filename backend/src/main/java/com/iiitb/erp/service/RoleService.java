package com.iiitb.erp.service;

import com.iiitb.erp.repo.EmployeeRepo;
import com.iiitb.erp.repo.StudentRepo;
import com.iiitb.erp.security.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Maps a verified Google email to an application role (RBAC). */
@Service
public class RoleService {

    private final EmployeeRepo employeeRepo;
    private final StudentRepo studentRepo;
    private final String adminDepartment;

    public RoleService(EmployeeRepo employeeRepo, StudentRepo studentRepo,
                       @Value("${app.security.admin-department}") String adminDepartment) {
        this.employeeRepo = employeeRepo;
        this.studentRepo = studentRepo;
        this.adminDepartment = adminDepartment;
    }

    public Role resolveRole(String email) {
        if (email == null || email.isBlank()) {
            return Role.NONE;
        }
        if (employeeRepo.existsByEmailIgnoreCaseAndDepartment_NameIgnoreCase(email, adminDepartment)) {
            return Role.ADMIN;
        }
        if (studentRepo.existsByEmailIgnoreCase(email)) {
            return Role.USER;
        }
        return Role.NONE;
    }
}
