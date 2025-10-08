package pt.psoft.g1.psoftg1.bookmanagement.repositories;

public interface BookDataModel {
    String getIsbn();
    String getTitle();
    String getDescription();
    String getGenre();
    Long getVersion();
    void setIsbn(String isbn);
    void setTitle(String title);
    void setDescription(String description);
    void setGenre(String genre);
    void setVersion(Long version);
}