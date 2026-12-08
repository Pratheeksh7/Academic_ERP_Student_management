package com.iiitb.erp.repo;

import com.iiitb.erp.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialisationRepo extends JpaRepository<Specialisation, Integer> {
    List<Specialisation> findAllByOrderByNameAsc();
}
