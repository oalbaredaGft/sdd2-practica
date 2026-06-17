package com.example.integrationtest.controller;

import com.example.integrationtest.dto.AlbumRequest;
import com.example.integrationtest.dto.AlbumResponse;
import com.example.integrationtest.service.AlbumService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/albums")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @GetMapping
    public List<AlbumResponse> findAll() {
        return albumService.findAll();
    }

    @GetMapping("/{id}")
    public AlbumResponse findById(@PathVariable Long id) {
        return albumService.findById(id);
    }

    @PostMapping
    public ResponseEntity<AlbumResponse> create(@RequestBody @Valid AlbumRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.create(request));
    }

    @PutMapping("/{id}")
    public AlbumResponse update(@PathVariable Long id, @RequestBody @Valid AlbumRequest request) {
        return albumService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        albumService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
