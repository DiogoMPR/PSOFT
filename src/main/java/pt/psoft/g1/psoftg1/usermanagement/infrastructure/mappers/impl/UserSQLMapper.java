package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.LibrarianSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.RoleSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.UserSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@Profile({"jpa", "jpa_redis"})
public class UserSQLMapper {

    public User toDomain(UserSQLDataModel dm) {
        if (dm == null) return null;

        String username = dm.getUsername();
        String password = dm.getPassword();
        String name = dm.getName() != null ? dm.getName().toString() : null;
        Set<RoleSQLDataModel> authorities = dm.getAuthorities();

        User u;
        if (dm instanceof LibrarianSQLDataModel) {
            u = Librarian.newLibrarian(username, password, name);
        } else if (dm instanceof ReaderSQLDataModel) {
            u = Reader.newReader(username, password, name);
        } else {
            u = new User(username, password);
            if (name != null) u.setName(name);
        }

        // Preencher campos opcionais
        try { u.setId(dm.getId()); } catch (Exception ignored) {}
        try { u.setVersion(dm.getVersion()); } catch (Exception ignored) {}
        try { u.setCreatedAt(dm.getCreatedAt()); } catch (Exception ignored) {}
        try { u.setEnabled(dm.isEnabled()); } catch (Exception ignored) {}
        if (authorities != null) {
            // Converte para Set<Role>
            Set<Role> domainRoles = authorities.stream()
                .map(r -> new Role(r.getAuthority()))
                .collect(Collectors.toSet());
            try { u.setAuthorities(domainRoles); } catch (Exception ignored) {}
        }

        return u;
    }

    public UserSQLDataModel toDataModel(User user) {
        if (user == null) return null;

        String username = user.getUsername();
        String password = user.getPassword();
        String name = user.getName() != null ? user.getName().toString() : null;
        Set<?> authorities = user.getAuthorities();

        UserSQLDataModel dm;
        if (user instanceof Librarian) {
            dm = LibrarianSQLDataModel.newLibrarian(username, password, name);
        } else if (user instanceof Reader) {
            dm = ReaderSQLDataModel.newReader(username, password, name);
        } else {
            dm = UserSQLDataModel.newUser(username, password, name);
        }

        try { dm.setId(user.getId()); } catch (Exception ignored) {}

        try { dm.setEnabled(user.isEnabled()); } catch (Exception ignored) {}
        try { dm.setName(name); } catch (Exception ignored) {}
        try { dm.setPassword(password); } catch (Exception ignored) {}
        try { dm.setVersion(user.getVersion()); } catch (Exception ignored) {}
        try { dm.setCreatedAt(user.getCreatedAt()); } catch (Exception ignored) {}
        if (authorities != null) {
            for (Object auth : authorities) {
                if (auth instanceof RoleSQLDataModel) {
                    dm.addAuthority((RoleSQLDataModel) auth);
                } else if (auth instanceof String) {
                    dm.addAuthority(new RoleSQLDataModel((String) auth));
                }
            }
        }

        return dm;
    }

}