package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.mapping.Document;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

/**
 * MongoDB data model for the {@link pt.psoft.g1.psoftg1.usermanagement.model.Librarian} entity.
 * <p>
 * This class represents a librarian user in the MongoDB database.
 * It extends {@link UserMongoDataModel} to inherit all user-related
 * fields such as username, password, name, and assigned roles.
 * </p>
 *
 * <p>
 * The document is stored in the "librarians" collection, separated
 * from general users for clearer role-based distinction in MongoDB.
 * </p>
 */
@Document(collection = "users")
@Profile("mongodb")
public class
 LibrarianMongoDataModel extends UserMongoDataModel{

    /**
     * Default constructor for MongoDB mapping.
     */
    protected LibrarianMongoDataModel() {
        // for document mapping only
    }

    /**
     * Constructs a new LibrarianMongoDataModel with username, password, and role.
     *
     * @param username the librarian's unique username
     * @param password the librarian's encrypted password
     * @param role     the librarian's assigned role
     */
    public LibrarianMongoDataModel(String username, String password, Role role) {
        super(username, password, role);
    }
}
