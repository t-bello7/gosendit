package com.gosendit.gosendit.tracking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TripControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createUpdateCompleteFlow() throws Exception {
        String createBody = """
                {
                  "startLat": 37.7749,
                  "startLng": -122.4194,
                  "endLat": 37.7849,
                  "endLng": -122.4094
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andReturn();

        JsonNode createJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String tripId = createJson.get("id").asText();
        assertThat(tripId).isNotBlank();
        String proofCode = createJson.get("proofOfDeliveryCode").asText();
        assertThat(proofCode).isNotBlank();

        String updateBody = """
                {
                  "latitude": 37.7790,
                  "longitude": -122.4140
                }
                """;

        mockMvc.perform(post("/trips/{tripId}/locations", tripId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(get("/trips/{tripId}", tripId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tripId))
                .andExpect(jsonPath("$.totalDistanceKm").isNumber());

        String completeBody = """
                {
                  "proofCode": "%s"
                }
                """.formatted(proofCode);

        mockMvc.perform(post("/trips/{tripId}/complete", tripId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(post("/trips/{tripId}/locations", tripId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidProofCode() throws Exception {
        String createBody = """
                {
                  "startLat": 37.7749,
                  "startLng": -122.4194,
                  "endLat": 37.7849,
                  "endLng": -122.4094
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode createJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String tripId = createJson.get("id").asText();

        String completeBody = """
                {
                  "proofCode": "000000"
                }
                """;

        mockMvc.perform(post("/trips/{tripId}/complete", tripId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(completeBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidCoordinates() throws Exception {
        String createBody = """
                {
                  "startLat": 95.0,
                  "startLng": 10.0,
                  "endLat": 37.7849,
                  "endLng": -122.4094
                }
                """;

        mockMvc.perform(post("/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isBadRequest());
    }
}
