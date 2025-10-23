package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational;

import jakarta.persistence.Entity;

@Entity
public class ReaderSQLDataModel extends UserSQLDataModel {
    protected ReaderSQLDataModel() {
        // for ORM only
    }
    public ReaderSQLDataModel(String username, String password) {
        super(username, password);
        this.addAuthority(new RoleSQLDataModel(RoleSQLDataModel.READER));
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

    public static ReaderSQLDataModel newReader(final String username, final String password, final String name) {
        final var u = new ReaderSQLDataModel(username, password);
        u.setName(name);
        return u;
    }
}
