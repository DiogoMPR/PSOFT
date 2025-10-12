package pt.psoft.g1.psoftg1.authormanagement.repositories;

public interface AuthorDataModel {
    Long getAuthorNumber();
    void setAuthorNumber(Long authorNumber);
    long getVersion();
    void setVersion(long version);
    String getName();
    void setName(String name);
    String getBio();
    void setBio(String bio);
    String getPhotoURI();
    void setPhotoURI(String photoURI);
}