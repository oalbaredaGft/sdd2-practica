package com.example.integrationtest.dto;

import com.example.integrationtest.validation.ValidYearNotFuture;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ArtistRequest {
    @NotBlank(message = "name is required")
    @Size(max = 200, message = "name must not exceed 200 characters")
    private String name;

    @NotBlank(message = "country is required")
    @Size(max = 100, message = "country must not exceed 100 characters")
    private String country;

    @NotNull(message = "birthYear is required")
    @ValidYearNotFuture
    private Integer birthYear;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public Integer getBirthYear() { return birthYear; }
    public void setBirthYear(Integer birthYear) { this.birthYear = birthYear; }
}
