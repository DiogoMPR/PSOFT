package pt.psoft.g1.psoftg1.readermanagement.repositories;

public interface ReaderDataModel {
    String getReaderNumber();
    String getName();
    String getEmail();
    String getPhoneNumber();
    String getPhotoURI();
    Long getVersion();
    void setReaderNumber(String readerNumber);
    void setName(String name);
    void setEmail(String email);
    void setPhoneNumber(String phoneNumber);
    void setPhotoURI(String photoURI);
    void setVersion(Long version);
}