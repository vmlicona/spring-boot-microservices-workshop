package com.javabrains.movie_catalog_service.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Movie {
    private String movieId;
    private String name;
    private String description;
}