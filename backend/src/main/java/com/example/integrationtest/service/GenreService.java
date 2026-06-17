package com.example.integrationtest.service;

import com.example.integrationtest.dto.GenreRequest;
import com.example.integrationtest.dto.GenreResponse;
import com.example.integrationtest.entity.Genre;
import com.example.integrationtest.exception.DuplicateNameException;
import com.example.integrationtest.exception.EntityNotFoundException;
import com.example.integrationtest.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GenreService {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    public List<GenreResponse> findAll() {
        return genreRepository.findAll().stream().map(this::toResponse).toList();
    }

    public GenreResponse findById(Long id) {
        return genreRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new EntityNotFoundException("Genre with id " + id + " not found"));
    }

    @Transactional
    public GenreResponse create(GenreRequest request) {
        if (genreRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateNameException("GENRE_ALREADY_EXISTS",
                "A genre with name '" + request.getName() + "' already exists");
        }
        Genre genre = new Genre();
        genre.setName(request.getName());
        genre.setDecade(request.getDecade());
        return toResponse(genreRepository.save(genre));
    }

    @Transactional
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = genreRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Genre with id " + id + " not found"));
        if (genreRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw new DuplicateNameException("GENRE_ALREADY_EXISTS",
                "A genre with name '" + request.getName() + "' already exists");
        }
        genre.setName(request.getName());
        genre.setDecade(request.getDecade());
        return toResponse(genreRepository.save(genre));
    }

    @Transactional
    public void delete(Long id) {
        if (!genreRepository.existsById(id)) {
            throw new EntityNotFoundException("Genre with id " + id + " not found");
        }
        genreRepository.nullifyGenreIdInAlbums(id);
        genreRepository.nullifyGenreIdInSongs(id);
        genreRepository.deleteById(id);
    }

    private GenreResponse toResponse(Genre g) {
        return new GenreResponse(g.getId(), g.getName(), g.getDecade());
    }
}
