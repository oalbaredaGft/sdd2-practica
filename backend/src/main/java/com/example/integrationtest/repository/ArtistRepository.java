package com.example.integrationtest.repository;

import com.example.integrationtest.entity.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ArtistRepository extends JpaRepository<Artist, Long> {

    @Query("SELECT COUNT(a) > 0 FROM Artist a WHERE LOWER(a.name) = LOWER(:name)")
    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT COUNT(a) > 0 FROM Artist a WHERE LOWER(a.name) = LOWER(:name) AND a.id <> :id")
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Modifying
    @Query("UPDATE Album a SET a.artistId = null WHERE a.artistId = :artistId")
    void nullifyArtistIdInAlbums(Long artistId);

    @Modifying
    @Query("UPDATE Song s SET s.artistId = null WHERE s.artistId = :artistId")
    void nullifyArtistIdInSongs(Long artistId);
}
