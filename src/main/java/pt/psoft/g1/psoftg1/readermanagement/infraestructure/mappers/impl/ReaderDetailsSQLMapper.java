package pt.psoft.g1.psoftg1.readermanagement.infraestructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import pt.psoft.g1.psoftg1.readermanagement.infraestructure.datamodels.impl.*;
import pt.psoft.g1.psoftg1.readermanagement.model.*;
import pt.psoft.g1.psoftg1.readermanagement.repositories.ReaderDetailsDataModelMapper;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile({"jpa", "jpa_redis"})
@Slf4j
public class ReaderDetailsSQLMapper implements ReaderDetailsDataModelMapper {

    @Override
    public ReaderDetailsSQLDataModel toDataModel(ReaderDetails readerDetails) {
        if (readerDetails == null) return null;

        try {
            // readerNumber string
            String readerNumberStr = null;
            try {
                Object rnObj = ReaderDetails.class.getMethod("getReaderNumber").invoke(readerDetails);
                if (rnObj != null) readerNumberStr = rnObj.toString();
            } catch (NoSuchMethodException e) {
                try { Field f = ReaderDetails.class.getDeclaredField("readerNumber"); f.setAccessible(true); Object rnObj = f.get(readerDetails); if (rnObj != null) readerNumberStr = rnObj.toString(); } catch (Exception ignored) {}
            }

            ReaderNumberSQLDataModel rnSql = readerNumberStr != null ? new ReaderNumberSQLDataModel(readerNumberStr) : null;

            // birthDate
            LocalDate birthDateVal = null;
            try {
                Object bdObj = ReaderDetails.class.getMethod("getBirthDate").invoke(readerDetails);
                if (bdObj instanceof BirthDate) birthDateVal = ((BirthDate) bdObj).getBirthDate();
                else if (bdObj instanceof LocalDate) birthDateVal = (LocalDate) bdObj;
                else if (bdObj != null) birthDateVal = LocalDate.parse(bdObj.toString());
            } catch (NoSuchMethodException e) {
                try { Field f = ReaderDetails.class.getDeclaredField("birthDate"); f.setAccessible(true); Object bdObj = f.get(readerDetails); if (bdObj instanceof BirthDate) birthDateVal = ((BirthDate) bdObj).getBirthDate(); else if (bdObj instanceof LocalDate) birthDateVal = (LocalDate) bdObj; else if (bdObj != null) birthDateVal = LocalDate.parse(bdObj.toString()); } catch (Exception ignored) {}
            } catch (Exception ignored) {}
            BirthDateSQLDataModel bdSql = birthDateVal != null ? new BirthDateSQLDataModel(birthDateVal) : null;

            // phone
            String phoneStr = null;
            try {
                Object pnObj = ReaderDetails.class.getMethod("getPhoneNumber").invoke(readerDetails);
                if (pnObj != null) phoneStr = pnObj.toString();
            } catch (NoSuchMethodException e) {
                try { Field f = ReaderDetails.class.getDeclaredField("phoneNumber"); f.setAccessible(true); Object pnObj = f.get(readerDetails); if (pnObj != null) phoneStr = pnObj.toString(); } catch (Exception ignored) {}
            } catch (Exception ignored) {}
            PhoneNumberSQLDataModel pnSql = phoneStr != null ? new PhoneNumberSQLDataModel(phoneStr) : null;

            // do NOT instantiate ReaderSQLDataModel (constructor protected) — leave null to avoid illegal access
            pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.ReaderSQLDataModel readerSql = null;

            boolean gdpr = safeBooleanInvoke(readerDetails, "isGdprConsent");
            boolean marketing = safeBooleanInvoke(readerDetails, "isMarketingConsent");
            boolean thirdParty = safeBooleanInvoke(readerDetails, "isThirdPartySharingConsent");

            // photo - extract string robustly
            String photo = null;
            try {
                Method m = ReaderDetails.class.getMethod("getPhotoURI");
                Object p = m.invoke(readerDetails);
                if (p != null) photo = p.toString();
            } catch (NoSuchMethodException e) {
                try {
                    Field f = readerDetails.getClass().getSuperclass().getDeclaredField("photoURI");
                    f.setAccessible(true);
                    Object v = f.get(readerDetails);
                    if (v != null) photo = v.toString();
                } catch (Exception ignored) {}
            } catch (Exception ignored) {}
            PhotoDataModel photoDM = photo != null ? new PhotoDataModel(photo) : null;

            List<pt.psoft.g1.psoftg1.genremanagement.infrastructure.datamodels.impl.GenreSQLDataModel> interests = new ArrayList<>();

            // use available public multi-arg constructor
            ReaderDetailsSQLDataModel dm = new ReaderDetailsSQLDataModel(
                    rnSql,
                    readerSql,
                    bdSql,
                    pnSql,
                    gdpr,
                    marketing,
                    thirdParty,
                    photoDM,
                    interests
            );

            // set pk/version if available (reflective)
            try { Object pkVal = ReaderDetails.class.getDeclaredMethod("getPk").invoke(readerDetails); if (pkVal instanceof Long) dm.setPk((Long) pkVal); } catch (Exception ignored) {}
            try {
                Long ver = null;
                try { ver = (Long) ReaderDetails.class.getDeclaredMethod("getVersion").invoke(readerDetails); }
                catch (Exception e) {
                    try { Field vf = ReaderDetails.class.getDeclaredField("version"); vf.setAccessible(true); Object v = vf.get(readerDetails); if (v instanceof Long) ver = (Long) v; } catch (Exception ignored) {}
                }
                if (ver != null) dm.setVersion(ver);
            } catch (Exception ignored) {}

            return dm;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public ReaderDetails toDomain(ReaderDetailsSQLDataModel dataModel) {
        if (dataModel == null) return null;

        try {
            ReaderDetails rd = ReaderDetails.class.getDeclaredConstructor().newInstance();

            // pk/version
            try { Field f = ReaderDetails.class.getDeclaredField("pk"); f.setAccessible(true); f.set(rd, dataModel.getPk()); } catch (Exception ignored) {}
            try { Field vf = ReaderDetails.class.getDeclaredField("version"); vf.setAccessible(true); vf.set(rd, dataModel.getVersion()); } catch (Exception ignored) {}

            // readerNumber: parse "YYYY/NN" or single number
            try {
                if (dataModel.getReaderNumber() != null && dataModel.getReaderNumber().getReaderNumber() != null) {
                    String rnStr = dataModel.getReaderNumber().getReaderNumber();
                    ReaderNumber rnDomain;
                    if (rnStr.contains("/")) {
                        String[] parts = rnStr.split("/");
                        int year = Integer.parseInt(parts[0]);
                        int num = Integer.parseInt(parts[1]);
                        rnDomain = new ReaderNumber(year, num);
                    } else {
                        rnDomain = new ReaderNumber(Integer.parseInt(rnStr));
                    }
                    Field rnField = ReaderDetails.class.getDeclaredField("readerNumber");
                    rnField.setAccessible(true);
                    rnField.set(rd, rnDomain);
                }
            } catch (Exception ignored) {}

            // birthDate
            try {
                if (dataModel.getBirthDate() != null && dataModel.getBirthDate().getBirthDate() != null) {
                    BirthDate bd = new BirthDate(dataModel.getBirthDate().getBirthDate().toString());
                    Field bdField = ReaderDetails.class.getDeclaredField("birthDate");
                    bdField.setAccessible(true);
                    bdField.set(rd, bd);
                }
            } catch (Exception ignored) {}

            // phone
            try {
                if (dataModel.getPhoneNumber() != null && dataModel.getPhoneNumber().getPhoneNumber() != null) {
                    PhoneNumber pn = new PhoneNumber(dataModel.getPhoneNumber().getPhoneNumber());
                    Field pnField = ReaderDetails.class.getDeclaredField("phoneNumber");
                    pnField.setAccessible(true);
                    pnField.set(rd, pn);
                }
            } catch (Exception ignored) {}

            // reader minimal mapping skipped (keeps decoupling)

            // consents
            try { rd.setGdprConsent(dataModel.isGdprConsent()); } catch (Exception ignored) {}
            try { rd.setMarketingConsent(dataModel.isMarketingConsent()); } catch (Exception ignored) {}
            try { rd.setThirdPartySharingConsent(dataModel.isThirdPartySharingConsent()); } catch (Exception ignored) {}

            // photo - try multiple accessors
            try {
                Object photoDM = dataModel.getPhoto();
                if (photoDM != null) {
                    String photoStr = null;
                    try {
                        Method m = photoDM.getClass().getMethod("getPhotoURI");
                        Object val = m.invoke(photoDM);
                        if (val != null) photoStr = val.toString();
                    } catch (NoSuchMethodException ex) {
                        try {
                            Method m2 = photoDM.getClass().getMethod("getPhotoUri");
                            Object val = m2.invoke(photoDM);
                            if (val != null) photoStr = val.toString();
                        } catch (Exception ignored) {
                            photoStr = photoDM.toString();
                        }
                    } catch (Exception ignored) {
                        photoStr = photoDM.toString();
                    }

                    if (photoStr != null) {
                        try { ReaderDetails.class.getMethod("setPhotoURI", String.class).invoke(rd, photoStr); }
                        catch (NoSuchMethodException nm) {
                            try {
                                Field photoField = rd.getClass().getSuperclass().getDeclaredField("photoURI");
                                photoField.setAccessible(true);
                                photoField.set(rd, photoStr);
                            } catch (Exception ignored) {}
                        }
                    }
                }
            } catch (Exception ignored) {}

            return rd;
        } catch (Exception e) {
            log.error("ReaderDetailsSQLMapper.toDomain failed for ReaderDetailsSQLDataModel pk={}", 
                      dataModel == null ? null : dataModel.getPk(), e);
            throw new RuntimeException("Failed to map ReaderDetailsSQLDataModel -> domain", e);
        }
    }

    private boolean safeBooleanInvoke(Object target, String methodName) {
        try {
            try {
                Object v = target.getClass().getMethod(methodName).invoke(target);
                if (v instanceof Boolean) return (Boolean) v;
            } catch (NoSuchMethodException e) {
                Field f = target.getClass().getDeclaredField(methodName.replace("is", "").substring(0,1).toLowerCase()
                        + methodName.replace("is", "").substring(1));
                f.setAccessible(true);
                Object v = f.get(target);
                if (v instanceof Boolean) return (Boolean) v;
            }
        } catch (Exception ignored) {}
        return false;
    }
}