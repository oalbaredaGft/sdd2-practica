package com.example.integrationtest.repository;

import com.example.integrationtest.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository extends JpaRepository<Song, Long> {
}
