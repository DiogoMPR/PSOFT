package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDate;

@Getter
@Setter
@RedisHash("birthDate")
public class BirthDateRedisDataModel {
    private LocalDate birthDate;

    protected BirthDateRedisDataModel() {}

    public BirthDateRedisDataModel(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public BirthDateRedisDataModel(int year, int month, int day) {
        this.birthDate = LocalDate.of(year, month, day);
    }

    @Override
    public String toString() {
        return birthDate != null ? birthDate.toString() : null;
    }
}
