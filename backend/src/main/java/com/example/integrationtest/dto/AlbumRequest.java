package com.example.integrationtest.dto;

import com.example.integrationtest.validation.ValidYearNotFuture;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AlbumRequest {
    @NotBlank(message = "title is required")
    @Size(max = 200, message = "title must not exceed 200 characters")
    private String title;

    @NotNull(message = "artistId is required")
    private Long artistId;

    @NotNull(message = "releaseYear is required")
    @ValidYearNotFuture
    private Integer releaseYear;

    @NotNull(message = "genreId is required")
    private Long genreId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getArtistId() { return artistId; }
    public void setArtistId(Long artistId) { this.artistId = artistId; }
    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }
    public Long getGenreId() { return genreId; }
    public void setGenreId(Long genreId) { this.genreId = genreId; }
}
