package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import jakarta.persistence.Entity;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

@Entity
@Profile("jpa")
@Primary
public class LibrarianSQLDataModel extends UserSQLDataModel
{
    protected LibrarianSQLDataModel()
    {
        // for ORM only
    }
    public LibrarianSQLDataModel(String username, String password, Role role)
    {
        super(username, password, role);
    }
}
