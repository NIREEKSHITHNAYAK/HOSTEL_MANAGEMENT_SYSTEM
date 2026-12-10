package com.hostel.management.controller;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.service.HostelService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/hostel-students")
public class HostelController {
    private final HostelService service;

    public HostelController(HostelService service) {
        this.service = service;
    }

    @GetMapping
    public List<HostelStudentDTO> all() {
        return service.getAll();
    }

    @GetMapping("/rooms")
    public List<String> rooms() {
        return service.rooms();
    }

    @GetMapping("/{id}")
    public HostelStudentDTO byId(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<HostelStudentDTO> add(@Valid @RequestBody HostelStudentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public HostelStudentDTO update(@PathVariable Integer id, @Valid @RequestBody HostelStudentDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/pending-fees")
    public List<HostelStudentDTO> pending() {
        return service.pendingFees();
    }

    @GetMapping("/reports/room")
    public List<HostelStudentDTO> room(@RequestParam String roomNo) {
        return service.byRoom(roomNo);
    }

    @GetMapping("/reports/admissions")
    public List<HostelStudentDTO> admissions(@RequestParam LocalDate start, @RequestParam LocalDate end) {
        return service.admissions(start, end);
    }
}
