package com.example.integrationtest.repository;

import com.example.integrationtest.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    @Query("SELECT COUNT(g) > 0 FROM Genre g WHERE LOWER(g.name) = LOWER(:name)")
    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT COUNT(g) > 0 FROM Genre g WHERE LOWER(g.name) = LOWER(:name) AND g.id <> :id")
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Modifying
    @Query("UPDATE Album a SET a.genreId = null WHERE a.genreId = :genreId")
    void nullifyGenreIdInAlbums(Long genreId);

    @Modifying
    @Query("UPDATE Song s SET s.genreId = null WHERE s.genreId = :genreId")
    void nullifyGenreIdInSongs(Long genreId);
}
