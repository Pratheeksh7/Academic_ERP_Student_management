package com.iiitb.erp.repo;

import com.iiitb.erp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepo extends JpaRepository<Employee, Integer> {

    /** true if this email belongs to an employee of the given department (e.g. "Admin"). */
    boolean existsByEmailIgnoreCaseAndDepartment_NameIgnoreCase(String email, String departmentName);
}
