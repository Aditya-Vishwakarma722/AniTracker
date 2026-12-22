package com.codersHub.AniTracker;

import com.codersHub.AniTracker.dto.MediaResponse;
import com.codersHub.AniTracker.entity.Media;
import com.codersHub.AniTracker.repository.MediaRepository;
import com.codersHub.AniTracker.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@AutoConfigureMockMvc
class MediaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MediaRepository mediaRepository;

    @Autowired
    private JwtService jwtService;

    private String authHeader;

    @BeforeEach
    void setUp() {
        authHeader = "Bearer " + jwtService.generateToken("integration-test-user", "test@example.com");
    }

    @Test
    void createMediaIntegrationTest() throws Exception {
        String requestBody = """
                {
                    "name": "Integration Test Anime",
                    "description": "Created during an integration test",
                    "type": "ANIME"
                }
                """;

        String responseBody = mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MediaResponse response =
                objectMapper.readValue(responseBody, MediaResponse.class);

        assertNotNull(response.getId());
        assertEquals("Integration Test Anime", response.getName());
        assertEquals("ANIME", response.getType().name());

        try {
            Media savedMedia = mediaRepository.findById(response.getId())
                    .orElseThrow();

            assertEquals("Integration Test Anime", savedMedia.getName());

        } finally {
            mediaRepository.deleteById(response.getId());
        }
    }


    @Test
    void getAllMediaIntegrationTest() throws Exception {

        String requestBody = """
            {
                "name": "Integration Test Anime",
                "description": "Created during an integration test",
                "type": "ANIME"
            }
            """;

        String responseBody = mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MediaResponse createdMedia =
                objectMapper.readValue(responseBody, MediaResponse.class);

        try {
            mockMvc.perform(get("/api/media"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(
                            "$[*].name",
                            hasItem("Integration Test Anime")
                    ));

        } finally {
            mediaRepository.deleteById(createdMedia.getId());
        }
    }


    @Test
    void getMediaByIdIntegrationTest() throws Exception {

        String requestBody = """
            {
                "name": "Find By ID Anime",
                "description": "Testing retrieval by ID",
                "type": "ANIME"
            }
            """;

        String responseBody = mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MediaResponse createdMedia =
                objectMapper.readValue(responseBody, MediaResponse.class);

        try {
            mockMvc.perform(get("/api/media/" + createdMedia.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id")
                            .value(createdMedia.getId()))
                    .andExpect(jsonPath("$.name")
                            .value("Find By ID Anime"));

        } finally {
            mediaRepository.deleteById(createdMedia.getId());
        }
    }


    @Test
    void updateMediaIntegrationTest() throws Exception {

        String requestBody = """
            {
                "name": "Anime Before Update",
                "description": "Original description",
                "type": "ANIME"
            }
            """;

        String responseBody = mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MediaResponse createdMedia =
                objectMapper.readValue(responseBody, MediaResponse.class);

        try {
            String updateBody = """
                {
                    "name": "Anime After Update",
                    "description": "Updated description",
                    "type": "ANIME"
                }
                """;

            mockMvc.perform(put("/api/media/" + createdMedia.getId())
                            .header("Authorization", authHeader)
                            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                            .content(updateBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name")
                            .value("Anime After Update"));

            Media savedMedia = mediaRepository
                    .findById(createdMedia.getId())
                    .orElseThrow();

            assertEquals("Anime After Update", savedMedia.getName());
            assertEquals("Updated description", savedMedia.getDescription());

        } finally {
            mediaRepository.deleteById(createdMedia.getId());
        }
    }


    @Test
    void deleteMediaIntegrationTest() throws Exception {

        String requestBody = """
            {
                "name": "Anime To Delete",
                "description": "Testing deletion",
                "type": "ANIME"
            }
            """;

        String responseBody = mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MediaResponse createdMedia =
                objectMapper.readValue(responseBody, MediaResponse.class);

        String mediaId = createdMedia.getId();

        mockMvc.perform(delete("/api/media/" + mediaId)
                        .header("Authorization", authHeader))
                .andExpect(status().isNoContent());

        assertTrue(mediaRepository.findById(mediaId).isEmpty());
    }


    @Test
    void getNonExistentMediaIntegrationTest() throws Exception {

        String nonExistentId = "000000000000000000000000";

        mockMvc.perform(get("/api/media/" + nonExistentId))
                .andExpect(status().isNotFound());
    }


    @Test
    void getMediaWithMalformedIdIntegrationTest() throws Exception {
        mockMvc.perform(get("/api/media/not-a-valid-id"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createMediaWithoutNameIntegrationTest() throws Exception {
        String requestBody = """
            {
                "description": "Test description",
                "type": "ANIME"
            }
            """;

        mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createMediaWithBlankNameIntegrationTest() throws Exception {
        String requestBody = """
            {
                "name": "   ",
                "description": "Test description",
                "type": "ANIME"
            }
            """;

        mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createMediaWithInvalidEnumIntegrationTest() throws Exception {
        String requestBody = """
            {
                "name": "Invalid Enum Test",
                "description": "Test description",
                "type": "NOT_A_REAL_TYPE"
            }
            """;

        mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateNonExistentMediaIntegrationTest() throws Exception {
        String nonExistentId = "000000000000000000000000";

        String requestBody = """
        {
            "name": "Updated Test",
            "description": "Updated description",
            "type": "ANIME"
        }
        """;

        mockMvc.perform(put("/api/media/" + nonExistentId)
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNonExistentMediaIntegrationTest() throws Exception {
        String nonExistentId = "000000000000000000000000";

        mockMvc.perform(delete("/api/media/" + nonExistentId)
                        .header("Authorization", authHeader))
                .andExpect(status().isNotFound());
    }

    @Test
    void createMediaWithMalformedJsonIntegrationTest() throws Exception {
        String invalidJson = """
            {
                "name": "Broken JSON",
                "type":
            }
            """;

        mockMvc.perform(post("/api/media")
                        .header("Authorization", authHeader)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

}
