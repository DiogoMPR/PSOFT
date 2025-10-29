package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import java.io.Serializable;

import pt.psoft.g1.psoftg1.readermanagement.repositories.EmailAddressDataModel;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Primary;

@Embeddable
@Profile("jpa")
@Primary
public class EmailAddressSQLDataModel implements EmailAddressDataModel, Serializable {

    @Transient
    private String pk;

    @Email
    private String address;

    protected EmailAddressSQLDataModel() {}

    public EmailAddressSQLDataModel(String address) {
        this.address = address;
    }

    public String getPk() {
        return pk;
    }

    public void setPk(String pk) {
        this.pk = pk;
    }

    @Override
    public String getAddress() {
        return address;
    }

    @Override
    public void setAddress(String address) {
        this.address = address;
    }
}

