package com.iiitb.erp.repo;

import com.iiitb.erp.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlacementRepo extends JpaRepository<Placement, Integer> {

    @Query("select p from Placement p join fetch p.organisation o order by o.name, p.profile")
    List<Placement> findAllWithOrganisation();
}
