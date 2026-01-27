package com.gosendit.gosendit.tracking;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientResponseException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TripControllerTests {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private RestTemplate restTemplate;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        baseUrl = "http://localhost:" + port;
    }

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

        ResponseEntity<String> createResult = postJson("/trips", createBody);
        assertThat(createResult.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        JsonNode createJson = objectMapper.readTree(createResult.getBody());
        String tripId = createJson.get("id").asText();
        assertThat(tripId).isNotBlank();
        assertThat(createJson.get("status").asText()).isEqualTo("CREATED");
        String proofCode = createJson.get("proofOfDeliveryCode").asText();
        assertThat(proofCode).isNotBlank();

        String updateBody = """
                {
                  "latitude": 37.7790,
                  "longitude": -122.4140
                }
                """;

        ResponseEntity<String> updateResult = postJson("/trips/" + tripId + "/locations", updateBody);
        assertThat(updateResult.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode updateJson = objectMapper.readTree(updateResult.getBody());
        assertThat(updateJson.get("status").asText()).isEqualTo("IN_PROGRESS");

        ResponseEntity<String> getResult = getJson("/trips/" + tripId);
        assertThat(getResult.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode getJson = objectMapper.readTree(getResult.getBody());
        assertThat(getJson.get("id").asText()).isEqualTo(tripId);
        assertThat(getJson.get("totalDistanceKm").isNumber()).isTrue();

        String completeBody = """
                {
                  "proofCode": "%s"
                }
                """.formatted(proofCode);

        ResponseEntity<String> completeResult = postJson("/trips/" + tripId + "/complete", completeBody);
        assertThat(completeResult.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode completeJson = objectMapper.readTree(completeResult.getBody());
        assertThat(completeJson.get("status").asText()).isEqualTo("COMPLETED");

        ResponseEntity<String> rejectedUpdate = postJson("/trips/" + tripId + "/locations", updateBody);
        assertThat(rejectedUpdate.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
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

        ResponseEntity<String> createResult = postJson("/trips", createBody);
        assertThat(createResult.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        JsonNode createJson = objectMapper.readTree(createResult.getBody());
        String tripId = createJson.get("id").asText();

        String completeBody = """
                {
                  "proofCode": "000000"
                }
                """;

        ResponseEntity<String> completeResult = postJson("/trips/" + tripId + "/complete", completeBody);
        assertThat(completeResult.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsInvalidCoordinates() {
        String createBody = """
                {
                  "startLat": 95.0,
                  "startLng": 10.0,
                  "endLat": 37.7849,
                  "endLng": -122.4094
                }
                """;

        ResponseEntity<String> createResult = postJson("/trips", createBody);
        assertThat(createResult.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<String> postJson(String path, String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        return exchange(path, HttpMethod.POST, entity);
    }

    private ResponseEntity<String> getJson(String path) {
        return exchange(path, HttpMethod.GET, HttpEntity.EMPTY);
    }

    private ResponseEntity<String> exchange(String path, HttpMethod method, HttpEntity<?> entity) {
        try {
            return restTemplate.exchange(baseUrl + path, method, entity, String.class);
        } catch (RestClientResponseException ex) {
            return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());
        }
    }
}
