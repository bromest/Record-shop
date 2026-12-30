package org.yearup.controllers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.yearup.models.User;
import org.yearup.models.authentication.RegisterUserDto;
import org.yearup.security.jwt.TokenProvider;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests verifying role assignment rules on {@link AuthenticationController#register(RegisterUserDto)}.
 */
class AuthenticationControllerTest
{
    private UserService userService;
    private ProfileService profileService;
    private AuthenticationController controller;

    /**
     * Initializes mocked dependencies and a fresh controller before each test.
     */
    @BeforeEach
    void setUp()
    {
        TokenProvider tokenProvider = mock(TokenProvider.class);
        AuthenticationManager authManager = mock(AuthenticationManager.class);
        userService = mock(UserService.class);
        profileService = mock(ProfileService.class);

        when(userService.exists(any())).thenReturn(false);
        when(userService.create(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42);
            return u;
        });

        controller = new AuthenticationController(tokenProvider, authManager, userService, profileService);
    }

    /**
     * Clears security context after each test so authentication state never leaks.
     */
    @AfterEach
    void tearDown()
    {
        SecurityContextHolder.clearContext();
    }

    /**
     * Builds a valid registration payload requesting the supplied role.
     *
     * @param username desired username
     * @param role requested role
     * @return populated {@link RegisterUserDto}
     */
    private RegisterUserDto buildRequest(String username, String role)
    {
        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername(username);
        dto.setPassword("secret");
        dto.setConfirmPassword("secret");
        dto.setRole(role);
        return dto;
    }

    /**
     * Ensures anonymous callers requesting {@code ADMIN} are always registered as {@code USER}.
     */
    @Test
    void register_anonymousRequestingAdmin_defaultsToUser()
    {
        SecurityContextHolder.clearContext();

        controller.register(buildRequest("newguy", "ADMIN"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).create(captor.capture());
        assertEquals("ROLE_USER", captor.getValue().getRole());
    }

    /**
     * Ensures authenticated non-admin callers requesting {@code ADMIN} are always registered as {@code USER}.
     */
    @Test
    void register_regularUserRequestingAdmin_defaultsToUser()
    {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("bob", "pw", List.of(new SimpleGrantedAuthority("ROLE_USER")))
        );

        controller.register(buildRequest("sneaky", "ADMIN"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).create(captor.capture());
        assertEquals("ROLE_USER", captor.getValue().getRole());
    }

    /**
     * Ensures authenticated admin callers may explicitly assign the {@code ADMIN} role.
     */
    @Test
    void register_adminRequestingAdmin_assignsAdmin()
    {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "pw", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
        );

        controller.register(buildRequest("manager2", "ADMIN"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).create(captor.capture());
        assertEquals("ROLE_ADMIN", captor.getValue().getRole());
    }
}
