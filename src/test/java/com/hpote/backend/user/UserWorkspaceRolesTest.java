package com.hpote.backend.user;

import com.hpote.backend.user.model.User;
import com.hpote.backend.user.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserWorkspaceRolesTest {
    @Test
    void userCanRetainMultipleWorkspaceRolesWithoutChangingPrimaryRole() {
        User user = User.builder()
                .role(UserRole.builder().name("NORMAL").build())
                .build();

        user.addRole(UserRole.builder().name("BUSINESS_OWNER").build());
        user.addRole(UserRole.builder().name("TRANSPORT_PROVIDER").build());

        assertEquals("NORMAL", user.getRole().getName());
        assertTrue(user.hasRole("business_owner"));
        assertTrue(user.hasRole("TRANSPORT_PROVIDER"));
        assertEquals(
                java.util.Set.of("NORMAL", "BUSINESS_OWNER", "TRANSPORT_PROVIDER"),
                user.getRoleNames());
    }

    @Test
    void administratorRoleCannotBeAddedToNonAdministratorWorkspace() {
        User user = User.builder()
                .role(UserRole.builder().name("NORMAL").build())
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> user.addRole(UserRole.builder().name("ADMIN").build()));
        assertFalse(user.hasRole("ADMIN"));
    }
}
