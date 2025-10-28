package pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.util.ArrayList;
import java.util.List;

@RedisHash(value = "reader", timeToLive = 3600)
@NoArgsConstructor
@Getter
@Setter
public class ReaderDetailsRedisDataModel {

    @Id
    private String pk;

    private ReaderNumberRedisDataModel readerNumber;
    private String name;
    private EmailAddressRedisDataModel email;
    private PhoneNumberRedisDataModel phoneNumber;
    private String photoURI;
    private Long version;
    private BirthDateRedisDataModel birthDate;

    // interests as genre names or ids - store as strings for cache
    private List<String> interests = new ArrayList<>();

    public ReaderDetailsRedisDataModel(String pk, ReaderNumberRedisDataModel readerNumber, String name, EmailAddressRedisDataModel email,
                                PhoneNumberRedisDataModel phoneNumber, String photoURI, Long version, BirthDateRedisDataModel birthDate, List<String> interests) {
        this.pk = pk;
        this.readerNumber = readerNumber;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.photoURI = photoURI;
        this.version = version;
        this.birthDate = birthDate;
        this.interests = interests != null ? interests : new ArrayList<>();
    }
}
