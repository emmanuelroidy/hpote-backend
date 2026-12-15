package com.hpote.backend.user.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import com.hpote.backend.common.BaseEntity;
import com.hpote.backend.professional.models.Profession;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;
import java.util.HashSet;
import java.util.TreeSet;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String phone;

    @Column(unique = true)
    private String email;

    private String password;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private UserRole role;

    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_secondary_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<UserRole> additionalRoles = new HashSet<>();

    private String profilePhoto;

    private Double rating = 0.0;

    @Builder.Default
    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean enabled = true;

    private String resetOtp;
    private LocalDateTime otpExpiryTime;

    @Builder.Default
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean phoneVerified = false;

    @ManyToMany
    @JoinTable(
        name = "user_professions",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "profession_id")
    )
    private Set<Profession> professions = new HashSet<>();

    public boolean hasRole(String roleName) {
        return roleName != null
                && ((role != null && roleName.equalsIgnoreCase(role.getName()))
                    || (additionalRoles != null && additionalRoles.stream()
                        .anyMatch(item -> roleName.equalsIgnoreCase(item.getName()))));
    }

    public void addRole(UserRole roleToAdd) {
        if (roleToAdd == null) return;
        if ("ADMIN".equalsIgnoreCase(roleToAdd.getName()) && !hasRole("ADMIN")) {
            throw new IllegalArgumentException("Administrator role cannot be granted through a workspace");
        }
        if (additionalRoles == null) additionalRoles = new HashSet<>();
        if (!hasRole(roleToAdd.getName())) additionalRoles.add(roleToAdd);
    }

    public Set<String> getRoleNames() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (role != null && role.getName() != null) names.add(role.getName());
        if (additionalRoles != null) {
            additionalRoles.stream().map(UserRole::getName).filter(name -> name != null).forEach(names::add);
        }
        return names;
    }
}
