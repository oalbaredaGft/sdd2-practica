package com.example.integrationtest.dto;

import com.example.integrationtest.validation.ValidDecade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GenreRequest {
    @NotBlank(message = "name is required")
    @Size(max = 100, message = "name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "decade is required")
    @ValidDecade
    private String decade;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDecade() { return decade; }
    public void setDecade(String decade) { this.decade = decade; }
}
