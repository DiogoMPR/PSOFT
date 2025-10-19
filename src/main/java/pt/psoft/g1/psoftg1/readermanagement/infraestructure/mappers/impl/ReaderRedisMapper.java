package pt.psoft.g1.psoftg1.readermanagement.infraestructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.ReaderRedisDataModel;
import pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderDataModel;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderMapper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Mapper between domain ReaderDetails and Redis snapshot ReaderRedisDataModel.
 * Profile activo para redis / jpa_redis / mongodb_redis.
 */
@Component
@Profile({"redis", "jpa_redis", "mongodb_redis"})
public class ReaderRedisMapper implements ReaderMapper {

    @Override
    public ReaderDataModel toDataModel(ReaderDetails readerDetails) {
        if (readerDetails == null) return null;

        ReaderRedisDataModel data = new ReaderRedisDataModel();

        try {
            // pk (private) via reflection
            Field pkField = ReaderDetails.class.getDeclaredField("pk");
            pkField.setAccessible(true);
            Object pkVal = pkField.get(readerDetails);
            if (pkVal instanceof Long) {
                data.setPk((Long) pkVal);
            }

            // version
            Field versionField = ReaderDetails.class.getDeclaredField("version");
            versionField.setAccessible(true);
            Object ver = versionField.get(readerDetails);
            if (ver instanceof Long) data.setVersion((Long) ver);

        } catch (Exception ignored) {}

        // public helpers on domain
        try {
            data.setReaderNumber(readerDetails.getReaderNumber());
        } catch (Exception ignored) {}

        try {
            data.setPhoneNumber(readerDetails.getPhoneNumber());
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
                        // try getter
                        Object nameVal = readerObj.getClass().getMethod("getName").invoke(readerObj);
                        if (nameVal != null) data.setName(nameVal.toString());
                    } catch (Exception ignored) {}
                }

                // username/email
                try {
                    Field usernameField = readerObj.getClass().getDeclaredField("username");
                    usernameField.setAccessible(true);
                    Object usernameVal = usernameField.get(readerObj);
                    if (usernameVal != null) data.setEmail(usernameVal.toString());
                } catch (NoSuchFieldException e) {
                    try {
                        Object usernameVal = readerObj.getClass().getMethod("getUsername").invoke(readerObj);
                        if (usernameVal != null) data.setEmail(usernameVal.toString());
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
                    // try get 'genre' or 'name' or 'pk'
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

    @Override
    public ReaderDetails toDomain(ReaderDataModel dataModel) {
        if (dataModel == null) return null;

        ReaderRedisDataModel redis = (ReaderRedisDataModel) dataModel;

        try {
            // instantiate domain empty (protected no-arg constructor present)
            ReaderDetails rd = ReaderDetails.class.getDeclaredConstructor().newInstance();

            // set pk
            if (redis.getPk() != null) {
                Field pkField = ReaderDetails.class.getDeclaredField("pk");
                pkField.setAccessible(true);
                pkField.set(rd, redis.getPk());
            }

            // set version
            if (redis.getVersion() != null) {
                Field versionField = ReaderDetails.class.getDeclaredField("version");
                versionField.setAccessible(true);
                versionField.set(rd, redis.getVersion());
            }

            // set readerNumber (ReaderNumber is an embeddable, create instance and set internal string)
            if (redis.getReaderNumber() != null) {
                try {
                    Class<?> rnClass = Class.forName("pt.psoft.g1.psoftg1.readermanagement.model.ReaderNumber");
                    Object rnInstance;
                    try {
                        rnInstance = rnClass.getDeclaredConstructor().newInstance();
                    } catch (NoSuchMethodException e) {
                        rnInstance = java.lang.reflect.Array.newInstance(rnClass, 0); // fallback (shouldn't happen)
                        rnInstance = null;
                    }
                    if (rnInstance != null) {
                        Field rnField = rnClass.getDeclaredField("readerNumber");
                        rnField.setAccessible(true);
                        rnField.set(rnInstance, redis.getReaderNumber());

                        Field readerNumberField = ReaderDetails.class.getDeclaredField("readerNumber");
                        readerNumberField.setAccessible(true);
                        readerNumberField.set(rd, rnInstance);
                    }
                } catch (Exception ignored) {}
            }

            // set phoneNumber (PhoneNumber embeddable)
            if (redis.getPhoneNumber() != null) {
                try {
                    Class<?> pnClass = Class.forName("pt.psoft.g1.psoftg1.readermanagement.model.PhoneNumber");
                    Object pnInstance = pnClass.getDeclaredConstructor().newInstance();
                    Field pnField = pnClass.getDeclaredField("phoneNumber");
                    pnField.setAccessible(true);
                    pnField.set(pnInstance, redis.getPhoneNumber());

                    Field phoneField = ReaderDetails.class.getDeclaredField("phoneNumber");
                    phoneField.setAccessible(true);
                    phoneField.set(rd, pnInstance);
                } catch (Exception ignored) {}
            }

            // set reader (user) with name/username if present
            try {
                Object readerObj = null;
                try {
                    Class<?> readerClass = Class.forName("pt.psoft.g1.psoftg1.usermanagement.model.Reader");
                    readerObj = readerClass.getDeclaredConstructor().newInstance();

                    if (redis.getName() != null) {
                        try {
                            Field nameField = readerClass.getDeclaredField("name");
                            nameField.setAccessible(true);
                            nameField.set(readerObj, redis.getName());
                        } catch (Exception e) {
                            try {
                                readerClass.getMethod("setName", String.class).invoke(readerObj, redis.getName());
                            } catch (Exception ignored) {}
                        }
                    }

                    if (redis.getEmail() != null) {
                        try {
                            Field usernameField = readerClass.getDeclaredField("username");
                            usernameField.setAccessible(true);
                            usernameField.set(readerObj, redis.getEmail());
                        } catch (Exception e) {
                            try {
                                readerClass.getMethod("setUsername", String.class).invoke(readerObj, redis.getEmail());
                            } catch (Exception ignored) {}
                        }
                    }

                    Field readerField = ReaderDetails.class.getDeclaredField("reader");
                    readerField.setAccessible(true);
                    readerField.set(rd, readerObj);
                } catch (ClassNotFoundException cnf) {
                    // user model not present - skip
                }
            } catch (Exception ignored) {}

            // set interests empty list or map strings to genres later if needed
            try {
                Field interestField = ReaderDetails.class.getDeclaredField("interestList");
                interestField.setAccessible(true);
                interestField.set(rd, new ArrayList<>());
            } catch (Exception ignored) {}

            // photo - try set via superclass protected method if exists
            try {
                if (redis.getPhotoURI() != null) {
                    try {
                        ReaderDetails.class.getDeclaredMethod("setPhotoInternal", String.class).invoke(rd, redis.getPhotoURI());
                    } catch (NoSuchMethodException e) {
                        try {
                            Field photoField = rd.getClass().getSuperclass().getDeclaredField("photoURI");
                            photoField.setAccessible(true);
                            photoField.set(rd, redis.getPhotoURI());
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignored) {}

            return rd;

        } catch (Exception e) {
            return null;
        }
    }
}