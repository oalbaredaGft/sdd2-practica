package com.example.integrationtest.repository;

import com.example.integrationtest.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    @Modifying
    @Query("UPDATE Song s SET s.albumId = null WHERE s.albumId = :albumId")
    void nullifyAlbumIdInSongs(Long albumId);
}
