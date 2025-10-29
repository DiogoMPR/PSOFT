package pt.psoft.g1.psoftg1.usermanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis.*;
import pt.psoft.g1.psoftg1.usermanagement.model.Librarian;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.User;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameRedisDataModel;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class UserRedisMapper {

    // Converter domínio -> RedisDataModel
    public UserRedisDataModel toDataModel(User user) {
        if (user == null) return null;

        // Extrair roles como RoleRedisDataModel
        Set<RoleRedisDataModel> roles = extractRoles(user).stream()
                .map(RoleRedisDataModel::new)
                .collect(Collectors.toSet());

        // Extrair password como PasswordRedisDataModel
        PasswordRedisDataModel password = null;
        String pwd = extractString(user, "password");
        if (pwd != null) password = new PasswordRedisDataModel(pwd);

        // Extrair name como NameRedisDataModel
        NameRedisDataModel name = null;
        String n = extractName(user);
        if (n != null) name = new NameRedisDataModel(n);

        return new UserRedisDataModel(
                extractString(user, "id", "pk", "userId"),
                extractString(user, "username"),
                password,
                name,
                roles,
                safeIsEnabled(user),
                extractLocalDateTime(user, "createdAt", "created"),
                extractLong(user, "version"),
                null
        );
    }

    // Converter RedisDataModel -> domínio
    public User toDomain(UserRedisDataModel dm) {
        if (dm == null) return null;
        final String username = dm.getUsername();
        final String password = dm.getPassword() != null ? dm.getPassword().toString() : null;
        final String name = dm.getName() != null ? dm.getName().toString() : null;

        User u;
        if (dm.getRoles() != null && dm.getRoles().stream().anyMatch(r -> r.getAuthority().toUpperCase().contains("LIBRARIAN"))) {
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

        // Roles (caso o domínio suporte setRoles/setAuthorities)
        if (dm.getRoles() != null && !dm.getRoles().isEmpty()) {
            Set<String> roleStrings = dm.getRoles().stream().map(RoleRedisDataModel::getAuthority).collect(Collectors.toSet());
            invokeSetterIfExists(u, "setRoles", roleStrings);
            invokeSetterIfExists(u, "setAuthorities", roleStrings);
        }

        return u;
    }

    // --- Métodos auxiliares (iguais ao teu original, mas adaptados para os novos tipos) ---

    private Object extractFieldValue(Object target, String... names) {
        if (target == null) return null;
        for (String n : names) {
            try {
                Field f = target.getClass().getDeclaredField(n);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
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

    private String extractString(Object target, String... names) {
        Object v = extractFieldValue(target, names);
        if (v == null) return null;
        return v.toString();
    }

    private LocalDateTime extractLocalDateTime(Object target, String... names) {
        Object v = extractFieldValue(target, names);
        if (v == null) return null;
        if (v instanceof LocalDateTime) return (LocalDateTime) v;
        try {
            return LocalDateTime.parse(v.toString());
        } catch (Throwable ignored) {}
        return null;
    }

    private Set<String> extractRoles(User user) {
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
        return roles;
    }

    private String extractName(User user) {
        try {
            if (user.getName() != null) return user.getName().toString();
        } catch (Throwable ignored) {
            Object n = extractFieldValue(user, "name");
            if (n != null) return n.toString();
        }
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
        try {
            Field f = u.getClass().getDeclaredField("name");
            f.setAccessible(true);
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
        } catch (Throwable ignore) {}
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
}
