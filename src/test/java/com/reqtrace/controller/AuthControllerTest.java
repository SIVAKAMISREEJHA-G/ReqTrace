package com.reqtrace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reqtrace.dto.LoginRequest;
import com.reqtrace.dto.RegisterRequest;
import com.reqtrace.model.enums.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginAndRoleAccessWorks() throws Exception {
        // Unauthenticated request to protected endpoint returns 401
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());

        // Login as seeded analyst
        LoginRequest analystLogin = new LoginRequest();
        analystLogin.setUsername("analyst");
        analystLogin.setPassword("Analyst@123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(analystLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("analyst"))
                .andExpect(jsonPath("$.role").value("ANALYST"))
                .andReturn();

        MockHttpSession analystSession = (MockHttpSession) loginResult.getRequest().getSession(false);

        // Analyst cannot access ADMIN-only /api/users
        mockMvc.perform(get("/api/users").session(analystSession))
                .andExpect(status().isForbidden());

        // Login as seeded admin
        LoginRequest adminLogin = new LoginRequest();
        adminLogin.setUsername("admin");
        adminLogin.setPassword("Admin@123");

        MvcResult adminResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) adminResult.getRequest().getSession(false);

        mockMvc.perform(get("/api/users").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));
    }

    @Test
    void registerBlocksAdminSelfRegistrationAndCreatesTester() throws Exception {
        RegisterRequest adminAttempt = new RegisterRequest();
        adminAttempt.setUsername("rogueadmin");
        adminAttempt.setEmail("rogue@reqtrace.io");
        adminAttempt.setPassword("Secret@123");
        adminAttempt.setFullName("Rogue User");
        adminAttempt.setRole(Role.ADMIN);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminAttempt)))
                .andExpect(status().isBadRequest());

        RegisterRequest validReg = new RegisterRequest();
        validReg.setUsername("qa_lead");
        validReg.setEmail("qalead@reqtrace.io");
        validReg.setPassword("Secret@123");
        validReg.setFullName("QA Lead");
        validReg.setRole(Role.TESTER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validReg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("qa_lead"))
                .andExpect(jsonPath("$.role").value("TESTER"));
    }
}
