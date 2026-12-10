package com.hostel.management.repository;

import com.hostel.management.entity.HostelStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface HostelRepository extends JpaRepository<HostelStudent, Integer> {
    @Query("select distinct s.roomNumber from HostelStudent s")
    List<String> findDistinctRoomNumbers();

    List<HostelStudent> findByPendingFeesGreaterThan(BigDecimal amount);

    List<HostelStudent> findByRoomNumber(String roomNumber);

    List<HostelStudent> findByAdmissionDateBetween(LocalDate start, LocalDate end);
}
