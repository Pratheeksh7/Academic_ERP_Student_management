package com.iiitb.erp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A program + batch (e.g. "M.Tech CSE", "2026"). Shown in the Domain drop-down. */
@Entity
@Table(name = "domains")
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Integer domainId;

    @Column(name = "program", nullable = false, length = 100)
    private String program;

    @Column(name = "batch", nullable = false, length = 20)
    private String batch;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification", length = 255)
    private String qualification;

    public Integer getDomainId() { return domainId; }
    public void setDomainId(Integer domainId) { this.domainId = domainId; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}
