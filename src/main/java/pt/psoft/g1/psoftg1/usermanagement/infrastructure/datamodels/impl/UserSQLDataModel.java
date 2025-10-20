package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "T_USER")
@EntityListeners(AuditingEntityListener.class)
@Profile("jpa")
@Primary
@Getter
@Setter
public class UserSQLDataModel implements UserDataModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "USER_ID")
    private Long id;

    @Version
    private Long version;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime modifiedAt;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(nullable = false)
    private String modifiedBy;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(unique = true, nullable = false)
    @Email
    @NotNull
    @NotBlank
    private String username;

    @Column(nullable = false)
    @NotNull
    @NotBlank
    private String password;

    @Embedded
    private NameDataModel name;

    @ElementCollection(fetch = FetchType.EAGER)
    private final Set<Role> authorities = new HashSet<>();

    @Column(name = "photo_uri")
    private String photoURI;

    protected UserSQLDataModel() {
        // for JPA / factories
    }

    public UserSQLDataModel(String username, String password, Role initialRole) {
        this.username = username;
        this.password = password;
        if (initialRole != null) this.authorities.add(initialRole);
    }

    public UserSQLDataModel(String username, String password, NameDataModel name, Role initialRole) {
        this(username, password, initialRole);
        this.name = name;
    }

    // --- Implementação do contrato UserDataModel (overrides explícitos) ---

    @Override
    public Long getId() {
        return this.id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public Long getVersion() {
        return this.version;
    }

    @Override
    public void setVersion(Long version) {
        this.version = version;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public NameDataModel getName() {
        return this.name;
    }

    @Override
    public void setName(NameDataModel name) {
        this.name = name;
    }

    @Override
    public Set<String> getRoles() {
        // usa toString() para evitar depender de name() específico
        return this.authorities.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Override
    public void setRoles(Set<String> roles) {
        this.authorities.clear();
        if (roles == null) return;
        for (String r : roles) {
            if (r == null) continue;
            Role role = stringToRole(r);
            if (role != null) this.authorities.add(role);
            // se não for possível mapear, ignoramos (preserva compatibilidade)
        }
    }

    // tenta várias estratégias por reflexão para obter/instanciar um Role a partir de String
    private Role stringToRole(String r) {
        if (r == null) return null;

        // 1) static valueOf(String)
        try {
            Method m = Role.class.getMethod("valueOf", String.class);
            Object rv = m.invoke(null, r);
            if (rv instanceof Role) return (Role) rv;
        } catch (Throwable ignored) {}

        // 2) static from/of/fromString(String)
        for (String name : new String[]{"from", "of", "fromString"}) {
            try {
                Method m = Role.class.getMethod(name, String.class);
                Object rv = m.invoke(null, r);
                if (rv instanceof Role) return (Role) rv;
            } catch (Throwable ignored) {}
        }

        // 3) enum-like values() iteration (se Role for enum)
        try {
            Method values = Role.class.getMethod("values");
            Object arr = values.invoke(null);
            if (arr instanceof Object[]) {
                for (Object o : (Object[]) arr) {
                    if (o != null && r.equalsIgnoreCase(o.toString())) return (Role) o;
                }
            }
        } catch (Throwable ignored) {}

        // 4) try constructor with String
        try {
            Constructor<?> ctor = Role.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            Object inst = ctor.newInstance(r);
            if (inst instanceof Role) return (Role) inst;
        } catch (Throwable ignored) {}

        return null;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    @Override
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getPhotoURI() {
        return this.photoURI;
    }

    @Override
    public void setPhotoURI(String photoURI) {
        this.photoURI = photoURI;
    }
}
