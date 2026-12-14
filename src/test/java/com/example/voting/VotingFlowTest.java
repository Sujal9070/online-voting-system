package com.example.voting;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;
import java.util.Map;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class VotingFlowTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper json;
    private String login(String email,String password) throws Exception {
        String result=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("email",email,"password",password))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+json.readTree(result).get("token").asText();
    }
    @Test void electionLifecycleAndAccessControl() throws Exception {
        String admin=login("admin@example.test","AdminDemo!2026");
        String voter=login("voter@example.test","VoterDemo!2026");
        mvc.perform(get("/api/elections")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/voters").header("Authorization",voter)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/voters").header("Authorization",admin)).andExpect(status().isOk());
        String created=mvc.perform(post("/api/admin/elections").header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Test election\",\"description\":\"Integration test\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("DRAFT")).andReturn().getResponse().getContentAsString();
        long id=json.readTree(created).get("id").asLong();
        String base="/api/admin/elections/"+id;
        mvc.perform(post(base+"/open").header("Authorization",admin)).andExpect(status().isConflict());
        String candidate=mvc.perform(post(base+"/candidates").header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Candidate A\",\"groupName\":\"Group A\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long candidateId=json.readTree(candidate).get("id").asLong();
        mvc.perform(post(base+"/candidates").header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Candidate B\",\"groupName\":\"Group B\"}")).andExpect(status().isCreated());
        mvc.perform(post(base+"/open").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OPEN"));
        String path="/api/elections/"+id;
        String vote=json.writeValueAsString(Map.of("candidateId",candidateId));
        mvc.perform(get(path+"/results").header("Authorization",voter)).andExpect(status().isConflict());
        mvc.perform(post(path+"/vote").header("Authorization",admin).contentType(MediaType.APPLICATION_JSON).content(vote)).andExpect(status().isForbidden());
        mvc.perform(post(path+"/vote").header("Authorization",voter).contentType(MediaType.APPLICATION_JSON).content(vote)).andExpect(status().isCreated());
        mvc.perform(post(path+"/vote").header("Authorization",voter).contentType(MediaType.APPLICATION_JSON).content(vote)).andExpect(status().isConflict());
        mvc.perform(post(base+"/close").header("Authorization",admin)).andExpect(status().isOk());
        mvc.perform(post(path+"/vote").header("Authorization",voter).contentType(MediaType.APPLICATION_JSON).content(vote)).andExpect(status().isConflict());
        mvc.perform(get(path+"/results").header("Authorization",voter)).andExpect(status().isOk()).andExpect(jsonPath("$.totalVotes").value(1)).andExpect(jsonPath("$.candidates[0].votes").value(1)).andExpect(jsonPath("$.candidates[1].votes").value(0));
    }
    @Test void registrationDoesNotAllowAdminRole() throws Exception {
        String request="{\"name\":\"Test Voter\",\"email\":\"new@example.test\",\"password\":\"TestPass123!\",\"role\":\"ADMIN\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("VOTER"));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isConflict());
    }
}
