package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.UserRedisDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserDataModel;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserMapper;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class UserRedisMapper implements UserMapper {

    // concrete converter returning concrete Redis datamodel
    public UserRedisDataModel toRedisDataModel(User user) {
        if (user == null) return null;
        Set<String> roles = new HashSet<>();
        try {
            if (user.getAuthorities() != null) {
                user.getAuthorities().forEach(a -> {
                    try { roles.add(a.getAuthority()); } catch (Throwable t) { if (a != null) roles.add(a.toString()); }
                });
            }
        } catch (Throwable ignored) {
            Object rolesField = extractFieldValue(user, "roles", "authorities");
            if (rolesField instanceof Iterable) {
                for (Object o : (Iterable<?>) rolesField) {
                    if (o == null) continue;
                    roles.add(o.toString());
                }
            }
        }

        String nameVal = null;
        try {
            if (user.getName() != null) nameVal = user.getName().toString();
        } catch (Throwable ignored) {
            Object n = extractFieldValue(user, "name");
            if (n != null) nameVal = n.toString();
        }

        Long id = extractLong(user, "id", "pk", "userId");
        Long version = extractLong(user, "version");
        LocalDateTime createdAt = extractLocalDateTime(user, "createdAt", "created");

        String username = null;
        try { username = user.getUsername(); } catch (Throwable ignored) { Object u = extractFieldValue(user, "username"); if (u != null) username = u.toString(); }

        String password = null;
        try { password = user.getPassword(); } catch (Throwable ignored) { Object p = extractFieldValue(user, "password"); if (p != null) password = p.toString(); }

        return new UserRedisDataModel(
                id,
                username,
                password,
                nameVal,
                roles,
                safeIsEnabled(user),
                createdAt,
                version,
                null
        );
    }

    // concrete Redis -> domain
    public User toDomainFromRedis(UserRedisDataModel dm) {
        if (dm == null) return null;
        final String username = dm.getUsername();
        final String password = dm.getPassword();
        final String name = dm.getName() != null ? dm.getName().getName() : null;

        User u;
        if (dm.getRoles() != null && dm.getRoles().stream().anyMatch(r -> r.toUpperCase().contains("LIBRARIAN"))) {
            try {
                u = Librarian.newLibrarian(username, password, name);
            } catch (Exception ex) {
                u = new Librarian(username, password);
                safeSetName(u, name);
            }
        } else {
            try {
                u = Reader.newReader(username, password, name);
            } catch (Exception ex) {
                u = new Reader(username, password);
                safeSetName(u, name);
            }
        }

        if (dm.getId() != null) {
            invokeSetterIfExists(u, "setId", dm.getId());
            invokeSetterIfExists(u, "setPk", dm.getId());
        }
        if (dm.getVersion() != null) {
            invokeSetterIfExists(u, "setVersion", dm.getVersion());
        }
        if (dm.getCreatedAt() != null) {
            invokeSetterIfExists(u, "setCreatedAt", dm.getCreatedAt());
        }
        invokeSetterIfExists(u, "setEnabled", dm.isEnabled());

        return u;
    }

    // ----- interface methods (bridges) -----
    @Override
    public User toDomain(UserDataModel dataModel) {
        if (dataModel == null) return null;
        if (dataModel instanceof UserRedisDataModel) {
            return toDomainFromRedis((UserRedisDataModel) dataModel);
        }
        // fallback: try to build a Redis DM and convert
        try {
            UserRedisDataModel dm = new UserRedisDataModel();
            safeInvokeSetter(dm, "setId", call(dataModel, "getId"));
            safeInvokeSetter(dm, "setUsername", call(dataModel, "getUsername"));
            safeInvokeSetter(dm, "setPassword", call(dataModel, "getPassword"));
            // map NameDataModel -> nameValue
            Object nameObj = call(dataModel, "getName");
            if (nameObj instanceof NameDataModel) dm.setName((NameDataModel) nameObj);
            safeInvokeSetter(dm, "setRoles", call(dataModel, "getRoles"));
            safeInvokeSetter(dm, "setEnabled", call(dataModel, "isEnabled"));
            safeInvokeSetter(dm, "setCreatedAt", call(dataModel, "getCreatedAt"));
            safeInvokeSetter(dm, "setVersion", call(dataModel, "getVersion"));
            return toDomainFromRedis(dm);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public UserRedisDataModel toDataModel(User user) {
        return toRedisDataModel(user);
    }

    private Object extractFieldValue(Object target, String... names) {
        if (target == null) return null;
        for (String n : names) {
            try {
                Field f = target.getClass().getDeclaredField(n);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                // tentar superclasse
                try {
                    Field f2 = target.getClass().getSuperclass().getDeclaredField(n);
                    f2.setAccessible(true);
                    return f2.get(target);
                } catch (Throwable ignored) {}
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private Long extractLong(Object target, String... names) {
        Object v = extractFieldValue(target, names);
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.parseLong(v.toString()); } catch (Throwable ignored) {}
        return null;
    }

    private LocalDateTime extractLocalDateTime(Object target, String... names) {
        Object v = extractFieldValue(target, names);
        if (v == null) return null;
        if (v instanceof LocalDateTime) return (LocalDateTime) v;
        // se for String, tenta parse (opcional)
        try {
            return LocalDateTime.parse(v.toString());
        } catch (Throwable ignored) {}
        return null;
    }

    private boolean safeIsEnabled(User u) {
        try { return u.isEnabled(); } catch (Throwable ignored) {
            Object v = extractFieldValue(u, "enabled", "isEnabled");
            if (v instanceof Boolean) return (Boolean) v;
            return true;
        }
    }

    private void safeSetName(User u, String name) {
        if (name == null) return;
        try {
            Method m = u.getClass().getMethod("setName", String.class);
            m.invoke(u, name);
            return;
        } catch (Throwable ignored) {}
        // fallback reflection to field
        try {
            Field f = u.getClass().getDeclaredField("name");
            f.setAccessible(true);
            // se o tipo for Name, tentar criar; caso contrário, set string
            if (f.getType().getSimpleName().equals("Name")) {
                try {
                    Class<?> nameCls = Class.forName("pt.psoft.g1.psoftg1.shared.model.Name");
                    Object nameInst = nameCls.getDeclaredConstructor(String.class).newInstance(name);
                    f.set(u, nameInst);
                } catch (Throwable ignored) {
                    f.set(u, name);
                }
            } else {
                f.set(u, name);
            }
        } catch (Throwable ignored) {}
    }

    // --- reflection setter invoker ---
    private void invokeSetterIfExists(Object target, String setterName, Object value) {
        if (target == null || setterName == null) return;
        try {
            Method[] methods = target.getClass().getMethods();
            for (Method m : methods) {
                if (!m.getName().equals(setterName) || m.getParameterCount() != 1) continue;
                Class<?> param = m.getParameterTypes()[0];
                if (isParameterCompatible(param, value)) {
                    m.setAccessible(true);
                    m.invoke(target, value);
                    return;
                }
            }
        } catch (Throwable ignore) {
            // não falhar mapeamento por falta de setter
        }
    }

    private boolean isParameterCompatible(Class<?> param, Object value) {
        if (value == null) {
            return !param.isPrimitive();
        }
        Class<?> valueClass = value.getClass();
        if (param.isAssignableFrom(valueClass)) return true;
        if (param.isPrimitive()) {
            Class<?> boxed = primitiveToWrapper(param);
            if (boxed != null && boxed.isAssignableFrom(valueClass)) return true;
        } else {
            Class<?> unboxed = wrapperToPrimitive(param);
            if (unboxed != null) {
                Class<?> boxed = primitiveToWrapper(unboxed);
                if (boxed != null && boxed.isAssignableFrom(valueClass)) return true;
            }
        }
        return false;
    }

    private Class<?> primitiveToWrapper(Class<?> primitive) {
        if (primitive == boolean.class) return Boolean.class;
        if (primitive == byte.class) return Byte.class;
        if (primitive == char.class) return Character.class;
        if (primitive == short.class) return Short.class;
        if (primitive == int.class) return Integer.class;
        if (primitive == long.class) return Long.class;
        if (primitive == float.class) return Float.class;
        if (primitive == double.class) return Double.class;
        return null;
    }

    private Class<?> wrapperToPrimitive(Class<?> wrapper) {
        if (wrapper == Boolean.class) return boolean.class;
        if (wrapper == Byte.class) return byte.class;
        if (wrapper == Character.class) return char.class;
        if (wrapper == Short.class) return short.class;
        if (wrapper == Integer.class) return int.class;
        if (wrapper == Long.class) return long.class;
        if (wrapper == Float.class) return float.class;
        if (wrapper == Double.class) return double.class;
        return null;
    }

    // reflection helper usado por esta classe e esperado pelas delegações/bridges
    private Object call(Object target, String method) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(method);
            return m.invoke(target);
        } catch (Throwable ignored) { }
        return null;
    }

    // overload público para chamadas com a interface (evita erro de método inexistente)
    public Object call(UserDataModel target, String method) {
        return call((Object) target, method);
    }

    // safeInvokeSetter: invoca setter por reflexão (compatível com a restante implementação)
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
}
