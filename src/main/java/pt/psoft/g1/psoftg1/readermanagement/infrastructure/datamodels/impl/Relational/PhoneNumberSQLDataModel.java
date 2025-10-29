package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational;

import jakarta.persistence.*;
import java.io.Serializable;

import pt.psoft.g1.psoftg1.readermanagement.repositories.PhoneNumberDataModel;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Primary;

@Embeddable
@Profile("jpa")
@Primary
public class PhoneNumberSQLDataModel implements PhoneNumberDataModel, Serializable {

    // not persisted inside embeddable to avoid column name duplication
    @Transient
    private String pk;

    private String phoneNumber;

    protected PhoneNumberSQLDataModel() {}

    public PhoneNumberSQLDataModel(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPk() {
        return pk;
    }

    public void setPk(String pk) {
        this.pk = pk;
    }

    @Override
    public String getPhoneNumber() {
        return this.phoneNumber != null ? this.phoneNumber.toString() : null;
    }

    @Override
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
