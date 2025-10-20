package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.LibrarianSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserSQLDataModel;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserSQLDataModelFactory;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.LibrarianSQLDataModelFactory;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModelFactory;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserDataModel;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserMapper;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
@Profile({"jpa", "jpa_redis"})
public class UserSQLMapper implements UserMapper {

    private final UserSQLDataModelFactory userFactory;
    private final LibrarianSQLDataModelFactory librarianFactory;
    private final ReaderSQLDataModelFactory readerFactory;

    @Autowired
    public UserSQLMapper(UserSQLDataModelFactory userFactory,
                         LibrarianSQLDataModelFactory librarianFactory,
                         ReaderSQLDataModelFactory readerFactory) {
        this.userFactory = userFactory;
        this.librarianFactory = librarianFactory;
        this.readerFactory = readerFactory;
    }

    @Override
    public User toDomain(UserDataModel dataModel) {
        if (dataModel == null) return null;
        // espera um UserSQLDataModel (ou subclasse)
        if (!(dataModel instanceof UserSQLDataModel)) {
            // tentativa de fallback: tentar usar reflection para obter campos básicos
            return toDomainFallback(dataModel);
        }
        UserSQLDataModel dm = (UserSQLDataModel) dataModel;

        String username = safeCall(dm, "getUsername");
        String password = safeCall(dm, "getPassword");
        String name = mapNameFromDataModel(dm);

        User u;
        if (dm instanceof LibrarianSQLDataModel) {
            try {
                u = Librarian.newLibrarian(username, password, name);
            } catch (Throwable ignored) {
                u = new Librarian(username, password);
                safeInvokeSetter(u, "setName", name);
            }
        } else {
            try {
                u = Reader.newReader(username, password, name);
            } catch (Throwable ignored) {
                u = new Reader(username, password);
                safeInvokeSetter(u, "setName", name);
            }
        }

        // preencher campos opcionais
        safeInvokeSetter(u, "setId", safeGetLong(dm, "getId", "getPk"));
        safeInvokeSetter(u, "setVersion", safeGetLong(dm, "getVersion"));
        safeInvokeSetter(u, "setCreatedAt", safeGetObject(dm, "getCreatedAt"));
        Boolean enabled = safeGetBoolean(dm, "isEnabled", "getEnabled");
        if (enabled != null) safeInvokeSetter(u, "setEnabled", enabled);

        // tentar mapear authorities/roles se existirem
        try {
            Object auth = call(dm, "getAuthorities");
            if (auth instanceof Set) {
                @SuppressWarnings("unchecked")
                Set<?> set = (Set<?>) auth;
                // assumimos que o domínio tem setAuthorities(Set<Role>) - se existir
                safeInvokeSetter(u, "setAuthorities", set);
            } else if (auth instanceof Iterable) {
                Set<Object> roles = new HashSet<>();
                for (Object o : (Iterable<?>) auth) roles.add(o);
                safeInvokeSetter(u, "setAuthorities", roles);
            }
        } catch (Throwable ignored) {}

        return u;
    }

    @Override
    public UserDataModel toDataModel(User user) {
        if (user == null) return null;

        UserSQLDataModel dm;
        if (user instanceof Librarian) {
            dm = librarianFactory.create();
        } else if (user instanceof Reader) {
            dm = readerFactory.create();
        } else {
            dm = userFactory.create();
        }

        // campos básicos
        safeInvokeSetter(dm, "setUsername", safeCall(user, "getUsername"));
        String pwd = safeCall(user, "getPassword");
        if (pwd == null) pwd = ""; // evita null que causa IllegalArgumentException no domain
        safeInvokeSetter(dm, "setPassword", pwd);

        // name -> tentar NameDataModel se existir setter adequado
        Object nameObj = safeCallObject(user, "getName");
        if (nameObj != null) {
            try {
                Method m = dm.getClass().getMethod("setName", NameDataModel.class);
                NameDataModel nd = new NameDataModel(nameObj.toString());
                m.invoke(dm, nd);
            } catch (Throwable ignored) {
                safeInvokeSetter(dm, "setName", nameObj.toString());
            }
        }

        // authorities/roles
        try {
            Object auth = safeCallObject(user, "getAuthorities");
            if (auth != null) safeInvokeSetter(dm, "setAuthorities", auth);
        } catch (Throwable ignored) {}

        // outros opcionais
        safeInvokeSetter(dm, "setId", safeGetLongFromUser(user, "getId", "getPk"));
        safeInvokeSetter(dm, "setVersion", safeGetLongFromUser(user, "getVersion"));
        safeInvokeSetter(dm, "setCreatedAt", safeGetObjectFromUser(user, "getCreatedAt"));
        Boolean enabled = safeGetBooleanFromUser(user, "isEnabled", "getEnabled");
        if (enabled != null) safeInvokeSetter(dm, "setEnabled", enabled);

        return dm;
    }

