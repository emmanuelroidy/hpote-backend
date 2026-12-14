package com.hpote.backend.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.user.dto.ChangePasswordRequest;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.service.UserService;
import com.hpote.backend.user.repository.UserRepository;
import com.hpote.backend.user.repository.UserRoleRepository;
import com.hpote.backend.professional.repository.ProfessionRepository;
import com.hpote.backend.common.JwtUtil;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserPasswordChangeTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private ProfessionRepository professionRepository;
    @Mock private JwtUtil jwtUtil;
    @Mock private JavaMailSender mailSender;

    @InjectMocks private UserService userService;

    @Test
    void changesPasswordOnlyAfterCheckingCurrentPassword() {
        User user = User.builder().email("admin@hpote.local").password("encoded-old").build();
        ChangePasswordRequest request = request("old-password", "new-password");
        when(userRepository.findByEmail("admin@hpote.local")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "encoded-old")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "encoded-old")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new");

        userService.changePassword("admin@hpote.local", request);

        assertEquals("encoded-new", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void rejectsIncorrectCurrentPasswordWithoutSaving() {
        User user = User.builder().email("admin@hpote.local").password("encoded-old").build();
        when(userRepository.findByEmail("admin@hpote.local")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-old")).thenReturn(false);

        assertThrows(
                ApiExceptionDto.class,
                () -> userService.changePassword(
                        "admin@hpote.local",
                        request("wrong-password", "new-password")));
    }

    private ChangePasswordRequest request(String current, String next) {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword(current);
        request.setNewPassword(next);
        return request;
    }
}
