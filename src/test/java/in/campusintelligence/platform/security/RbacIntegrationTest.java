package in.campusintelligence.platform.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:rbac-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.h2.console.enabled=false",
        "app.demo-data.enabled=true",
        "app.security.seed-demo-users=true",
        "app.security.jwt-secret=CampusOS-test-only-secret-not-for-deployment-2026",
        "app.security.demo-admin-email=test-admin@example.invalid",
        "app.security.demo-admin-password=test-admin-password-2026",
        "app.security.demo-recruiter-email=test-recruiter@example.invalid",
        "app.security.demo-recruiter-password=test-recruiter-password-2026",
        "app.security.demo-student-password=test-student-password-2026"
})
@AutoConfigureMockMvc
class RbacIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private String token(String email, String password) throws Exception {
        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new AuthDtos.LoginRequest(email, password))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode json = mapper.readTree(response);
        return json.get("accessToken").asText();
    }

    @Test void unauthenticatedRequestsAreRejected() throws Exception {
        mvc.perform(get("/api/students")).andExpect(status().isUnauthorized());
    }

    @Test void invalidCredentialsReturnUnauthorized() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new AuthDtos.LoginRequest("test-admin@example.invalid", "wrong-password"))))
                .andExpect(status().isUnauthorized());
    }

    @Test void adminCanReadStudentDirectory() throws Exception {
        String token = token("test-admin@example.invalid", "test-admin-password-2026");
        mvc.perform(get("/api/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test void onlyAdminCanExportApplicationReport() throws Exception {
        String adminToken = token("test-admin@example.invalid", "test-admin-password-2026");
        String csv = mvc.perform(get("/api/admin/reports/applications.csv")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(csv).startsWith("application_id,student_name,drive,company,role,status,applied_at");

        String studentToken = token("aarav.kumar@example.edu", "test-student-password-2026");
        mvc.perform(get("/api/admin/reports/applications.csv")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test void studentCannotReadStudentDirectoryButCanReadOwnProfile() throws Exception {
        String token = token("aarav.kumar@example.edu", "test-student-password-2026");
        mvc.perform(get("/api/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/students/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(get("/api/students/2").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test void studentCanUpdateOnlySelfServiceProfileFields() throws Exception {
        String token = token("aarav.kumar@example.edu", "test-student-password-2026");
        mvc.perform(patch("/api/students/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Aarav Updated\",\"skills\":[\"Java\",\"Accessibility\"]}"))
                .andExpect(status().isOk());

        String response = mvc.perform(get("/api/students/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode profile = mapper.readTree(response);
        assertThat(profile.get("name").asText()).isEqualTo("Aarav Updated");
        assertThat(profile.get("cgpa").asDouble()).isEqualTo(8.7);
        assertThat(profile.get("graduationYear").asInt()).isEqualTo(2027);
        assertThat(profile.get("verified").asBoolean()).isTrue();
        assertThat(profile.get("skills").toString()).contains("Accessibility");

        mvc.perform(put("/api/students/2")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Attempted update\",\"email\":\"attempt@example.edu\",\"branch\":\"CSE\",\"cgpa\":8.0,\"graduationYear\":2027,\"skills\":[\"Java\"],\"initialPassword\":\"TempPass123!\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void studentCannotChangeApplicationStatusOrCreateCompanies() throws Exception {
        String token = token("aarav.kumar@example.edu", "test-student-password-2026");
        mvc.perform(patch("/api/applications/1/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHORTLISTED\",\"note\":\"test\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/companies")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Forbidden Co\",\"industry\":\"IT\",\"location\":\"Mysuru\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void studentApplicationUsesAuthenticatedStudentIdentity() throws Exception {
        String token = token("aarav.kumar@example.edu", "test-student-password-2026");
        String response = mvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":4,\"studentId\":2}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode json = mapper.readTree(response);
        assertThat(json.get("studentId").asLong()).isEqualTo(1L);
        assertThat(json.get("status").asText()).isEqualTo("APPLIED");

        String ownApplications = mvc.perform(get("/api/applications").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        for (JsonNode row : mapper.readTree(ownApplications)) assertThat(row.get("studentId").asLong()).isEqualTo(1L);
    }

    @Test void studentCannotApplyBeforeDriveOpens() throws Exception {
        String token = token("aarav.kumar@example.edu", "test-student-password-2026");
        mvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driveId\":8}"))
                .andExpect(status().isBadRequest());
    }

    @Test void recruiterCannotCreateStudentRecordsOrChangeApplicationStages() throws Exception {
        String token = token("test-recruiter@example.invalid", "test-recruiter-password-2026");
        mvc.perform(post("/api/students")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New Student\",\"email\":\"new.student@example.edu\",\"branch\":\"CSE\",\"cgpa\":8.1,\"graduationYear\":2027,\"skills\":[\"Java\"],\"resumeScore\":80,\"verified\":true,\"initialPassword\":\"TempPass123!\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/applications/1/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\",\"note\":\"not allowed\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void recruiterCanManageOnlyItsOwnCompanyDrives() throws Exception {
        String token = token("test-recruiter@example.invalid", "test-recruiter-password-2026");
        String payload = "{\"title\":\"Recruiter Test Drive\",\"companyId\":1,\"role\":\"Backend Engineer\",\"packageLpa\":8.5,\"minCgpa\":7.0,\"eligibleBranches\":[\"CSE\"],\"requiredSkills\":[\"Java\"],\"deadline\":\"2030-12-31\",\"description\":\"RBAC test\"}";
        mvc.perform(post("/api/drives").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());

        String foreignCompanyPayload = payload.replace("\"companyId\":1", "\"companyId\":2");
        mvc.perform(post("/api/drives").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(foreignCompanyPayload))
                .andExpect(status().isForbidden());
    }

    @Test void adminSoftDeleteArchivesCompanyWithoutRemovingHistory() throws Exception {
        String token = token("test-admin@example.invalid", "test-admin-password-2026");
        String created = mvc.perform(post("/api/companies").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Archive Test Company\",\"industry\":\"Technology\",\"location\":\"Mysuru\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(created).get("id").asLong();
        mvc.perform(delete("/api/companies/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        String activeCompanies = mvc.perform(get("/api/companies").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(activeCompanies).doesNotContain("Archive Test Company");
    }

    @Test void recruiterCanUpdateOnlyLinkedCompanyProfileWithoutChangingApproval() throws Exception {
        String recruiterToken = token("test-recruiter@example.invalid", "test-recruiter-password-2026");
        String response = mvc.perform(patch("/api/companies/me")
                        .header("Authorization", "Bearer " + recruiterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Vertex Labs Updated\",\"industry\":\"Technology\",\"location\":\"Mysuru\",\"website\":\"https://vertex.example\",\"description\":\"Updated company profile\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode updated = mapper.readTree(response);
        assertThat(updated.get("id").asLong()).isEqualTo(1L);
        assertThat(updated.get("name").asText()).isEqualTo("Vertex Labs Updated");
        assertThat(updated.get("approvalStatus").asText()).isEqualTo("APPROVED");

        String studentToken = token("aarav.kumar@example.edu", "test-student-password-2026");
        mvc.perform(patch("/api/companies/me")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Unauthorized\",\"industry\":\"Technology\",\"location\":\"Mysuru\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void companyApprovalControlsStudentVisibility() throws Exception {
        String adminToken = token("test-admin@example.invalid", "test-admin-password-2026");
        String studentToken = token("aarav.kumar@example.edu", "test-student-password-2026");
        String created = mvc.perform(post("/api/companies").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Approval Workflow Company\",\"industry\":\"Technology\",\"location\":\"Mysuru\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long companyId = mapper.readTree(created).get("id").asLong();
        assertThat(mapper.readTree(created).get("approvalStatus").asText()).isEqualTo("PENDING");

        String pendingCompanies = mvc.perform(get("/api/companies").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(pendingCompanies).doesNotContain("Approval Workflow Company");

        mvc.perform(patch("/api/companies/" + companyId + "/approval")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk());
        String approvedCompanies = mvc.perform(get("/api/companies").header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(approvedCompanies).contains("Approval Workflow Company");

        mvc.perform(patch("/api/companies/" + companyId + "/approval")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void recruiterOnlySeesApplicationsForLinkedCompany() throws Exception {
        String token = token("test-recruiter@example.invalid", "test-recruiter-password-2026");
        String response = mvc.perform(get("/api/applications").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode rows = mapper.readTree(response);
        assertThat(rows.isArray()).isTrue();
        for (JsonNode row : rows) {
            assertThat(row.get("company").asText()).isEqualTo("Vertex Labs");
            assertThat(row.has("email")).isFalse();
        }
    }
}
