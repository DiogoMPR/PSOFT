package pt.psoft.g1.psoftg1.readermanagement.repositories;

public interface EmailAddressDataModel {
    Long getPk();
    void setPk(Long pk);

    String getAddress();
    void setAddress(String address);
}
