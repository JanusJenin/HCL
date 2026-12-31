package com.janus.assignment10;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class DesignPatternsTest {
    @Test void strategiesCanBeSwapped() {
        var amount = new BigDecimal("100.00");
        assertEquals(new BigDecimal("100.00"), new CheckoutService(new NoDiscountStrategy()).total(amount));
        assertEquals(new BigDecimal("90.0000"), new CheckoutService(new StudentDiscountStrategy()).total(amount));
    }
    @Test void registrationValidatesBeforeSaving() {
        var store = new InMemoryStudentStore();
        var service = new StudentRegistrationService(new StudentValidator(), store, (to, msg) -> {});
        assertThrows(IllegalArgumentException.class, () -> service.register(new StudentRecord("", "bad")));
    }
    @Test void builderCreatesReport() {
        var report = StudentReport.builder().studentName("Test Student").comment("Completed").build();
        assertEquals("Test Student", report.studentName());
    }
}