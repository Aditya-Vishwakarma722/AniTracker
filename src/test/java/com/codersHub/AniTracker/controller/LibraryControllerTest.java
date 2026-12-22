package com.codersHub.AniTracker.controller;

import com.codersHub.AniTracker.dto.LibraryEntryRequest;
import com.codersHub.AniTracker.dto.LibraryEntryResponse;
import com.codersHub.AniTracker.dto.LibraryEntryUpdateRequest;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.exception.GlobalExceptionHandler;
import com.codersHub.AniTracker.service.LibraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LibraryControllerTest {

    @Mock
    private LibraryService libraryService;

    @InjectMocks
    private LibraryController libraryController;

    private MockMvc mockMvc;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(libraryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        auth = new UsernamePasswordAuthenticationToken("u1", null, List.of());
    }

    @Test
    void addToLibraryReturnsCreated() throws Exception {
        LibraryEntryResponse response = new LibraryEntryResponse();
        response.setId("e1");
        response.setUserId("u1");
        response.setMediaId("m1");
        response.setMediaName("Vinland Saga");
        response.setMediaType(MediaType.ANIME);
        response.setStatus(MediaStatus.IN_PROGRESS);
        response.setEpisodesWatched(12);

        when(libraryService.addToLibrary(eq("u1"), any(LibraryEntryRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/library")
                        .principal(auth)
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "mediaId": "m1",
                                "status": "IN_PROGRESS",
                                "episodesWatched": 12
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("e1"))
                .andExpect(jsonPath("$.episodesWatched").value(12));
    }

    @Test
    void getLibraryWithFiltersReturnsOk() throws Exception {
        LibraryEntryResponse response = new LibraryEntryResponse();
        response.setId("e1");
        response.setMediaName("Vinland Saga");
        response.setMediaType(MediaType.ANIME);
        response.setStatus(MediaStatus.IN_PROGRESS);

        when(libraryService.getUserLibrary("u1", MediaType.ANIME, MediaStatus.IN_PROGRESS))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/library")
                        .principal(auth)
                        .param("type", "ANIME")
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].mediaName").value("Vinland Saga"));
    }

    @Test
    void updateLibraryEntryReturnsOk() throws Exception {
        LibraryEntryResponse response = new LibraryEntryResponse();
        response.setId("e1");
        response.setStatus(MediaStatus.COMPLETED);
        response.setEpisodesWatched(24);

        when(libraryService.updateLibraryEntry(eq("u1"), eq("e1"), any(LibraryEntryUpdateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/library/e1")
                        .principal(auth)
                        .contentType(APPLICATION_JSON)
                        .content("""
                            {
                                "status": "COMPLETED",
                                "episodesWatched": 24
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.episodesWatched").value(24));
    }

    @Test
    void deleteLibraryEntryReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/library/e1").principal(auth))
                .andExpect(status().isNoContent());

        verify(libraryService).removeFromLibrary("u1", "e1");
    }
}
