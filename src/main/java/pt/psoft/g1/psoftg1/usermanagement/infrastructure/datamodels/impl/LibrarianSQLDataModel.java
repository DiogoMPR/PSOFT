package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import pt.psoft.g1.psoftg1.usermanagement.model.Role;

@Entity
@DiscriminatorValue("Librarian")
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
