package pt.psoft.g1.psoftg1.genremanagement.repositories;

public interface GenreDataModel {
    String getGenreName();
    Long getVersion();
    void setGenreName(String genreName);
    void setVersion(Long version);
}