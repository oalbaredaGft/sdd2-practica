package com.example.integrationtest.service;

import com.example.integrationtest.dto.AlbumRequest;
import com.example.integrationtest.dto.AlbumResponse;
import com.example.integrationtest.entity.Album;
import com.example.integrationtest.exception.EntityNotFoundException;
import com.example.integrationtest.exception.ForeignKeyNotFoundException;
import com.example.integrationtest.repository.AlbumRepository;
import com.example.integrationtest.repository.ArtistRepository;
import com.example.integrationtest.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final GenreRepository genreRepository;

    public AlbumService(AlbumRepository albumRepository,
                        ArtistRepository artistRepository,
                        GenreRepository genreRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.genreRepository = genreRepository;
    }

    public List<AlbumResponse> findAll() {
        return albumRepository.findAll().stream().map(this::toResponse).toList();
    }

    public AlbumResponse findById(Long id) {
        return albumRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new EntityNotFoundException("Album with id " + id + " not found"));
    }

    @Transactional
    public AlbumResponse create(AlbumRequest request) {
        validateForeignKeys(request.getArtistId(), request.getGenreId());
        Album album = new Album();
        album.setTitle(request.getTitle());
        album.setArtistId(request.getArtistId());
        album.setReleaseYear(request.getReleaseYear());
        album.setGenreId(request.getGenreId());
        return toResponse(albumRepository.save(album));
    }

    @Transactional
    public AlbumResponse update(Long id, AlbumRequest request) {
        Album album = albumRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Album with id " + id + " not found"));
        validateForeignKeys(request.getArtistId(), request.getGenreId());
        album.setTitle(request.getTitle());
        album.setArtistId(request.getArtistId());
        album.setReleaseYear(request.getReleaseYear());
        album.setGenreId(request.getGenreId());
        return toResponse(albumRepository.save(album));
    }

    @Transactional
    public void delete(Long id) {
        if (!albumRepository.existsById(id)) {
            throw new EntityNotFoundException("Album with id " + id + " not found");
        }
        albumRepository.nullifyAlbumIdInSongs(id);
        albumRepository.deleteById(id);
    }

    private void validateForeignKeys(Long artistId, Long genreId) {
        if (!artistRepository.existsById(artistId)) {
            throw new ForeignKeyNotFoundException("ARTIST_NOT_FOUND",
                "Artist with id " + artistId + " not found");
        }
        if (!genreRepository.existsById(genreId)) {
            throw new ForeignKeyNotFoundException("GENRE_NOT_FOUND",
                "Genre with id " + genreId + " not found");
        }
    }

    private AlbumResponse toResponse(Album a) {
        return new AlbumResponse(a.getId(), a.getTitle(), a.getArtistId(), a.getReleaseYear(), a.getGenreId());
    }
}
