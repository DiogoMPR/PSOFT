package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameDataModel;
import pt.psoft.g1.psoftg1.usermanagement.repositories.UserDataModel;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@RedisHash(value = "user", timeToLive = 3600)
@Getter
@Setter
@NoArgsConstructor
public class UserRedisDataModel implements UserDataModel {

    @Id
    private Long id;

    private String username;
    private String password; // pode conter hash
    private String nameValue; // representação simples do Name
    private Set<String> roles = new HashSet<>();
    private boolean enabled = true;
    private LocalDateTime createdAt;
    private Long version;
    private String photoURI;

    public UserRedisDataModel(Long id, String username, String password, String nameValue, Set<String> roles, boolean enabled, LocalDateTime createdAt, Long version, String photoURI) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nameValue = nameValue;
        this.roles = roles == null ? new HashSet<>() : roles;
        this.enabled = enabled;
        this.createdAt = createdAt;
        this.version = version;
        this.photoURI = photoURI;
    }

    // helper compatível com contrato UserDataModel
    @Override
    public NameDataModel getName() {
        return this.nameValue == null ? null : new NameDataModel(this.nameValue);
    }

    @Override
    public void setName(NameDataModel name) {
        this.nameValue = name == null ? null : name.getName();
    }

    // mantém compatibilidade com código existente (getNameValue / setName(String))
    public String getNameValue() {
        return this.nameValue;
    }

    public void setNameValue(String name) {
        this.nameValue = name;
    }
}
