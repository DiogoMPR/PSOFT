package pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderDataModel;

import java.util.ArrayList;
import java.util.List;

@RedisHash(value = "reader", timeToLive = 3600)
@NoArgsConstructor
@Getter
@Setter
public class ReaderRedisDataModel implements ReaderDataModel {

    @Id
    private Long pk;

    private String readerNumber;
    private String name;
    private String email;
    private String phoneNumber;
    private String photoURI;
    private Long version;

    // interests as genre names or ids - store as strings for cache
    private List<String> interests = new ArrayList<>();

    public ReaderRedisDataModel(Long pk, String readerNumber, String name, String email,
                                String phoneNumber, String photoURI, Long version, List<String> interests) {
        this.pk = pk;
        this.readerNumber = readerNumber;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.photoURI = photoURI;
        this.version = version;
        this.interests = interests != null ? interests : new ArrayList<>();
    }
}
