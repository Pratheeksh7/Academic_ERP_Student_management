package com.iiitb.erp.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Fields of the "Modify student" form, sent as multipart/form-data
 * (the photograph comes as a separate file part called "photograph").
 */
public class StudentUpdateRequest {

    @NotBlank(message = "Roll number is required")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "Roll number must be 4-20 letters or digits")
    private String rollNumber;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name can be at most 50 characters")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .'-]*$", message = "First name can contain only letters, spaces, . ' -")
    private String firstName;

    @Size(max = 50, message = "Last name can be at most 50 characters")
    @Pattern(regexp = "^([A-Za-z][A-Za-z .'-]*)?$", message = "Last name can contain only letters, spaces, . ' -")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 120, message = "Email can be at most 120 characters")
    private String email;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.00", message = "CGPA cannot be negative")
    @DecimalMax(value = "4.00", message = "CGPA cannot be more than 4.00")
    @Digits(integer = 1, fraction = 2, message = "CGPA can have at most 2 decimal places")
    private BigDecimal cgpa;

    @NotNull(message = "Total credits is required")
    @Min(value = 0, message = "Total credits cannot be negative")
    @Max(value = 300, message = "Total credits cannot be more than 300")
    private Integer totalCredits;

    @NotNull(message = "Graduation year is required")
    @Min(value = 2000, message = "Graduation year must be 2000 or later")
    @Max(value = 2100, message = "Graduation year must be 2100 or earlier")
    private Integer graduationYear;

    /** Domain drop-down (required). */
    @NotNull(message = "Please select a domain")
    private Integer domainId;

    /** Specialisation drop-down (optional). */
    private Integer specialisationId;

    /** Placement drop-down (optional). */
    private Integer placementId;

    /** true = remove the current photograph (ignored if a new one is uploaded). */
    private boolean removePhotograph;

    /** Trims text and upper-cases the roll number before the service uses the values. */
    public void normalize() {
        rollNumber = rollNumber == null ? null : rollNumber.trim().toUpperCase();
        firstName = firstName == null ? null : firstName.trim();
        lastName = lastName == null || lastName.isBlank() ? null : lastName.trim();
        email = email == null ? null : email.trim().toLowerCase();
    }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber == null ? null : rollNumber.trim(); }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName == null ? null : firstName.trim(); }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName == null ? null : lastName.trim(); }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? null : email.trim(); }
    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }
    public Integer getTotalCredits() { return totalCredits; }
    public void setTotalCredits(Integer totalCredits) { this.totalCredits = totalCredits; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public Integer getDomainId() { return domainId; }
    public void setDomainId(Integer domainId) { this.domainId = domainId; }
    public Integer getSpecialisationId() { return specialisationId; }
    public void setSpecialisationId(Integer specialisationId) { this.specialisationId = specialisationId; }
    public Integer getPlacementId() { return placementId; }
    public void setPlacementId(Integer placementId) { this.placementId = placementId; }
    public boolean isRemovePhotograph() { return removePhotograph; }
    public void setRemovePhotograph(boolean removePhotograph) { this.removePhotograph = removePhotograph; }
}
