package pt.psoft.g1.psoftg1.authormanagement.repositories;

public interface AuthorDataModel {
    Long getAuthorNumber();
    Long getVersion();
    String getName();
    String getBio();
    String getPhotoURI();
}
