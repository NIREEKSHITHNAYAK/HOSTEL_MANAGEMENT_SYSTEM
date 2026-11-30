CREATE DATABASE IF NOT EXISTS hostel_management;
USE hostel_management;
CREATE TABLE IF NOT EXISTS HostelStudents (
    StudentID INT PRIMARY KEY AUTO_INCREMENT,
    StudentName VARCHAR(100) NOT NULL,
    RoomNumber VARCHAR(10) NOT NULL,
    AdmissionDate DATE NOT NULL,
    TotalFees DECIMAL(10,2) NOT NULL,
    FeesPaid DECIMAL(10,2) NOT NULL,
    PendingFees DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_total_fees_nonnegative CHECK (TotalFees >= 0),
    CONSTRAINT chk_fees_paid_nonnegative CHECK (FeesPaid >= 0),
    CONSTRAINT chk_pending_fees_nonnegative CHECK (PendingFees >= 0)
);
