package br.com.literalura.literalura.http.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GutendexAuthorDto {
    private String name;

    @JsonAlias("birth_year")
    private Integer birthYear;

    @JsonAlias("death_year")
    private Integer deathYear;

    public String name() { return name; }
    public Integer birthYear() { return birthYear; }
    public Integer deathYear() { return deathYear; }
}