    // ---------- fallback + helpers ----------
    private User toDomainFallback(UserDataModel dataModel) {
        try {
            String username = safeCallObjectToString(dataModel, "getUsername");
            String password = safeCallObjectToString(dataModel, "getPassword");
            String name = safeCallObjectToString(dataModel, "getName");
            User u;
            if (safeCallObjectToString(dataModel, "getRoles") != null &&
                    safeCallObjectToString(dataModel, "getRoles").toUpperCase().contains("LIBRARIAN")) {
                u = new Librarian(username, password);
            } else {
                u = new Reader(username, password);
            }
            safeInvokeSetter(u, "setName", name);
            safeInvokeSetter(u, "setId", safeGetLong(dataModel, "getId", "getPk"));
            return u;
        } catch (Throwable t) {
            return null;
        }
    }

    private String mapNameFromDataModel(UserSQLDataModel dm) {
        try {
            Object nameObj = call(dm, "getName");
            if (nameObj == null) return null;
            return nameObj.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Object call(Object target, String method) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(method);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private Object safeCallObject(Object target, String method) {
        return call(target, method);
    }

    private String safeCall(Object target, String method) {
        Object v = call(target, method);
        return v == null ? null : v.toString();
    }

    private Long safeGetLong(UserDataModel dm, String... methods) {
        if (dm == null) return null;
        for (String m : methods) {
            Object v = call(dm, m);
            if (v == null) continue;
            if (v instanceof Number) return ((Number) v).longValue();
            try { return Long.parseLong(v.toString()); } catch (Throwable ignored) {}
        }
        return null;
    }

    private Object safeGetObject(UserDataModel dm, String... methods) {
        if (dm == null) return null;
        for (String m : methods) {
            Object v = call(dm, m);
            if (v != null) return v;
        }
        return null;
    }

    private Long safeGetLongFromUser(Object user, String... methods) {
        for (String m : methods) {
            Object v = call(user, m);
            if (v == null) continue;
            if (v instanceof Number) return ((Number) v).longValue();
            try { return Long.parseLong(v.toString()); } catch (Throwable ignored) {}
        }
        return null;
    }

    private Object safeGetObjectFromUser(Object user, String method) {
        return call(user, method);
    }

    private Boolean safeGetBoolean(UserDataModel dm, String... methods) {
        for (String m : methods) {
            Object v = call(dm, m);
            if (v == null) continue;
            if (v instanceof Boolean) return (Boolean) v;
            return Boolean.parseBoolean(v.toString());
        }
        return null;
    }

    private Boolean safeGetBooleanFromUser(Object user, String... methods) {
        for (String m : methods) {
            Object v = call(user, m);
            if (v == null) continue;
            if (v instanceof Boolean) return (Boolean) v;
            return Boolean.parseBoolean(v.toString());
        }
        return null;
    }

    private String safeCallObjectToString(Object target, String method) {
        Object v = safeCallObject(target, method);
        return v == null ? null : v.toString();
    }

    private void safeInvokeSetter(Object target, String setterName, Object value) {
        if (target == null || setterName == null) return;
        try {
            Method[] methods = target.getClass().getMethods();
            for (Method m : methods) {
                if (!m.getName().equals(setterName) || m.getParameterCount() != 1) continue;
                Class<?> param = m.getParameterTypes()[0];
                if (value == null && param.isPrimitive()) continue;
                try {
                    if (value != null && !param.isAssignableFrom(value.getClass())) {
                        if ((param == long.class || param == Long.class) && value instanceof Number) {
                            m.invoke(target, ((Number) value).longValue());
                            return;
                        }
                        if ((param == int.class || param == Integer.class) && value instanceof Number) {
                            m.invoke(target, ((Number) value).intValue());
                            return;
                        }
                        m.invoke(target, value.toString());
                        return;
                    } else {
                        m.invoke(target, value);
                        return;
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    // --- concrete bridges expected by repositories ---
    public UserSQLDataModel toEntity(User user) {
        return (UserSQLDataModel) toDataModel(user);
    }

    public ReaderSQLDataModel toEntity(Reader reader) {
        return (ReaderSQLDataModel) toDataModel(reader);
    }

    public LibrarianSQLDataModel toEntity(Librarian librarian) {
        return (LibrarianSQLDataModel) toDataModel(librarian);
    }

    public User toModel(UserSQLDataModel dm) {
        return toDomain(dm);
    }

    public Reader toModel(ReaderSQLDataModel dm) {
        return (Reader) toDomain(dm);
    }

    public Librarian toModel(LibrarianSQLDataModel dm) {
        return (Librarian) toDomain(dm);
    }
}