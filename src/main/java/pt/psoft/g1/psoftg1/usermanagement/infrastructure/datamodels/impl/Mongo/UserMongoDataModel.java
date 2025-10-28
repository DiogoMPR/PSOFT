package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * MongoDB data model for the {@link pt.psoft.g1.psoftg1.usermanagement.model.User} entity.
 * <p>
 * This class serves as the MongoDB representation of a user within the system.
 * It stores user credentials, roles, audit metadata (creation/modification timestamps and users),
 * and general profile information such as name and enabled status.
 * </p>
 */
@Getter
@Setter
@Document(collection = "users")
@Profile("mongodb")
public class UserMongoDataModel {

    /** Unique identifier for the user document. */
    @Id
    private String id;

    /** Version number for optimistic locking. */
    @Version
    private Long version;

    /** Timestamp when the document was first created. */
    @CreatedDate
    @Field("createdAt")
    private LocalDateTime createdAt;

    /** Timestamp when the document was last modified. */
    @LastModifiedDate
    @Field("modifiedAt")
    private LocalDateTime modifiedAt;

    /** Username (or ID) of the user who created this record. */
    @CreatedBy
    @Field("createdBy")
    private String createdBy;

    /** Username (or ID) of the user who last modified this record. */
    @LastModifiedBy
    @Field("modifiedBy")
    private String modifiedBy;

    /** Indicates whether the user account is enabled. */
    private boolean enabled = true;

    /** Unique username used for login and identification. */
    @Field("username")
    private String username;

    /** Encrypted password associated with the user. */
    @Field("password")
    private String password;

    /** Embedded name data for the user. */
    @Field("name")
    private pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel name;

    /** Set of roles or authorities assigned to the user. */
    @Field("authorities")
    private Set<Role> authorities = new HashSet<>();

    /**
     * Default constructor for MongoDB object mapping.
     */
    protected UserMongoDataModel() {
        // for ORM / document mapping only
    }

    /**
     * Constructs a new UserMongoDataModel with username, password, and role.
     *
     * @param username the user's unique username
     * @param password the user's encrypted password
     * @param role     the user's assigned role
     */
    public UserMongoDataModel(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.authorities.add(role);
    }

    /**
     * Constructs a new UserMongoDataModel with username, password, name, and role.
     *
     * @param username the user's unique username
     * @param password the user's encrypted password
     * @param name     the user's name data
     * @param role     the user's assigned role
     */
    public UserMongoDataModel(String username, String password, pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel name, Role role) {
        this(username, password, role);
        this.name = name;
    }
}
