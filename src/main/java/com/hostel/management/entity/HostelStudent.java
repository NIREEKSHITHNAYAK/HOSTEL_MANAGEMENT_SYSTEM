package com.hostel.management.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "HostelStudents")
public class HostelStudent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer studentID;
    @Column(nullable = false, length = 100)
    private String studentName;
    @Column(nullable = false, length = 10)
    private String roomNumber;
    @Column(nullable = false)
    private LocalDate admissionDate;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalFees;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal feesPaid;
    @Column(nullable = false, precision = 10, scale = 2)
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
