package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisHash;

import java.time.LocalDate;

@Getter
@Setter
@RedisHash("readerNumber")
public class ReaderNumberRedisDataModel {
    private String readerNumber;

    protected ReaderNumberRedisDataModel() {}

    public ReaderNumberRedisDataModel(int year, int number) {
        this.readerNumber = year + "/" + number;
    }

    public ReaderNumberRedisDataModel(int number) {
        this.readerNumber = LocalDate.now().getYear() + "/" + number;
    }

    public ReaderNumberRedisDataModel(String readerNumber) {
        this.readerNumber = readerNumber;
    }

    @Override
    public String toString() {
        return this.readerNumber;
    }
}
