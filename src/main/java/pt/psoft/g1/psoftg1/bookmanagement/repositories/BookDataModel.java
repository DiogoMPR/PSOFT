package pt.psoft.g1.psoftg1.bookmanagement.repositories;

import java.util.List;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreDataModel;

public interface BookDataModel {
    Long getPk();
    void setPk(Long pk);

    String getIsbn();
    void setIsbn(String isbn);

    String getTitle();
    void setTitle(String title);

    String getDescription();
    void setDescription(String description);

    // trocar String por GenreDataModel
    GenreDataModel getGenre();
    void setGenre(GenreDataModel genre);

    List<Long> getAuthorNumbers();
    void setAuthorNumbers(List<Long> authorNumbers);

    String getPhotoURI();
    void setPhotoURI(String photoURI);

    long getVersion();
    void setVersion(long version);
}