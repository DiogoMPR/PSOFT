package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@RedisHash(value = "user", timeToLive = 3600) // TTL 1 hora (ajusta se necessário)
@Getter
@Setter
@NoArgsConstructor
public class UserRedisDataModel {

    @Id
    private Long id;

    private String username;
    private String password; // pode conter hash
    private String nameValue; // representação simples do Name
    private Set<String> roles = new HashSet<>();
    private boolean enabled = true;
    private LocalDateTime createdAt;
    private Long version;

    // campos opcionais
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

    // helpers (opcionais)
    public String getName() {
        return this.nameValue;
    }

    public void setName(String name) {
        this.nameValue = name;
    }
}
