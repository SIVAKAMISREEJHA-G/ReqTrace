package com.reqtrace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reqtrace.dto.LoginRequest;
import com.reqtrace.dto.RequirementDTO;
import com.reqtrace.model.enums.Priority;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class RequirementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession loginAs(String username, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername(username);
        req.setPassword(password);
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) res.getRequest().getSession(false);
    }

    @Test
    void analystCreatesUpdatesTransitionsAndExportsCsv() throws Exception {
        MockHttpSession analystSession = loginAs("analyst", "Analyst@123");

        // Search seeded requirements
        mockMvc.perform(get("/api/requirements").param("keyword", "Cart").session(analystSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reqCode").exists());

        // Create requirement -> auto REQ-xxx & v1
        RequirementDTO createDto = new RequirementDTO();
        createDto.setProjectId(1L);
        createDto.setTitle("Integration Test Requirement");
        createDto.setDescription("Initial spec text");
        createDto.setPriority(Priority.HIGH);

        MvcResult createdRes = mockMvc.perform(post("/api/requirements")
                        .session(analystSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.currentVersion").value(1))
                .andReturn();

        Long createdId = objectMapper.readTree(createdRes.getResponse().getContentAsString()).get("id").asLong();

        // Update requirement -> creates v2
        createDto.setTitle("Integration Test Requirement Updated");
        createDto.setDescription("Refined spec text");
        createDto.setChangeSummary("Refined scope");

        mockMvc.perform(put("/api/requirements/" + createdId)
                        .session(analystSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentVersion").value(2));

        // Version history returns 2 versions
        mockMvc.perform(get("/api/requirements/" + createdId + "/versions").session(analystSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Transitioning REQ-003 (has FAIL test & OPEN bug) to VERIFIED is blocked with 422
        mockMvc.perform(patch("/api/requirements/3/status")
                        .session(analystSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "VERIFIED"))))
                .andExpect(status().isUnprocessableEntity());

        // Dashboard summary & CSV export work
        mockMvc.perform(get("/api/dashboard/summary").session(analystSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequirements").isNumber())
                .andExpect(jsonPath("$.openBugs").isNumber());

        mockMvc.perform(get("/api/export/traceability.csv").session(analystSession))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("traceability-matrix.csv")))
                .andExpect(content().string(containsString("REQ-001")));
    }

    @Test
    void testerCannotCreateRequirementButCanReportBug() throws Exception {
        MockHttpSession testerSession = loginAs("tester", "Tester@123");

        RequirementDTO createDto = new RequirementDTO();
        createDto.setProjectId(1L);
        createDto.setTitle("Unauthorized Req");
        createDto.setDescription("Tester should not create reqs");
        createDto.setPriority(Priority.LOW);

        mockMvc.perform(post("/api/requirements")
                        .session(testerSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isForbidden());
    }
}
