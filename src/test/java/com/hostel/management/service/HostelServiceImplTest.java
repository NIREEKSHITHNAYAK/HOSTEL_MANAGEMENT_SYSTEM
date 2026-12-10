package com.hostel.management.service;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.entity.HostelStudent;
import com.hostel.management.repository.HostelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HostelServiceImplTest {
    private HostelRepository repository;
    private HostelServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(HostelRepository.class);
        service = new HostelServiceImpl(repository, "A-101,A-102");
    }

    @Test
    void createCalculatesPendingFees() {
        when(repository.save(any(HostelStudent.class))).thenAnswer(invocation -> {
            HostelStudent student = invocation.getArgument(0);
            student.setStudentID(1);
            return student;
        });

        HostelStudentDTO result = service.create(validDto());

        assertEquals(1, result.getStudentID());
        assertEquals(new BigDecimal("35000.00"), result.getPendingFees());
    }

    @Test
    void createRejectsPaidFeesAboveTotalFees() {
        HostelStudentDTO dto = validDto();
        dto.setFeesPaid(new BigDecimal("70000.00"));

        assertThrows(IllegalArgumentException.class, () -> service.create(dto));
    }

    @Test
    void createRejectsUnknownRoom() {
        HostelStudentDTO dto = validDto();
        dto.setRoomNumber("Z-999");

        assertThrows(IllegalArgumentException.class, () -> service.create(dto));
    }

    @Test
    void roomReportRejectsUnknownRoom() {
        assertThrows(IllegalArgumentException.class, () -> service.byRoom("Z-999"));
    }

    @Test
    void createAcceptsPaidEqualToTotal() {
        when(repository.save(any(HostelStudent.class))).thenAnswer(i -> i.getArgument(0));
        HostelStudentDTO dto = validDto();
        dto.setFeesPaid(dto.getTotalFees());

        assertEquals(new BigDecimal("0.00"), service.create(dto).getPendingFees());
    }

    @Test
    void admissionsRejectsInvertedDateRange() {
        LocalDate end = LocalDate.of(2026, 1, 1);
        LocalDate start = LocalDate.of(2026, 2, 1);

        assertThrows(IllegalArgumentException.class, () -> service.admissions(start, end));
    }

    private HostelStudentDTO validDto() {
        HostelStudentDTO dto = new HostelStudentDTO();
        dto.setStudentName("Aarav Kumar");
        dto.setRoomNumber("A-101");
        dto.setAdmissionDate(LocalDate.of(2026, 1, 15));
        dto.setTotalFees(new BigDecimal("60000.00"));
        dto.setFeesPaid(new BigDecimal("25000.00"));
        return dto;
    }
}
