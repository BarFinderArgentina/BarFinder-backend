package com.tallerwebi.branch;

import com.tallerwebi.brand.Brand;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BranchRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Branch> branchQueryMock;

    @InjectMocks
    private BranchRepositoryImpl branchRepository;

    @Test
    public void testSaveAndUpdateAndFindById() {
        Branch branch = new Branch();
        branch.setId(UUID.randomUUID());

        branchRepository.save(branch);
        verify(entityManagerMock).persist(branch);

        when(entityManagerMock.merge(branch)).thenReturn(branch);
        Branch updated = branchRepository.update(branch);
        assertEquals(branch, updated);

        when(entityManagerMock.find(Branch.class, branch.getId())).thenReturn(branch);
        Branch found = branchRepository.findById(branch.getId());
        assertEquals(branch, found);

        when(entityManagerMock.createQuery("SELECT b FROM Branch b WHERE b.id = :id AND b.deleted = false", Branch.class)).thenReturn(branchQueryMock);
        when(branchQueryMock.setParameter("id", branch.getId())).thenReturn(branchQueryMock);
        when(branchQueryMock.setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(branch));
        Branch locked = branchRepository.findByIdForUpdate(branch.getId());
        assertEquals(branch, locked);
    }

    @Test
    public void testFindAllAndFindByBrand() {
        Brand brand = new Brand();
        when(entityManagerMock.createQuery("SELECT b FROM Branch b WHERE b.deleted = false", Branch.class)).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(new Branch()));

        List<Branch> all = branchRepository.findAll();
        assertEquals(1, all.size());

        when(entityManagerMock.createQuery("SELECT b FROM Branch b WHERE b.brand = :brand AND b.deleted = false", Branch.class)).thenReturn(branchQueryMock);
        when(branchQueryMock.setParameter("brand", brand)).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(new Branch()));

        List<Branch> byBrand = branchRepository.findByBrand(brand);
        assertEquals(1, byBrand.size());
    }

    @Test
    public void testFindMenuItemById() {
        UUID id = UUID.randomUUID();
        MenuItem menuItem = new MenuItem();
        menuItem.setId(id);

        when(entityManagerMock.find(MenuItem.class, id)).thenReturn(menuItem);

        MenuItem found = branchRepository.findMenuItemById(id);
        assertNotNull(found);
        assertEquals(id, found.getId());
    }

    @Test
    public void testFindByQrToken() {
        Branch branch = new Branch();
        branch.setQrToken("QR-PALERMO-123");

        when(entityManagerMock.createQuery("SELECT b FROM Branch b WHERE b.qrToken = :qrToken AND b.deleted = false", Branch.class))
                .thenReturn(branchQueryMock);
        when(branchQueryMock.setParameter("qrToken", "QR-PALERMO-123")).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(branch));

        Branch found = branchRepository.findByQrToken("QR-PALERMO-123");
        assertNotNull(found);
        assertEquals("QR-PALERMO-123", found.getQrToken());

        assertNull(branchRepository.findByQrToken(null));
        assertNull(branchRepository.findByQrToken("   "));
    }

    @Test
    public void testFindByManager() {
        com.tallerwebi.user.Manager manager = new com.tallerwebi.user.Manager();
        Branch branch = new Branch();

        when(entityManagerMock.createQuery("SELECT b FROM Branch b WHERE b.manager = :manager AND b.deleted = false", Branch.class))
                .thenReturn(branchQueryMock);
        when(branchQueryMock.setParameter("manager", manager)).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(branch));

        List<Branch> list = branchRepository.findByManager(manager);
        assertEquals(1, list.size());
        assertEquals(branch, list.get(0));

        List<Branch> nullList = branchRepository.findByManager(null);
        assertTrue(nullList.isEmpty());
    }

    @Test
    public void testSchedulePersistenceMethods() {
        Branch branch = new Branch();
        com.tallerwebi.shared.Schedule schedule = com.tallerwebi.shared.Schedule.builder()
                .branch(branch)
                .dayOfWeek(java.time.DayOfWeek.FRIDAY)
                .openTime(java.time.LocalTime.of(18, 0))
                .closeTime(java.time.LocalTime.of(2, 0))
                .build();

        com.tallerwebi.shared.Schedule saved = branchRepository.saveSchedule(schedule);
        verify(entityManagerMock).persist(schedule);
        assertEquals(schedule, saved);

        @SuppressWarnings("unchecked")
        TypedQuery<com.tallerwebi.shared.Schedule> scheduleQueryMock = mock(TypedQuery.class);
        when(entityManagerMock.createQuery("SELECT s FROM Schedule s WHERE s.branch = :branch", com.tallerwebi.shared.Schedule.class))
                .thenReturn(scheduleQueryMock);
        when(scheduleQueryMock.setParameter("branch", branch)).thenReturn(scheduleQueryMock);
        when(scheduleQueryMock.getResultList()).thenReturn(List.of(schedule));

        List<com.tallerwebi.shared.Schedule> schedules = branchRepository.findSchedulesByBranch(branch);
        assertEquals(1, schedules.size());
        assertTrue(branchRepository.findSchedulesByBranch(null).isEmpty());

        jakarta.persistence.Query deleteQueryMock = mock(jakarta.persistence.Query.class);
        when(entityManagerMock.createQuery("DELETE FROM Schedule s WHERE s.branch = :branch")).thenReturn(deleteQueryMock);
        when(deleteQueryMock.setParameter("branch", branch)).thenReturn(deleteQueryMock);

        branchRepository.deleteSchedulesByBranch(branch);
        verify(deleteQueryMock).executeUpdate();
        branchRepository.deleteSchedulesByBranch(null);
    }
}


