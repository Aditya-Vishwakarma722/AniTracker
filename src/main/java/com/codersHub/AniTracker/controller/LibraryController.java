package com.codersHub.AniTracker.controller;

import com.codersHub.AniTracker.dto.LibraryEntryRequest;
import com.codersHub.AniTracker.dto.LibraryEntryResponse;
import com.codersHub.AniTracker.dto.LibraryEntryUpdateRequest;
import com.codersHub.AniTracker.entity.MediaStatus;
import com.codersHub.AniTracker.entity.MediaType;
import com.codersHub.AniTracker.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @PostMapping
    public ResponseEntity<LibraryEntryResponse> addToLibrary(
            Authentication authentication,
            @Valid @RequestBody LibraryEntryRequest request) {
        LibraryEntryResponse response =
                libraryService.addToLibrary(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<LibraryEntryResponse> getLibrary(
            Authentication authentication,
            @RequestParam(required = false) MediaType type,
            @RequestParam(required = false) MediaStatus status) {
        return libraryService.getUserLibrary(authentication.getName(), type, status);
    }

    @PutMapping("/{id}")
    public LibraryEntryResponse updateLibraryEntry(
            Authentication authentication,
            @PathVariable String id,
            @Valid @RequestBody LibraryEntryUpdateRequest request) {
        return libraryService.updateLibraryEntry(authentication.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFromLibrary(
            Authentication authentication,
            @PathVariable String id) {
        libraryService.removeFromLibrary(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
