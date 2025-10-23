package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational;

import jakarta.persistence.Entity;

@Entity
public class LibrarianSQLDataModel extends UserSQLDataModel {
    protected LibrarianSQLDataModel() {
        // for ORM only
    }
    public LibrarianSQLDataModel(String username, String password) {
        super(username, password);
    }

    /**
     * factory method. since mapstruct does not handle protected/private setters
     * neither more than one public constructor, we use these factory methods for
     * helper creation scenarios
     *
     * @param username
     * @param password
     * @param name
     * @return
     */

    public static LibrarianSQLDataModel newLibrarian(final String username, final String password, final String name) {
        final var u = new LibrarianSQLDataModel(username, password);
        u.setName(name);
        u.addAuthority(new RoleSQLDataModel(RoleSQLDataModel.LIBRARIAN));
        return u;
    }
}
