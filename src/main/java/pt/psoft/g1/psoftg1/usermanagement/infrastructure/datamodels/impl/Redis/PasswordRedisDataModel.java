package pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

@Getter
@Setter
@NoArgsConstructor
@RedisHash("password")
public class PasswordRedisDataModel {
    private String password;

    private final String regexValid = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9\\W]).{8,}$";

    public PasswordRedisDataModel(String newPasswd) {
        setPassword(newPasswd);
    }

    public void setPassword(String newPasswd) {
        if(newPasswd == null || newPasswd.isEmpty() || !newPasswd.matches(regexValid)) {
            throw new IllegalArgumentException("Given Password is not valid. It must contain at least 8 characters, 1 upper case letter, 1 lower case letter and 1 number or special character.");
        }
        this.password = newPasswd;
    }

    @Override
    public String toString() {
        return password;
    }
}
