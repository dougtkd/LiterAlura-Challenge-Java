package br.com.literalura.literalura.http.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GutendexPageDto {
    private int count;
    private String next;
    private String previous;
    private List<GutendexBookDto> results;

    public int count() { return count; }
    public String next() { return next; }
    public String previous() { return previous; }
    public List<GutendexBookDto> results() { return results; }
}
