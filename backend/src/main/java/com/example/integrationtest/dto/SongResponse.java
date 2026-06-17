package com.example.integrationtest.dto;

public class SongResponse {
    private Long id;
    private String title;
    private Long artistId;
    private Long albumId;
    private Integer releaseYear;
    private Long genreId;

    public SongResponse(Long id, String title, Long artistId, Long albumId, Integer releaseYear, Long genreId) {
        this.id = id; this.title = title; this.artistId = artistId;
        this.albumId = albumId; this.releaseYear = releaseYear; this.genreId = genreId;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Long getArtistId() { return artistId; }
    public Long getAlbumId() { return albumId; }
    public Integer getReleaseYear() { return releaseYear; }
    public Long getGenreId() { return genreId; }
}
