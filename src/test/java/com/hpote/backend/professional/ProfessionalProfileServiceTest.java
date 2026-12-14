package com.hpote.backend.professional;

import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.professional.models.Profession;
import com.hpote.backend.professional.repository.ProfessionRepository;
import com.hpote.backend.professional.repository.ProfessionalRepository;
import com.hpote.backend.professional.service.ProfessionalProfileService;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.model.UserRole;
import com.hpote.backend.user.repository.UserRepository;
import com.hpote.backend.user.service.UserService;
import com.hpote.backend.professional.models.ProfessionalProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfessionalProfileServiceTest {
 @Mock UserRepository users;
 @Mock ProfessionRepository professions;
 @Mock ProfessionalRepository profiles;
 @Mock UserService userService;
 @InjectMocks ProfessionalProfileService service;

 @Test void providerCanAddActiveSkill() {
  User user=User.builder().name("Fundi").phone("255700").build();
  user.setId("u1");
  user.setRole(UserRole.builder().name("PROFESSIONAL").build());
  user.setProfessions(new HashSet<>());
  Profession profession=Profession.builder().name("Mechanic").isActive(true).build();
  profession.setId("p1");
  when(users.findByPhone("provider")).thenReturn(Optional.of(user));
  when(professions.findById("p1")).thenReturn(Optional.of(profession));

  Profession result=service.addSkill("provider","p1");

  assertEquals("p1",result.getId());
  assertTrue(user.getProfessions().contains(profession));
  verify(users).save(user);
 }

 @Test void inactiveSkillIsRejected() {
  User user=User.builder().name("Fundi").phone("255700").build();
  user.setId("u1");
  user.setRole(UserRole.builder().name("PROFESSIONAL").build());
  Profession profession=Profession.builder().name("Mechanic").isActive(false).build();
  profession.setId("p1");
  when(users.findByPhone("provider")).thenReturn(Optional.of(user));
  when(professions.findById("p1")).thenReturn(Optional.of(profession));

  assertThrows(ApiExceptionDto.class, () -> service.addSkill("provider","p1"));
 }

 @Test void existingCustomerCanRegisterAsProviderWithAdminManagedProfession() {
  User user=User.builder().name("Customer").phone("255700").build();
  user.setId("u1");
  user.setRole(UserRole.builder().name("NORMAL").build());
  Profession profession=Profession.builder().name("Mechanic").isActive(true).build();
  profession.setId("p1");
  UserRole professionalRole=UserRole.builder().name("PROFESSIONAL").build();
  when(users.findByPhone("customer")).thenReturn(Optional.of(user));
  when(professions.findAllById(java.util.Set.of("p1"))).thenReturn(java.util.List.of(profession));
  when(profiles.findByUserId("u1")).thenReturn(Optional.empty());
  when(profiles.save(any(ProfessionalProfile.class))).thenAnswer(call -> call.getArgument(0));
  when(userService.assignWorkspaceRole(user,"PROFESSIONAL")).thenAnswer(call -> {
   user.addRole(professionalRole);
   return user;
  });

  var profile=service.registerProvider("customer",java.util.List.of("p1"));

  assertTrue(user.hasRole("PROFESSIONAL"));
  assertEquals("p1",profile.getProfessionId());
  assertFalse(profile.getIsAvailable());
  verify(userService).assignWorkspaceRole(user,"PROFESSIONAL");
 }
}
