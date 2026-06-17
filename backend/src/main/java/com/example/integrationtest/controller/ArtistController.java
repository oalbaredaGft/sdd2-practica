package com.example.integrationtest.controller;

import com.example.integrationtest.dto.ArtistRequest;
import com.example.integrationtest.dto.ArtistResponse;
import com.example.integrationtest.service.ArtistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public List<ArtistResponse> findAll() {
        return artistService.findAll();
    }

    @GetMapping("/{id}")
    public ArtistResponse findById(@PathVariable Long id) {
        return artistService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ArtistResponse> create(@RequestBody @Valid ArtistRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistService.create(request));
    }

    @PutMapping("/{id}")
    public ArtistResponse update(@PathVariable Long id, @RequestBody @Valid ArtistRequest request) {
        return artistService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        artistService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
