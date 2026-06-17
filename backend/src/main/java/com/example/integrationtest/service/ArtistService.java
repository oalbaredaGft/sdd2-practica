package com.example.integrationtest.service;

import com.example.integrationtest.dto.ArtistRequest;
import com.example.integrationtest.dto.ArtistResponse;
import com.example.integrationtest.entity.Artist;
import com.example.integrationtest.exception.DuplicateNameException;
import com.example.integrationtest.exception.EntityNotFoundException;
import com.example.integrationtest.repository.ArtistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository artistRepository;

    public ArtistService(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    public List<ArtistResponse> findAll() {
        return artistRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ArtistResponse findById(Long id) {
        return artistRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new EntityNotFoundException("Artist with id " + id + " not found"));
    }

    @Transactional
    public ArtistResponse create(ArtistRequest request) {
        if (artistRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateNameException("ARTIST_ALREADY_EXISTS",
                "An artist with name '" + request.getName() + "' already exists");
        }
        Artist artist = new Artist();
        artist.setName(request.getName());
        artist.setCountry(request.getCountry());
        artist.setBirthYear(request.getBirthYear());
        return toResponse(artistRepository.save(artist));
    }

    @Transactional
    public ArtistResponse update(Long id, ArtistRequest request) {
        Artist artist = artistRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Artist with id " + id + " not found"));
        if (artistRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw new DuplicateNameException("ARTIST_ALREADY_EXISTS",
                "An artist with name '" + request.getName() + "' already exists");
        }
        artist.setName(request.getName());
        artist.setCountry(request.getCountry());
        artist.setBirthYear(request.getBirthYear());
        return toResponse(artistRepository.save(artist));
    }

    @Transactional
    public void delete(Long id) {
        if (!artistRepository.existsById(id)) {
            throw new EntityNotFoundException("Artist with id " + id + " not found");
        }
        artistRepository.nullifyArtistIdInAlbums(id);
        artistRepository.nullifyArtistIdInSongs(id);
        artistRepository.deleteById(id);
    }

    private ArtistResponse toResponse(Artist a) {
        return new ArtistResponse(a.getId(), a.getName(), a.getCountry(), a.getBirthYear());
    }
}
