package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.NameRedisDataModel;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@RedisHash(value = "user", timeToLive = 3600)
@Getter
@Setter
@NoArgsConstructor
public class UserRedisDataModel {

    @Id
    private String id;

    private String username;
    private PasswordRedisDataModel password;
    private NameRedisDataModel name;
    private Set<RoleRedisDataModel> roles = new HashSet<>();
    private boolean enabled = true;
    private LocalDateTime createdAt;
    private Long version;
    private String photoURI;

    public UserRedisDataModel(String id, String username, PasswordRedisDataModel password, NameRedisDataModel name, Set<RoleRedisDataModel> roles, boolean enabled, LocalDateTime createdAt, Long version, String photoURI) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.roles = roles == null ? new HashSet<>() : roles;
        this.enabled = enabled;
        this.createdAt = createdAt;
        this.version = version;
        this.photoURI = photoURI;
    }

    public String getNameValue() {
        return this.name == null ? null : this.name.toString();
    }

    public void setNameValue(String name) {
        this.name = name == null ? null : new NameRedisDataModel(name);
    }

    public String getPasswordValue() {
        return this.password == null ? null : this.password.toString();
    }

    public void setPasswordValue(String password) {
        this.password = password == null ? null : new PasswordRedisDataModel(password);
    }
}
