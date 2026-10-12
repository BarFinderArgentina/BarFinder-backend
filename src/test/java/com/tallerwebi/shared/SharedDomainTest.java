package com.tallerwebi.shared;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class SharedDomainTest {

    static class ConcreteAuditableEntity extends AuditableEntity {}

    @Test
    public void testAuditableEntityGettersSetters() {
        ConcreteAuditableEntity entity = new ConcreteAuditableEntity();
        LocalDateTime now = LocalDateTime.now();

        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setActive(false);

        assertEquals(now, entity.getCreatedAt());
        assertEquals(now, entity.getUpdatedAt());
        assertFalse(entity.isActive());
    }

    @Test
    public void testDayOfWeekEnum() {
        assertNotNull(DayOfWeek.MONDAY);
        assertEquals(7, DayOfWeek.values().length);
    }
}
