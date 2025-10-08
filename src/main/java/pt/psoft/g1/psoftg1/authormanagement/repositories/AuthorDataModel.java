package pt.psoft.g1.psoftg1.authormanagement.repositories;

public interface AuthorDataModel {
    Long getAuthorNumber();
    String getName();
    String getBio();
    String getPhotoURI();
    long getVersion();
    void setAuthorNumber(Long authorNumber);
    void setName(String name);
    void setBio(String bio);
    void setPhotoURI(String photoURI);
    void setVersion(long version);
}
