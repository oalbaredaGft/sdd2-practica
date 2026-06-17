package com.example.integrationtest.dto;

public class AlbumResponse {
    private Long id;
    private String title;
    private Long artistId;
    private Integer releaseYear;
    private Long genreId;

    public AlbumResponse(Long id, String title, Long artistId, Integer releaseYear, Long genreId) {
        this.id = id; this.title = title; this.artistId = artistId;
        this.releaseYear = releaseYear; this.genreId = genreId;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Long getArtistId() { return artistId; }
    public Integer getReleaseYear() { return releaseYear; }
    public Long getGenreId() { return genreId; }
}
