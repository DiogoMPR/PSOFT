package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import jakarta.persistence.Entity;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

@Entity
@Profile("jpa")
@Primary
public class ReaderSQLDataModel extends UserSQLDataModel
{
    protected ReaderSQLDataModel() {
        // for ORM only
    }

    public ReaderSQLDataModel(String username, String password, Role role)
    {
        super(username, password, role);
    }
}
