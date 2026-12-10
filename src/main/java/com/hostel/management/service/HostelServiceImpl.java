package com.hostel.management.service;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.entity.HostelStudent;
import com.hostel.management.exception.ResourceNotFoundException;
import com.hostel.management.repository.HostelRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

@Service
@Transactional
public class HostelServiceImpl implements HostelService {
    private final HostelRepository repo;
    private final List<String> configuredRooms;

    public HostelServiceImpl(HostelRepository repo, @Value("${hostel.rooms}") String rooms) {
        this.repo = repo;
        this.configuredRooms = Arrays.stream(rooms.split(",")).map(r -> r.trim().toUpperCase())
                .filter(r -> !r.isEmpty()).toList();
    }

    /** Configured rooms plus any room already used by a stored record, sorted. */
    public List<String> rooms() {
        TreeSet<String> all = new TreeSet<>(configuredRooms);
        all.addAll(repo.findDistinctRoomNumbers());
        return List.copyOf(all);
    }

    public List<HostelStudentDTO> getAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public HostelStudentDTO getById(Integer id) {
        return toDto(find(id));
    }

    public HostelStudentDTO create(HostelStudentDTO d) {
        validateFees(d);
        validateRoom(d);
        HostelStudent s = fromDto(d);
        return toDto(repo.save(s));
    }

    public HostelStudentDTO update(Integer id, HostelStudentDTO d) {
        validateFees(d);
        validateRoom(d);
        HostelStudent s = find(id);
        s.setStudentName(d.getStudentName().trim());
        s.setRoomNumber(d.getRoomNumber().trim().toUpperCase());
        s.setAdmissionDate(d.getAdmissionDate());
        s.setTotalFees(d.getTotalFees());
        s.setFeesPaid(d.getFeesPaid());
        s.setPendingFees(d.getTotalFees().subtract(d.getFeesPaid()));
        return toDto(repo.save(s));
    }

    public void delete(Integer id) {
        if (!repo.existsById(id))
            throw new ResourceNotFoundException("Student record not found: " + id);
        repo.deleteById(id);
    }

    public List<HostelStudentDTO> pendingFees() {
        return repo.findByPendingFeesGreaterThan(BigDecimal.ZERO).stream().map(this::toDto).toList();
    }

    public List<HostelStudentDTO> byRoom(String roomNo) {
        if (!rooms().contains(roomNo.trim().toUpperCase()))
            throw new IllegalArgumentException("Room number must be selected from the available rooms.");
        return repo.findByRoomNumber(roomNo.trim().toUpperCase()).stream().map(this::toDto).toList();
    }

    public List<HostelStudentDTO> admissions(LocalDate start, LocalDate end) {
        if (start.isAfter(end))
            throw new IllegalArgumentException("Start date must be on or before end date.");
        return repo.findByAdmissionDateBetween(start, end).stream().map(this::toDto).toList();
    }

    private HostelStudent find(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student record not found: " + id));
    }

    private void validateRoom(HostelStudentDTO d) {
        if (!rooms().contains(d.getRoomNumber().trim().toUpperCase()))
            throw new IllegalArgumentException("Room number must be selected from the available rooms.");
    }

    private void validateFees(HostelStudentDTO d) {
        if (d.getTotalFees().compareTo(d.getFeesPaid()) < 0)
            throw new IllegalArgumentException("Fees paid cannot exceed total fees.");
    }

    private HostelStudent fromDto(HostelStudentDTO d) {
        HostelStudent s = new HostelStudent();
        s.setStudentName(d.getStudentName().trim());
        s.setRoomNumber(d.getRoomNumber().trim().toUpperCase());
        s.setAdmissionDate(d.getAdmissionDate());
        s.setTotalFees(d.getTotalFees());
        s.setFeesPaid(d.getFeesPaid());
        s.setPendingFees(d.getTotalFees().subtract(d.getFeesPaid()));
        return s;
    }

    private HostelStudentDTO toDto(HostelStudent s) {
        HostelStudentDTO d = new HostelStudentDTO();
        d.setStudentID(s.getStudentID());
        d.setStudentName(s.getStudentName());
        d.setRoomNumber(s.getRoomNumber());
        d.setAdmissionDate(s.getAdmissionDate());
        d.setTotalFees(s.getTotalFees());
        d.setFeesPaid(s.getFeesPaid());
        d.setPendingFees(s.getPendingFees());
        return d;
    }
}
