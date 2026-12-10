package com.hostel.management.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class HostelStudentDTO {
    private Integer studentID;
    @NotBlank
    @Size(max = 100)
    @Pattern(regexp = "[A-Za-z]+( [A-Za-z]+)*", message = "Name may contain only English letters (A-Z, a-z), with single spaces between words")
    private String studentName;
    @NotBlank
    @Size(max = 10)
    @Pattern(regexp = "[A-Za-z0-9/-]+", message = "Room number may contain letters, digits, / or -")
    private String roomNumber;
    @NotNull
    @PastOrPresent
    private LocalDate admissionDate;
    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal totalFees;
    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal feesPaid;
    private BigDecimal pendingFees;

    public Integer getStudentID() {
        return studentID;
    }

    public void setStudentID(Integer v) {
        studentID = v;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String v) {
        studentName = v;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String v) {
        roomNumber = v;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(LocalDate v) {
        admissionDate = v;
    }

    public BigDecimal getTotalFees() {
        return totalFees;
    }

    public void setTotalFees(BigDecimal v) {
        totalFees = v;
    }

    public BigDecimal getFeesPaid() {
        return feesPaid;
    }

    public void setFeesPaid(BigDecimal v) {
        feesPaid = v;
    }

    public BigDecimal getPendingFees() {
        return pendingFees;
    }

    public void setPendingFees(BigDecimal v) {
        pendingFees = v;
    }
}
