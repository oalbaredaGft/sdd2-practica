package com.example.integrationtest.dto;

public class GenreResponse {
    private Long id;
    private String name;
    private String decade;

    public GenreResponse(Long id, String name, String decade) {
        this.id = id; this.name = name; this.decade = decade;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDecade() { return decade; }
}
