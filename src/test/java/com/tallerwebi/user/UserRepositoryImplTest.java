package com.tallerwebi.user;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<User> typedQueryMock;

    @InjectMocks
    private UserRepositoryImpl userRepository;

    @Test
    public void testSaveUser() {
        Customer customer = new Customer();
        customer.setEmail("test@test.com");

        User saved = userRepository.save(customer);

        verify(entityManagerMock).persist(customer);
        assertEquals(customer, saved);
    }

    @Test
    public void testFindByEmailFound() {
        Customer customer = new Customer();
        customer.setEmail("test@test.com");

        when(entityManagerMock.createQuery(anyString(), eq(User.class))).thenReturn(typedQueryMock);
        when(typedQueryMock.setParameter("email", "test@test.com")).thenReturn(typedQueryMock);
        when(typedQueryMock.getSingleResult()).thenReturn(customer);

        User found = userRepository.findByEmail("test@test.com");

        assertEquals(customer, found);
    }

    @Test
    public void testFindByEmailNotFoundReturnsNull() {
        when(entityManagerMock.createQuery(anyString(), eq(User.class))).thenReturn(typedQueryMock);
        when(typedQueryMock.setParameter(anyString(), anyString())).thenReturn(typedQueryMock);
        when(typedQueryMock.getSingleResult()).thenThrow(new NoResultException());

        User found = userRepository.findByEmail("nonexistent@test.com");

        assertNull(found);
    }

    @Test
    public void testFindByUsernameFound() {
        Customer customer = new Customer();
        customer.setUsername("user1");

        when(entityManagerMock.createQuery(anyString(), eq(User.class))).thenReturn(typedQueryMock);
        when(typedQueryMock.setParameter("username", "user1")).thenReturn(typedQueryMock);
        when(typedQueryMock.getSingleResult()).thenReturn(customer);

        User found = userRepository.findByUsername("user1");

        assertEquals(customer, found);
    }

    @Test
    public void testFindByUsernameNotFoundReturnsNull() {
        when(entityManagerMock.createQuery(anyString(), eq(User.class))).thenReturn(typedQueryMock);
        when(typedQueryMock.setParameter(anyString(), anyString())).thenReturn(typedQueryMock);
        when(typedQueryMock.getSingleResult()).thenThrow(new NoResultException());

        User found = userRepository.findByUsername("nonexistent");

        assertNull(found);
    }
}
