package com.example.integrationtest.controller;

import com.example.integrationtest.dto.SongRequest;
import com.example.integrationtest.dto.SongResponse;
import com.example.integrationtest.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @GetMapping
    public List<SongResponse> findAll() {
        return songService.findAll();
    }

    @GetMapping("/{id}")
    public SongResponse findById(@PathVariable Long id) {
        return songService.findById(id);
    }

    @PostMapping
    public ResponseEntity<SongResponse> create(@RequestBody @Valid SongRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(songService.create(request));
    }

    @PutMapping("/{id}")
    public SongResponse update(@PathVariable Long id, @RequestBody @Valid SongRequest request) {
        return songService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        songService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
