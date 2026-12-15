package com.hpote.backend.user.service;

import com.hpote.backend.common.JwtUtil;
import com.hpote.backend.professional.models.Profession;
import com.hpote.backend.user.dto.UserRegisterRequest;
import com.hpote.backend.user.dto.ChangePasswordRequest;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.security.SecureRandom;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hpote.backend.user.model.User;
import com.hpote.backend.user.model.UserRole;
import com.hpote.backend.user.repository.UserRepository;
import com.hpote.backend.user.repository.UserRoleRepository;
import com.hpote.backend.professional.repository.ProfessionRepository;
import com.hpote.backend.user.dto.LoginResponse;
import com.hpote.backend.user.dto.LoginRequest;
import com.hpote.backend.user.dto.UpdateProfileRequest;
import com.hpote.backend.user.dto.UpdateProfileResponse;
import com.hpote.backend.user.dto.UserView;
import com.hpote.backend.common.ApiExceptionDto;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;
    private final ProfessionRepository professionRepository;
    private final JwtUtil jwtUtil;
    private final JavaMailSender mailSender;

    // ================= REGISTER =================
    @Transactional
    public User registerUser(UserRegisterRequest request) {

        if (userRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new ApiExceptionDto("Phone already registered");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ApiExceptionDto("Email already registered");
        }

        Set<Profession> professions = new HashSet<>();

        UserRole role = userRoleRepository
                .findByName(request.getRole().toUpperCase())
                .orElseThrow(() -> new ApiExceptionDto("Role not found: " + request.getRole()));
        if (!Set.of("NORMAL", "PROFESSIONAL", "BUSINESS_OWNER", "TRANSPORT_PROVIDER")
                .contains(role.getName().toUpperCase())) {
            throw new ApiExceptionDto("This role cannot be assigned through public registration");
        }

        if ("PROFESSIONAL".equalsIgnoreCase(role.getName())) {

            if (request.getProfessionIds() == null || request.getProfessionIds().isEmpty()) {
                throw new ApiExceptionDto("Professional user must have at least one profession");
            }

            Set<String> professionIdStrings = new HashSet<>();
            for (UUID id : request.getProfessionIds()) {
                professionIdStrings.add(String.valueOf(id));
            }
            if (professionIdStrings.size() != request.getProfessionIds().size()) {
                throw new ApiExceptionDto("Duplicate profession IDs are not allowed");
            }

            professions = new HashSet<>(
                    professionRepository.findAllById(professionIdStrings));

            if (professions.size() != professionIdStrings.size()
                    || professions.stream().anyMatch(profession -> !Boolean.TRUE.equals(profession.getIsActive()))) {
                throw new ApiExceptionDto("Invalid profession IDs");
            }
        }

        User user = User.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .professions(professions)
                .rating(0.0)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User assignWorkspaceRole(User user, String roleName) {
        UserRole role = userRoleRepository.findByName(roleName)
                .orElseThrow(() -> new ApiExceptionDto("Role not found: " + roleName));
        if ("ADMIN".equalsIgnoreCase(role.getName())) {
            throw new ApiExceptionDto("Administrator access cannot be granted through a workspace");
        }
        if (user.hasRole("ADMIN")) {
            throw new ApiExceptionDto("Administrator accounts cannot register as commerce providers");
        }
        user.addRole(role);
        return userRepository.save(user);
    }

    @Transactional
    public UpdateProfileResponse updateProfile(String currentUsername, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(currentUsername)
                .or(() -> userRepository.findByPhone(currentUsername))
                .orElseThrow(() -> new ApiExceptionDto("Account not found"));

        if (user.hasRole("PROFESSIONAL")) {
            List<UUID> requestedIds = request.professionIds();
            if (requestedIds == null || requestedIds.isEmpty()) {
                throw new ApiExceptionDto("A professional must keep at least one profession");
            }
            Set<String> professionIds = requestedIds.stream()
                    .map(UUID::toString)
                    .collect(Collectors.toSet());
            if (professionIds.size() != requestedIds.size()) {
                throw new ApiExceptionDto("Duplicate profession IDs are not allowed");
            }
            Set<Profession> professions = new HashSet<>(professionRepository.findAllById(professionIds));
            if (professions.size() != professionIds.size()
                    || professions.stream().anyMatch(profession -> !Boolean.TRUE.equals(profession.getIsActive()))) {
                throw new ApiExceptionDto("Invalid profession IDs");
            }
            user.setProfessions(professions);
        }

        user.setName(request.name().trim());
        user.setProfilePhoto(request.profilePhoto() == null || request.profilePhoto().isBlank()
                ? null
                : request.profilePhoto().trim());
        User savedUser = userRepository.save(user);
        return new UpdateProfileResponse(UserView.from(savedUser), jwtUtil.generateToken(savedUser));
    }

    // ================= LOGIN =================
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getUsername())
                .or(() -> userRepository.findByPhone(request.getUsername()))
                .orElseThrow(() ->
                        new ApiExceptionDto("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiExceptionDto("Invalid credentials");
        }
        if (!user.isEnabled()) {
            throw new ApiExceptionDto("Account is blocked");
        }

        String token = jwtUtil.generateToken(user);

        return LoginResponse.builder()
                .token(token)
                .userId(UUID.fromString(user.getId()))
                .name(user.getName())
                .role(user.getRole().getName())
                .roles(user.getRoleNames())
                .build();
    }

    // ================= FORGOT PASSWORD =================
    public void forgotPassword(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiExceptionDto("User not found with this email"));

        String otp = String.valueOf(SECURE_RANDOM.nextInt(900000) + 100000);

        user.setResetOtp(passwordEncoder.encode(otp));
        user.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10));

        userRepository.save(user);

        sendOtpEmail(user.getEmail(), otp);
    }

    private void sendOtpEmail(String email, String otp) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("HpOtE Password Reset OTP");
            message.setText(
                    "Hello,\n\n" +
                    "Your OTP for password reset is: " + otp + "\n\n" +
                    "This OTP is valid for 10 minutes.\n\n" +
                    "HpOtE Team"
            );

            mailSender.send(message);

        } catch (MailException e) {
            throw new ApiExceptionDto("Failed to send OTP email");
        }
    }

    // ================= RESET PASSWORD =================
    public void resetPassword(String email, String otp, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiExceptionDto("User not found with this email"));

        if (user.getResetOtp() == null || !passwordEncoder.matches(otp, user.getResetOtp())) {
            throw new ApiExceptionDto("Invalid OTP");
        }

        if (user.getOtpExpiryTime() == null ||
                user.getOtpExpiryTime().isBefore(LocalDateTime.now())) {
            throw new ApiExceptionDto("OTP expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetOtp(null);
        user.setOtpExpiryTime(null);

        userRepository.save(user);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(username)
                .or(() -> userRepository.findByPhone(username))
                .orElseThrow(() -> new ApiExceptionDto("Account not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new ApiExceptionDto("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new ApiExceptionDto("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // ================= GET USER =================
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiExceptionDto("User not found with id: " + id));
    }

    // ================= GET ALL USERS =================
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ================= PHONE OTP VERIFICATION =================
    @Transactional
    public void verifyPhoneOtp(String phone, String otp) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new ApiExceptionDto("Account not found with this phone number"));
        if (user.getResetOtp() == null || !passwordEncoder.matches(otp, user.getResetOtp())) {
            throw new ApiExceptionDto("Invalid OTP");
        }
        if (user.getOtpExpiryTime() == null || user.getOtpExpiryTime().isBefore(java.time.LocalDateTime.now())) {
            throw new ApiExceptionDto("OTP expired");
        }
        user.setPhoneVerified(true);
        user.setResetOtp(null);
        user.setOtpExpiryTime(null);
        userRepository.save(user);
    }

    // ================= TOKEN REFRESH =================
    public String rotateRefreshToken(String refreshToken) {
        // In a production system this would validate a stored refresh token.
        // For the baseline, issue a new access token from the presented refresh token.
        String email = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .or(() -> userRepository.findByPhone(email))
                .orElseThrow(() -> new ApiExceptionDto("Invalid refresh token"));
        if (!user.isEnabled()) {
            throw new ApiExceptionDto("Account is blocked");
        }
        return jwtUtil.generateToken(user);
    }

    // ================= SESSION REVOCATION =================
    @Transactional
    public void revokeSession(String username) {
        User user = userRepository.findByEmail(username)
                .or(() -> userRepository.findByPhone(username))
                .orElseThrow(() -> new ApiExceptionDto("Account not found"));
        // Stateless JWT: revocation is handled client-side by clearing stored tokens.
        // Server-side record could be extended with a token blacklist table.
    }

}