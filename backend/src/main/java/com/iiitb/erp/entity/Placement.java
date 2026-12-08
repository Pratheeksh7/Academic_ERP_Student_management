package com.iiitb.erp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** A placement offer: organisation + profile, with an intake limit and a minimum CGPA. */
@Entity
@Table(name = "placement")
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisation", nullable = false)
    private Organisation organisation;

    @Column(name = "profile", nullable = false, length = 100)
    private String profile;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "intake")
    private Integer intake;

    @Column(name = "minimum_grade", precision = 4, scale = 2)
    private BigDecimal minimumGrade;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Organisation getOrganisation() { return organisation; }
    public void setOrganisation(Organisation organisation) { this.organisation = organisation; }
    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getIntake() { return intake; }
    public void setIntake(Integer intake) { this.intake = intake; }
    public BigDecimal getMinimumGrade() { return minimumGrade; }
    public void setMinimumGrade(BigDecimal minimumGrade) { this.minimumGrade = minimumGrade; }
}
