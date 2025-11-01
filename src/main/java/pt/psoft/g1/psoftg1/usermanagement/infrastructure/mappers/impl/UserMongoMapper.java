package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.mongo.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.UserMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;
import pt.psoft.g1.psoftg1.usermanagement.model.User;

import java.util.HashSet;
import java.util.Set;

/**
 * Mapper class responsible for converting between {@link User} domain models
 * and {@link UserMongoDataModel} MongoDB data representations.
 * <p>
 * This mapper ensures consistency between the domain and persistence layers
 * when using the MongoDB profile, mirroring the behavior of {@code UserSQLMapper}
 * for relational persistence.
 * </p>
 */
@Profile("mongodb")
@Component
public class UserMongoMapper {

    /**
     * Converts a {@link UserMongoDataModel} to a {@link User} domain object.
     *
     * @param entity the MongoDB user data model
     * @return the mapped {@link User} domain object, or {@code null} if the input is {@code null}
     */
    public User toModel(UserMongoDataModel entity) {
        if (entity == null) {
            return null;
        }

        User user = new User(entity.getUsername(), entity.getPassword());

        if (entity.getName() != null) {
            user.setName(entity.getName().getName());
        }

        if (entity.getAuthorities() != null) {
            for (Role role : entity.getAuthorities()) {
                user.addAuthority(new Role(role.getAuthority()));
            }
        }

        user.setEnabled(entity.isEnabled());
        return user;
    }

    /**
     * Converts a {@link User} domain object to a {@link UserMongoDataModel} for persistence.
     *
     * @param model the domain user object
     * @return the mapped {@link UserMongoDataModel}, or {@code null} if the input is {@code null}
     */
    public UserMongoDataModel toEntity(User model) {
        if (model == null) {
            return null;
        }

        NameDataModel nameDataModel = null;
        if (model.getName() != null) {
            nameDataModel = new NameDataModel(model.getName().getName());
        }

        Set<Role> roles = model.getAuthorities() != null ? model.getAuthorities() : new HashSet<>();
        Role primaryRole = roles.isEmpty() ? new Role("USER") : roles.iterator().next();

        UserMongoDataModel entity = new UserMongoDataModel(
                model.getUsername(),
                model.getPassword(),
                nameDataModel,
                primaryRole
        );

        entity.setEnabled(model.isEnabled());
        return entity;
    }
}
