package pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreMongoDataModel;
import pt.psoft.g1.psoftg1.genremanagement.infrastructure.mappers.impl.GenreMongoMapper;
import pt.psoft.g1.psoftg1.genremanagement.model.Genre;
import pt.psoft.g1.psoftg1.genremanagement.repositories.GenreRepository;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.BirthDateMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.PhoneNumberMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderDetailsMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Mongo.ReaderNumberMongoDataModel;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderRepository;
import pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Mongo.ReaderMongoDataModel;
import pt.psoft.g1.psoftg1.usermanagement.model.Reader;
import pt.psoft.g1.psoftg1.usermanagement.model.Role;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Mapper responsible for converting between domain {@link ReaderDetails} entities
 * and their MongoDB representations {@link ReaderDetailsMongoDataModel}.
 * <p>
 * This mapper isolates persistence details from the domain model,
 * allowing the application layer to remain independent of MongoDB specifics.
 * </p>
 */
@Component
@Profile("mongodb")
@RequiredArgsConstructor
public class ReaderDetailsMongoMapper {

    private final GenreRepository genreRepository;
    private final GenreMongoMapper genreMongoMapper;

    /**
     * Converts a domain model {@link ReaderDetails} into a MongoDB data model
     * representation ({@link ReaderDetailsMongoDataModel}).
     *
     * @param readerDetails the domain model
     * @return the corresponding MongoDB data model
     */
    public ReaderDetailsMongoDataModel toDataModel(ReaderDetails readerDetails) {
        if (readerDetails == null) return null;

        List<GenreMongoDataModel> interests = new ArrayList<>();
        if (readerDetails.getInterestList() != null) {
            for (Genre genre : readerDetails.getInterestList()) {
                interests.add(genreMongoMapper.toDataModel(genre));
            }
        }

        String photoUri = null;
        if (readerDetails.getPhoto() != null && readerDetails.getPhoto().getPhotoFile() != null) {
            photoUri = readerDetails.getPhoto().getPhotoFile().toString();
        }

        ReaderMongoDataModel readerMongo = null;
        if (readerDetails.getReader() != null) {
            var r = readerDetails.getReader();
            Role role = new Role(Role.READER);
            readerMongo = new ReaderMongoDataModel(r.getUsername(), r.getPassword(), role);
        }

        return new ReaderDetailsMongoDataModel(
                readerDetails.getPk(),
                readerDetails.getVersion() != null ? readerDetails.getVersion() : 0L,
                readerMongo,
                readerDetails.getReaderNumber() != null
                        ? new ReaderNumberMongoDataModel(readerDetails.getReaderNumber().toString())
                        : null,
                readerDetails.getBirthDate() != null
                        ? new BirthDateMongoDataModel(readerDetails.getBirthDate().getBirthDate())
                        : null,
                readerDetails.getPhoneNumber() != null
                        ? new PhoneNumberMongoDataModel(readerDetails.getPhoneNumber().toString())
                        : null,
                readerDetails.isGdprConsent(),
                readerDetails.isMarketingConsent(),
                readerDetails.isThirdPartySharingConsent(),
                photoUri,
                interests
        );
    }

    /**
     * Converts a MongoDB data model ({@link ReaderDetailsMongoDataModel})
     * back into the corresponding domain model ({@link ReaderDetails}).
     *
     * @param dataModel the MongoDB data model
     * @return the domain model representation
     */
    public ReaderDetails toDomain(ReaderDetailsMongoDataModel dataModel) {
        if (dataModel == null) return null;

        Reader reader = null;
        if (dataModel.getReader() != null) {
            var r = dataModel.getReader();
            reader = new Reader(r.getUsername(), r.getPassword());
        }

        List<Genre> genres = new ArrayList<>();
        if (dataModel.getInterestList() != null) {
            for (GenreMongoDataModel genreDm : dataModel.getInterestList()) {
                Genre g = genreMongoMapper.toDomain(genreDm);
                if (g != null) genres.add(g);
            }
        }

        String readerNumberStr = dataModel.getReaderNumber() != null
                ? dataModel.getReaderNumber().getReaderNumber()
                : "0";

        int readerNumberInt = 0;
        try {
            readerNumberInt = Integer.parseInt(readerNumberStr.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            readerNumberInt = 0; // fallback
        }

        ReaderDetails details = new ReaderDetails(
                readerNumberInt,
                reader,
                dataModel.getBirthDate() != null ? dataModel.getBirthDate().getBirthDate().toString() : null,
                dataModel.getPhoneNumber() != null ? dataModel.getPhoneNumber().getPhoneNumber() : null,
                dataModel.isGdprConsent(),
                dataModel.isMarketingConsent(),
                dataModel.isThirdPartySharingConsent(),
                dataModel.getPhotoURI(),
                genres
        );

        setFieldValue(details, "pk", dataModel.getId());
        setFieldValue(details, "version", dataModel.getVersion());

        return details;
    }

    /** Utility for setting private fields using reflection. */
    private void setFieldValue(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception ignored) {}
    }
}
