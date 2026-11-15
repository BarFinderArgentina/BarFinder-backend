package com.tallerwebi.shared;

import com.tallerwebi.user.Customer;
import com.tallerwebi.user.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SecurityUtilsTest {

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("getCurrentUserSub returns null when SecurityContext is empty")
    public void testGetCurrentUserSub_EmptyContext_ReturnsNull() {
        SecurityContextHolder.clearContext();
        assertNull(SecurityUtils.getCurrentUserSub());
    }

    @Test
    @DisplayName("getCurrentUserSub returns sub claim from JWT")
    public void testGetCurrentUserSub_WithJwt_ReturnsSub() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("cognito-sub-1234");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(jwt);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        assertEquals("cognito-sub-1234", SecurityUtils.getCurrentUserSub());
    }

    @Test
    @DisplayName("isSameUser matches by database UUID")
    public void testIsSameUser_MatchesById() {
        UUID id = UUID.randomUUID();
        Customer user1 = Customer.builder().id(id).email("a@test.com").build();
        Customer user2 = Customer.builder().id(id).email("b@test.com").build();

        assertTrue(SecurityUtils.isSameUser(user1, user2, null, null));
    }

    @Test
    @DisplayName("isSameUser matches by cognitoId")
    public void testIsSameUser_MatchesByCognitoId() {
        Customer user = Customer.builder().cognitoId("sub-xyz").email("user@test.com").build();

        assertTrue(SecurityUtils.isSameUser(user, null, "sub-xyz", null));
        assertFalse(SecurityUtils.isSameUser(user, null, "other-sub", null));
    }

    @Test
    @DisplayName("isSameUser matches by email fallback")
    public void testIsSameUser_MatchesByEmailFallback() {
        Owner owner = Owner.builder().email("bar@test.com").build();

        assertTrue(SecurityUtils.isSameUser(owner, null, null, "bar@test.com"));
        assertTrue(SecurityUtils.isSameUser(owner, null, null, "BAR@TEST.COM"));
        assertFalse(SecurityUtils.isSameUser(owner, null, null, "other@test.com"));
    }

    @Test
    @DisplayName("assertUserMatchesCurrentSub allows matching sub")
    public void testAssertUserMatchesCurrentSub_Match_Succeeds() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("sub-matching");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(jwt);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        Customer user = Customer.builder().cognitoId("sub-matching").email("u@test.com").build();

        assertDoesNotThrow(() -> SecurityUtils.assertUserMatchesCurrentSub(user));
    }

    @Test
    @DisplayName("assertUserMatchesCurrentSub throws AccessDeniedException on sub mismatch")
    public void testAssertUserMatchesCurrentSub_Mismatch_ThrowsAccessDenied() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("attacker-sub");

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(jwt);

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);

        Customer victim = Customer.builder().cognitoId("victim-sub").email("victim@test.com").build();

        AccessDeniedException ex = assertThrows(AccessDeniedException.class,
                () -> SecurityUtils.assertUserMatchesCurrentSub(victim));
        assertTrue(ex.getMessage().contains("Token subject does not match user identity"));
    }
}
