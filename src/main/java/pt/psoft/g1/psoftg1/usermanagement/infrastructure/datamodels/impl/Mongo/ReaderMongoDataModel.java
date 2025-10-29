package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Document;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

/**
 * MongoDB data model for the {@link pt.psoft.g1.psoftg1.usermanagement.model.Reader} entity.
 */
@Document(collection = "users")
@Profile("mongodb")
public class ReaderMongoDataModel extends UserMongoDataModel{

    /**
     * Default constructor for MongoDB object mapping.
     */
    protected ReaderMongoDataModel() {
        // for ORM / mapping only
    }

    /**
     * Constructs a new ReaderMongoDataModel instance.
     *
     * @param username the reader's username
     * @param password the reader's encrypted password
     * @param role     the reader's role (usually {@code Role.READER})
     */
    public ReaderMongoDataModel(String username, String password, Role role) {
        super(username, password, role);
    }
}
