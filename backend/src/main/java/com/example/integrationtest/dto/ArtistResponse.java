package com.example.integrationtest.dto;

public class ArtistResponse {
    private Long id;
    private String name;
    private String country;
    private Integer birthYear;

    public ArtistResponse(Long id, String name, String country, Integer birthYear) {
        this.id = id; this.name = name; this.country = country; this.birthYear = birthYear;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public Integer getBirthYear() { return birthYear; }
}
