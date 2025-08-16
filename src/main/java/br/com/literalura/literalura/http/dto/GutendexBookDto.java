package br.com.literalura.literalura.http.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GutendexBookDto {
    private String title;
    private List<String> languages;

    @JsonAlias("download_count")
    private Integer downloadCount;

    private List<GutendexAuthorDto> authors;

    public String title() { return title; }
    public List<String> languages() { return languages; }
    public Integer downloadCount() { return downloadCount; }
    public List<GutendexAuthorDto> authors() { return authors; }
}
