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

    @Mock
    private TypedQuery<MenuItem> menuItemQueryMock;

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
    }

    @Test
    public void testFindAllAndFindByBrand() {
        Brand brand = new Brand();
        when(entityManagerMock.createQuery("SELECT b FROM Branch b", Branch.class)).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(new Branch()));

        List<Branch> all = branchRepository.findAll();
        assertEquals(1, all.size());

        when(entityManagerMock.createQuery("SELECT b FROM Branch b WHERE b.brand = :brand", Branch.class)).thenReturn(branchQueryMock);
        when(branchQueryMock.setParameter("brand", brand)).thenReturn(branchQueryMock);
        when(branchQueryMock.getResultList()).thenReturn(List.of(new Branch()));

        List<Branch> byBrand = branchRepository.findByBrand(brand);
        assertEquals(1, byBrand.size());
    }

    @Test
    public void testFindMenuByBranchAndSearch() {
        UUID branchId = UUID.randomUUID();
        when(entityManagerMock.createQuery(anyString(), eq(MenuItem.class))).thenReturn(menuItemQueryMock);
        when(menuItemQueryMock.setParameter(anyString(), any())).thenReturn(menuItemQueryMock);
        when(menuItemQueryMock.getResultList()).thenReturn(List.of(new MenuItem()));

        List<MenuItem> menu = branchRepository.findMenuByBranch(branchId);
        assertEquals(1, menu.size());

        List<MenuItem> search = branchRepository.searchByProductOrderedByRating("burger");
        assertEquals(1, search.size());
    }
}
