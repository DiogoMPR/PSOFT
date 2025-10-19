package pt.psoft.g1.psoftg1.bookmanagement.repositories;

import java.util.List;

public interface BookDataModel {
    Long getPk();
    void setPk(Long pk);

    String getIsbn();
    void setIsbn(String isbn);

    String getTitle();
    void setTitle(String title);

    String getDescription();
    void setDescription(String description);

    String getGenre();
    void setGenre(String genre);

    List<Long> getAuthorNumbers();
    void setAuthorNumbers(List<Long> authorNumbers);

    String getPhotoURI();
    void setPhotoURI(String photoURI);

    long getVersion();
    void setVersion(long version);
}