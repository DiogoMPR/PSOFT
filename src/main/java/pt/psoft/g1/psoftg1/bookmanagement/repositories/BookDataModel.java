package pt.psoft.g1.psoftg1.bookmanagement.repositories;

import java.util.List;

public interface BookDataModel {
    String getPk();
    String getIsbn();
    String getTitle();
    String getDescription();
    String getGenre();
    List<Long> getAuthorNumbers(); // Para SQL podes devolver os PKs dos autores
    String getPhotoURI();
    Long getVersion();
}