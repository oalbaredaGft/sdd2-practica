package com.example.integrationtest.service;

import com.example.integrationtest.dto.SongRequest;
import com.example.integrationtest.dto.SongResponse;
import com.example.integrationtest.entity.Song;
import com.example.integrationtest.exception.EntityNotFoundException;
import com.example.integrationtest.exception.ForeignKeyNotFoundException;
import com.example.integrationtest.repository.AlbumRepository;
import com.example.integrationtest.repository.ArtistRepository;
import com.example.integrationtest.repository.GenreRepository;
import com.example.integrationtest.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SongService {

    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final GenreRepository genreRepository;

    public SongService(SongRepository songRepository,
                       ArtistRepository artistRepository,
                       AlbumRepository albumRepository,
                       GenreRepository genreRepository) {
        this.songRepository = songRepository;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.genreRepository = genreRepository;
    }

    public List<SongResponse> findAll() {
        return songRepository.findAll().stream().map(this::toResponse).toList();
    }

    public SongResponse findById(Long id) {
        return songRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new EntityNotFoundException("Song with id " + id + " not found"));
    }

    @Transactional
    public SongResponse create(SongRequest request) {
        validateForeignKeys(request.getArtistId(), request.getAlbumId(), request.getGenreId());
        Song song = new Song();
        song.setTitle(request.getTitle());
        song.setArtistId(request.getArtistId());
        song.setAlbumId(request.getAlbumId());
        song.setReleaseYear(request.getReleaseYear());
        song.setGenreId(request.getGenreId());
        return toResponse(songRepository.save(song));
    }

    @Transactional
    public SongResponse update(Long id, SongRequest request) {
        Song song = songRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Song with id " + id + " not found"));
        validateForeignKeys(request.getArtistId(), request.getAlbumId(), request.getGenreId());
        song.setTitle(request.getTitle());
        song.setArtistId(request.getArtistId());
        song.setAlbumId(request.getAlbumId());
        song.setReleaseYear(request.getReleaseYear());
        song.setGenreId(request.getGenreId());
        return toResponse(songRepository.save(song));
    }

    @Transactional
    public void delete(Long id) {
        if (!songRepository.existsById(id)) {
            throw new EntityNotFoundException("Song with id " + id + " not found");
        }
        songRepository.deleteById(id);
    }

    private void validateForeignKeys(Long artistId, Long albumId, Long genreId) {
        if (!artistRepository.existsById(artistId)) {
            throw new ForeignKeyNotFoundException("ARTIST_NOT_FOUND",
                "Artist with id " + artistId + " not found");
        }
        if (albumId != null && !albumRepository.existsById(albumId)) {
            throw new ForeignKeyNotFoundException("ALBUM_NOT_FOUND",
                "Album with id " + albumId + " not found");
        }
        if (!genreRepository.existsById(genreId)) {
            throw new ForeignKeyNotFoundException("GENRE_NOT_FOUND",
                "Genre with id " + genreId + " not found");
        }
    }

    private SongResponse toResponse(Song s) {
        return new SongResponse(s.getId(), s.getTitle(), s.getArtistId(), s.getAlbumId(),
            s.getReleaseYear(), s.getGenreId());
    }
}
