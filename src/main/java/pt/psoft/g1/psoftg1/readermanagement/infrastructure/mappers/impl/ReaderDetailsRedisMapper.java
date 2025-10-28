package pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.BirthDateRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.EmailAddressRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.PhoneNumberRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderDetailsRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Redis.ReaderNumberRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class ReaderDetailsRedisMapper {

    public ReaderDetailsRedisDataModel toDataModel(ReaderDetails readerDetails) {
        if (readerDetails == null) return null;

        ReaderDetailsRedisDataModel data = new ReaderDetailsRedisDataModel();

        try {
            // pk (private) via reflection
            Field pkField = ReaderDetails.class.getDeclaredField("pk");
            pkField.setAccessible(true);
            Object pkVal = pkField.get(readerDetails);
            if (pkVal instanceof String) {
                data.setPk((String) pkVal);
            }

            // version
            Field versionField = ReaderDetails.class.getDeclaredField("version");
            versionField.setAccessible(true);
            Object ver = versionField.get(readerDetails);
            if (ver instanceof Long) data.setVersion((Long) ver);

        } catch (Exception ignored) {}

        // ReaderNumber
        try {
            Object rn = readerDetails.getReaderNumber();
            if (rn != null) {
                data.setReaderNumber(new ReaderNumberRedisDataModel(rn.toString()));
            }
        } catch (Exception ignored) {}

        // PhoneNumber
        try {
            Object pn = readerDetails.getPhoneNumber();
            if (pn != null) {
                data.setPhoneNumber(new PhoneNumberRedisDataModel(pn.toString()));
            }
        } catch (Exception ignored) {}

        // BirthDate
        try {
            Object bd = readerDetails.getBirthDate();
            if (bd != null) {
                data.setBirthDate(new BirthDateRedisDataModel(
                        (java.time.LocalDate) bd
                ));
            }
        } catch (Exception ignored) {}

        // reader name / email from reader object (may need reflection if getters missing)
        try {
            Object readerObj = readerDetails.getReader();
            if (readerObj != null) {
                // name
                try {
                    Field nameField = readerObj.getClass().getDeclaredField("name");
                    nameField.setAccessible(true);
                    Object nameVal = nameField.get(readerObj);
                    if (nameVal != null) data.setName(nameVal.toString());
                } catch (NoSuchFieldException e) {
                    try {
                        Object nameVal = readerObj.getClass().getMethod("getName").invoke(readerObj);
                        if (nameVal != null) data.setName(nameVal.toString());
                    } catch (Exception ignored) {}
                }

                // username/email
                try {
                    Field usernameField = readerObj.getClass().getDeclaredField("username");
                    usernameField.setAccessible(true);
                    Object usernameVal = usernameField.get(readerObj);
                    if (usernameVal != null) data.setEmail(new EmailAddressRedisDataModel(usernameVal.toString()));
                } catch (NoSuchFieldException e) {
                    try {
                        Object usernameVal = readerObj.getClass().getMethod("getUsername").invoke(readerObj);
                        if (usernameVal != null) data.setEmail(new EmailAddressRedisDataModel(usernameVal.toString()));
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        // photoURI via potential getter or field (EntityWithPhoto)
        try {
            Object photo = null;
            try {
                photo = readerDetails.getClass().getMethod("getPhotoURI").invoke(readerDetails);
            } catch (Exception e) {
                try {
                    Field photoField = readerDetails.getClass().getSuperclass().getDeclaredField("photoURI");
                    photoField.setAccessible(true);
                    photo = photoField.get(readerDetails);
                } catch (Exception ignored) {}
            }
            if (photo != null) data.setPhotoURI(photo.toString());
        } catch (Exception ignored) {}

        // interests -> store as list of strings (genre names or ids)
        try {
            Field interestField = ReaderDetails.class.getDeclaredField("interestList");
            interestField.setAccessible(true);
            Object interestsObj = interestField.get(readerDetails);
            if (interestsObj instanceof List) {
                List<?> interests = (List<?>) interestsObj;
                List<String> s = new ArrayList<>();
                for (Object g : interests) {
                    if (g == null) continue;
                    try {
                        Field genreName = g.getClass().getDeclaredField("genre");
                        genreName.setAccessible(true);
                        Object val = genreName.get(g);
                        if (val != null) s.add(val.toString());
                        else s.add(g.toString());
                    } catch (Exception e) {
                        try {
                            Field name = g.getClass().getDeclaredField("name");
                            name.setAccessible(true);
                            Object val = name.get(g);
                            if (val != null) s.add(val.toString());
                            else s.add(g.toString());
                        } catch (Exception ex) {
                            s.add(g.toString());
                        }
                    }
                }
                data.setInterests(s);
            }
        } catch (Exception ignored) {}

        return data;
    }

    public ReaderDetails toDomain(ReaderDetailsRedisDataModel dataModel) {
        // Implementação igual à anterior, mas agora deves reconstruir os value objects a partir dos RedisDataModels
        throw new UnsupportedOperationException("toDomain não implementado para Redis -> domínio (requer reconstrução dos value objects).");
    }
}