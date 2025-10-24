package pt.psoft.g1.psoftg1.genremanagement.repositories;

public interface GenreDataModel {
    Long getPk();
    void setPk(Long pk);

    String getGenre();
    void setGenre(String genre);
}