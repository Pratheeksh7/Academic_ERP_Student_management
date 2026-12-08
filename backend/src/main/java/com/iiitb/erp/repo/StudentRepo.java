package com.iiitb.erp.repo;

import com.iiitb.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepo extends JpaRepository<Student, Integer> {

    Optional<Student> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCaseAndStudentIdNot(String rollNumber, Integer studentId);

    boolean existsByEmailIgnoreCaseAndStudentIdNot(String email, Integer studentId);

    /** Students currently in a domain (used for the domain capacity check). */
    long countByDomain_DomainId(Integer domainId);

    /** Students currently holding a placement (used for the placement intake check). */
    long countByPlacement_Id(Integer placementId);

    /** q must be null or a lower-case LIKE pattern such as "%mt2026%". */
    @Query("""
            select s from Student s
              join fetch s.domain d
              left join fetch s.specialisation
              left join fetch s.placement p
              left join fetch p.organisation
            where (:q is null
                   or lower(s.rollNumber) like :q
                   or lower(s.firstName) like :q
                   or lower(s.lastName) like :q
                   or lower(s.email) like :q)
              and (:domainId is null or d.domainId = :domainId)
            order by s.rollNumber
            """)
    List<Student> search(@Param("q") String q, @Param("domainId") Integer domainId);
}
