package com.iiitb.erp.repo;

import com.iiitb.erp.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DomainRepo extends JpaRepository<Domain, Integer> {
    List<Domain> findAllByOrderByProgramAscBatchAsc();
}
