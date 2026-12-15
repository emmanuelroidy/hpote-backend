package com.hpote.backend.user.dto;

import com.hpote.backend.user.model.User;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserView {
    String id;
    LocalDateTime createdAt;
    String name;
    String phone;
    String email;
    String role;
    Set<String> roles;
    String profilePhoto;
    Double rating;
    Set<String> professionIds;
    Set<String> professions;
    boolean enabled;
    boolean phoneVerified;

    public static UserView from(User user) {
        return UserView.builder()
                .id(user.getId())
                .createdAt(user.getCreatedAt())
                .name(user.getName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .role(user.getRole().getName())
                .roles(user.getRoleNames())
                .profilePhoto(user.getProfilePhoto())
                .rating(user.getRating())
                .enabled(user.isEnabled())
                .phoneVerified(user.isPhoneVerified())
                .professionIds(user.getProfessions().stream()
                        .map(profession -> profession.getId())
                        .collect(Collectors.toSet()))
                .professions(user.getProfessions().stream()
                        .map(profession -> profession.getName())
                        .collect(Collectors.toSet()))
                .build();
    }
}
