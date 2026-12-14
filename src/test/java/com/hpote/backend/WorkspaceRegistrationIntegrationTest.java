package com.hpote.backend;

import com.hpote.backend.professional.repository.ProfessionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WorkspaceRegistrationIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ProfessionRepository professions;

    @Test
    void oneAccountCanActivateBusinessTransportAndProfessionalWorkspaces() throws Exception {
        String suffix = Long.toString(System.nanoTime());
        String email = "workspace-" + suffix + "@example.test";
        String phone = "255" + suffix.substring(Math.max(0, suffix.length() - 9));

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Workspace user","phone":"%s","email":"%s","password":"SecurePass123","role":"NORMAL"}
                    """.formatted(phone,email)))
            .andExpect(status().isOk());

        String login = mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"%s","password":"SecurePass123"}
                    """.formatted(email)))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        String token = com.jayway.jsonpath.JsonPath.read(login,"$.data.token");
        String authorization = "Bearer " + token;

        mockMvc.perform(post("/api/v1/businesses")
                .header("Authorization",authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Workspace shop","description":"Test business"}
                    """))
            .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/transport-providers/me")
                .header("Authorization",authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Workspace transport"}
                    """))
            .andExpect(status().isOk());

        String professionId=professions.findAll().stream()
                .filter(profession -> Boolean.TRUE.equals(profession.getIsActive()))
                .findFirst().orElseThrow().getId();
        mockMvc.perform(post("/api/v1/service-providers/me")
                .header("Authorization",authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"professionIds":["%s"]}
                    """.formatted(professionId)))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me/workspaces")
                .header("Authorization",authorization))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].type",hasItems("PERSONAL","BUSINESS","TRANSPORT","PROFESSIONAL")));
    }
}
