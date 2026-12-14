package com.hpote.backend.professional.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.professional.dto.ProfessionalProfileRequest;
import com.hpote.backend.professional.dto.ProfessionalProfileView;
import com.hpote.backend.professional.models.ProfessionalProfile;
import com.hpote.backend.professional.models.Profession;
import com.hpote.backend.professional.repository.ProfessionalRepository;
import com.hpote.backend.professional.repository.ProfessionRepository;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.repository.UserRepository;
import com.hpote.backend.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfessionalProfileService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final ProfessionRepository professionRepository;
    private final ProfessionalRepository professionalRepository;

    @Transactional
    public ProfessionalProfileView registerProvider(String username, java.util.List<String> professionIds) {
        User user = userRepository.findByEmail(username)
                .or(() -> userRepository.findByPhone(username))
                .orElseThrow(() -> new ApiExceptionDto("Authenticated user not found"));
        if (user.getRole() != null && "ADMIN".equalsIgnoreCase(user.getRole().getName())) {
            throw new ApiExceptionDto("Administrator accounts cannot register as service providers");
        }
        if (professionIds == null || professionIds.isEmpty()) {
            throw new ApiExceptionDto("Select at least one active profession");
        }
        java.util.Set<String> ids = new java.util.HashSet<>(professionIds);
        if (ids.size() != professionIds.size()) {
            throw new ApiExceptionDto("Duplicate professions are not allowed");
        }
        java.util.List<Profession> selected = professionRepository.findAllById(ids).stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .toList();
        if (selected.size() != ids.size()) {
            throw new ApiExceptionDto("One or more selected professions are inactive or unavailable");
        }
        if (user.getProfessions() == null) {
            user.setProfessions(new java.util.HashSet<>());
        }
        user.getProfessions().addAll(selected);
        userService.assignWorkspaceRole(user, "PROFESSIONAL");

        Profession primaryProfession = selected.get(0);
        ProfessionalProfile profile = professionalRepository.findByUserId(user.getId())
                .orElseGet(() -> ProfessionalProfile.builder()
                        .user(user)
                        .profession(primaryProfession)
                        .isAvailable(false)
                        .isVerified(false)
                        .build());
        return ProfessionalProfileView.from(professionalRepository.save(profile));
    }

    @Transactional
    public ProfessionalProfileView updateProfile(String username, ProfessionalProfileRequest input) {
        User user = userRepository.findByEmail(username)
                .or(() -> userRepository.findByPhone(username))
                .orElseThrow(() -> new ApiExceptionDto("Authenticated user not found"));
        if (!user.hasRole("PROFESSIONAL")) {
            throw new ApiExceptionDto("A professional account is required");
        }

        Profession profession = professionRepository.findById(input.getProfessionId())
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .orElseThrow(() -> new ApiExceptionDto("Profession not found or inactive"));
        boolean ownsProfession = user.getProfessions().stream()
                .anyMatch(owned -> owned.getId().equals(profession.getId()));
        if (!ownsProfession) {
            throw new ApiExceptionDto("You can only select a profession assigned to your account");
        }

        ProfessionalProfile profile = professionalRepository.findByUserId(user.getId())
                .orElseGet(() -> ProfessionalProfile.builder()
                        .user(user)
                        .isVerified(false)
                        .build());
        profile.setProfession(profession);
        profile.setLatitude(input.getLatitude());
        profile.setLongitude(input.getLongitude());
        profile.setServiceRadiusKm(input.getServiceRadiusKm());
        profile.setIsAvailable(input.getIsAvailable() == null || input.getIsAvailable());

        return ProfessionalProfileView.from(professionalRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public ProfessionalProfileView getMyProfile(String username) {
        User user = userRepository.findByEmail(username)
                .or(() -> userRepository.findByPhone(username))
                .orElseThrow(() -> new ApiExceptionDto("Authenticated user not found"));
        return professionalRepository.findByUserId(user.getId())
                .map(ProfessionalProfileView::from)
                .orElseThrow(() -> new ApiExceptionDto("Professional profile not found"));
    }

    @Transactional
    public Profession addSkill(String username, String professionId) {
        User user = userRepository.findByEmail(username)
                .or(() -> userRepository.findByPhone(username))
                .orElseThrow(() -> new ApiExceptionDto("Authenticated user not found"));
        if (!user.hasRole("PROFESSIONAL")) {
            throw new ApiExceptionDto("A professional account is required");
        }
        Profession profession = professionRepository.findById(professionId)
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .orElseThrow(() -> new ApiExceptionDto("Profession not found or inactive"));
        if (user.getProfessions() == null) {
            user.setProfessions(new java.util.HashSet<>());
        }
        if (!user.getProfessions().add(profession)) {
            throw new ApiExceptionDto("Skill is already assigned");
        }
        userRepository.save(user);
        return profession;
    }
}
