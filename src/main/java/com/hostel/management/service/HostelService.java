package com.hostel.management.service;

import com.hostel.management.dto.HostelStudentDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface HostelService {
    List<HostelStudentDTO> getAll();

    HostelStudentDTO getById(Integer id);

    HostelStudentDTO create(HostelStudentDTO dto);

    HostelStudentDTO update(Integer id, HostelStudentDTO dto);

    void delete(Integer id);

    List<String> rooms();

    List<HostelStudentDTO> pendingFees();

    List<HostelStudentDTO> byRoom(String roomNo);

    List<HostelStudentDTO> admissions(LocalDate start, LocalDate end);
}
