package com.tallerwebi.visit;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import com.tallerwebi.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VisitServiceImplTest {

    @Mock
    private VisitRepository visitRepositoryMock;

    @Mock
    private UserRepository userRepositoryMock;

    @InjectMocks
    private VisitServiceImpl visitService;

    private Customer customer;
    private Visit visit;

    @BeforeEach
    public void setUp() {
        customer = new Customer();
        customer.setEmail("cust@test.com");

        visit = new Visit();
        visit.setId(UUID.randomUUID());
    }

    @Test
    public void testRecordVisitSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.save(any(Visit.class))).thenReturn(visit);

        Visit recorded = visitService.recordVisit(visit, "cust@test.com");
        assertNotNull(recorded);
        assertEquals(VisitStatus.ACTIVE, visit.getStatus());
        assertEquals(customer, visit.getCustomer());
    }

    @Test
    public void testRecordVisitNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());
        assertThrows(RuntimeException.class, () -> visitService.recordVisit(visit, "owner@test.com"));
    }

    @Test
    public void testGetCustomerVisitsSuccess() {
        when(userRepositoryMock.findByEmail("cust@test.com")).thenReturn(customer);
        when(visitRepositoryMock.findByCustomer(customer)).thenReturn(List.of(visit));

        List<Visit> list = visitService.getCustomerVisits("cust@test.com");
        assertEquals(1, list.size());
    }

    @Test
    public void testGetCustomerVisitsNotCustomerThrows() {
        when(userRepositoryMock.findByEmail("owner@test.com")).thenReturn(new Owner());
        assertThrows(RuntimeException.class, () -> visitService.getCustomerVisits("owner@test.com"));
    }

    @Test
    public void testFindById() {
        UUID id = UUID.randomUUID();
        when(visitRepositoryMock.findById(id)).thenReturn(visit);

        Visit found = visitService.findById(id);
        assertEquals(visit, found);
    }
}
