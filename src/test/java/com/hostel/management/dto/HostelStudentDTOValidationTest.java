package com.hostel.management.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HostelStudentDTOValidationTest {
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void acceptsValidResident() {
        assertTrue(validate(validDto()).isEmpty());
    }

    @Test
    void rejectsNegativeFees() {
        HostelStudentDTO dto = validDto();
        dto.setFeesPaid(new BigDecimal("-1.00"));

        assertFalse(validate(dto).isEmpty());
    }

    @Test
    void rejectsInvalidRoomFormat() {
        HostelStudentDTO dto = validDto();
        dto.setRoomNumber("A 101");

        assertFalse(validate(dto).isEmpty());
    }

    @Test
    void rejectsNegativeTotalFees() {
        HostelStudentDTO dto = validDto();
        dto.setTotalFees(new BigDecimal("-500"));

        assertFalse(validate(dto).isEmpty());
    }

    @Test
    void rejectsNonAlphabeticNames() {
        for (String bad : new String[] { "Aarav1", "Aarav_K", "Aarav@", "A-B", " Aarav", "Aarav  Kumar", "Aarav " }) {
            HostelStudentDTO dto = validDto();
            dto.setStudentName(bad);
            assertFalse(validate(dto).isEmpty(), bad);
        }
    }

    private Set<ConstraintViolation<HostelStudentDTO>> validate(HostelStudentDTO dto) {
        return validator.validate(dto);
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
