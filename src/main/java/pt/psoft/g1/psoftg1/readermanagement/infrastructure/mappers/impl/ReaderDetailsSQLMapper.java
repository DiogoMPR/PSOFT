package pt.psoft.g1.psoftg1.readermanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.BirthDateSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.PhoneNumberSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.ReaderDetailsSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.infrastructure.datamodels.impl.Relational.ReaderNumberSQLDataModel;
import pt.psoft.g1.psoftg1.readermanagement.model.*;
import pt.psoft.g1.psoftg1.shared.infrastructure.datamodels.impl.PhotoDataModel;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

@Component
@Slf4j
@Profile({"jpa", "jpa_redis"})
public class ReaderDetailsSQLMapper {
    @PersistenceContext
    private EntityManager em;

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
            BirthDateSQLDataModel bdSql = null;
            if (birthDateVal != null) {
                bdSql = new BirthDateSQLDataModel(birthDateVal.getYear(), birthDateVal.getMonthValue(), birthDateVal.getDayOfMonth());
            }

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
            pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel readerSql = null;
            // try to populate readerSql from domain.reader if present (use reflection so we don't depend on concrete types)
            try {
                Object readerDomain = null;
                try { readerDomain = ReaderDetails.class.getMethod("getReader").invoke(readerDetails); }
                catch (NoSuchMethodException ns) {
                    try { Field rf = ReaderDetails.class.getDeclaredField("reader"); rf.setAccessible(true); readerDomain = rf.get(readerDetails); } catch (Exception ignored) {}
                }

                if (readerDomain != null) {
                    // try extract id first
                    Object idv = null;
                    try {
                        try { idv = readerDomain.getClass().getMethod("getId").invoke(readerDomain); } catch (NoSuchMethodException e1) {
                            try { idv = readerDomain.getClass().getMethod("getUserId").invoke(readerDomain); } catch (NoSuchMethodException ignored) {}
                        }
                    } catch (Exception ignored) {}

                    if (idv instanceof Number) {
                        Long idLong = ((Number) idv).longValue();
                        try {
                            readerSql = em.getReference(pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel.class, idLong);
                        } catch (Exception ignored) {}
                    }

                    // if still null, try lookup by username
                    if (readerSql == null) {
                        try {
                            Object uname = readerDomain.getClass().getMethod("getUsername").invoke(readerDomain);
                            if (uname != null) {
                                TypedQuery<pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel> q =
                                        em.createQuery("SELECT r FROM ReaderSQLDataModel r WHERE r.username = :u", pt.psoft.g1.psoftg1.usermanagement.infrastructure.datamodels.impl.Relational.ReaderSQLDataModel.class);
                                q.setParameter("u", uname.toString());
                                try { readerSql = q.setMaxResults(1).getSingleResult(); } catch (NoResultException ignored) {}
                            }
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Throwable ignored) {}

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
            try { Object pkVal = ReaderDetails.class.getDeclaredMethod("getPk").invoke(readerDetails); if (pkVal instanceof String) dm.setPk((String) pkVal); } catch (Exception ignored) {}
            try {
                Long ver = null;
                try { ver = (Long) ReaderDetails.class.getDeclaredMethod("getVersion").invoke(readerDetails); }
                catch (Exception e) {
                    try { Field vf = ReaderDetails.class.getDeclaredField("version"); vf.setAccessible(true); Object v = vf.get(readerDetails); if (v instanceof Long) ver = (Long) v; } catch (Exception ignored) {}
                }
                if (ver != null) dm.setVersion(ver);
            } catch (Exception ignored) {}

            try {
                Object idVal = ReaderDetails.class.getMethod("getId").invoke(readerDetails);
                if (idVal instanceof String) dm.setPk((String) idVal);
                else if (idVal != null) dm.setPk(idVal.toString());
            } catch (NoSuchMethodException e) {
                try {
                    Field f = ReaderDetails.class.getDeclaredField("id");
                    f.setAccessible(true);
                    Object idVal = f.get(readerDetails);
                    if (idVal instanceof String) dm.setPk((String) idVal);
                    else if (idVal != null) dm.setPk(idVal.toString());
                } catch (Exception ignored) {}
            } catch (Exception ignored) {}


            return dm;
        } catch (Exception e) {
            log.warn("toDataModel mapping failed", e);
            return null;
        }
    }

    public ReaderDetails toDomain(ReaderDetailsSQLDataModel dataModel) {
        if (dataModel == null) return null;

        try {
            ReaderDetails rd = ReaderDetails.class.getDeclaredConstructor().newInstance();

            // pk/version
            try { Field f = ReaderDetails.class.getDeclaredField("pk"); f.setAccessible(true); f.set(rd, dataModel.getPk()); } catch (Exception ignored) {}
            try { Field vf = ReaderDetails.class.getDeclaredField("version"); vf.setAccessible(true); vf.set(rd, dataModel.getVersion()); } catch (Exception ignored) {}

            // readerNumber
            try {
                if (dataModel.getReaderNumber() != null && dataModel.getReaderNumber() != null) {
                    String rnStr = dataModel.getReaderNumber();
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
                if (dataModel.getPhoneNumber() != null && dataModel.getPhoneNumber() != null) {
                    PhoneNumber pn = new PhoneNumber(dataModel.getPhoneNumber());
                    Field pnField = ReaderDetails.class.getDeclaredField("phoneNumber");
                    pnField.setAccessible(true);
                    pnField.set(rd, pn);
                }
            } catch (Exception ignored) {}

            // consents
            try { rd.setGdprConsent(dataModel.isGdprConsent()); } catch (Exception ignored) {}
            try { rd.setMarketingConsent(dataModel.isMarketingConsent()); } catch (Exception ignored) {}
            try { rd.setThirdPartySharingConsent(dataModel.isThirdPartySharingConsent()); } catch (Exception ignored) {}

            // photo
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
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignored) {}

            // --- reader (User) mapping: extract username and full name robustly from dataModel.getReader()
            try {
                Object readerDm = dataModel.getReader();
                if (readerDm != null) {
                    // try to read username/email
                    String username = null;
                    try {
                        Method mu = readerDm.getClass().getMethod("getUsername");
                        Object u = mu.invoke(readerDm);
                        if (u != null) username = u.toString();
                    } catch (NoSuchMethodException ignored) {
                        try { Field fu = readerDm.getClass().getDeclaredField("username"); fu.setAccessible(true); Object u = fu.get(readerDm); if (u != null) username = u.toString(); } catch (Exception ignored2) {}
                    } catch (Exception ignored) {}

                    // try to read embedded name (NameDataModel) or plain string
                    String fullName = null;
                    try {
                        Method mn = readerDm.getClass().getMethod("getName");
                        Object nameObj = mn.invoke(readerDm);
                        if (nameObj != null) {
                            try {
                                Method inner = nameObj.getClass().getMethod("getName");
                                Object inn = inner.invoke(nameObj);
                                if (inn != null) fullName = inn.toString();
                            } catch (NoSuchMethodException ex) {
                                fullName = nameObj.toString();
                            } catch (Exception ignored) {}
                        }
                    } catch (NoSuchMethodException ignored) {
                        try { Field fn = readerDm.getClass().getDeclaredField("name"); fn.setAccessible(true); Object nv = fn.get(readerDm); if (nv != null) fullName = nv.toString(); } catch (Exception ignored2) {}
                    } catch (Exception ignored) {}

                    // build domain Reader using factory if available, else instantiate and set fields (robust fallback)
                    try {
                        Class<?> readerDomainCls = Class.forName("pt.psoft.g1.psoftg1.usermanagement.model.Reader");
                        Object readerDomain = null;

                        // try factory newReader(username, password, name)
                        try {
                            Method factory = readerDomainCls.getMethod("newReader", String.class, String.class, String.class);
                            try {
                                readerDomain = factory.invoke(null, username == null ? "" : username, "", fullName == null ? "" : fullName);
                            } catch (java.lang.reflect.InvocationTargetException ite) {
                                log.debug("Reader factory threw: {}", ite.getTargetException() == null ? ite.toString() : ite.getTargetException().toString());
                            } catch (Exception e) {
                                log.debug("Reader factory invocation failed: {}", e.toString());
                            }
                        } catch (NoSuchMethodException ns) {
                            // factory not present -> will try ctor below
                        }

                        // fallback to protected no-arg constructor if factory didn't create instance
                        if (readerDomain == null) {
                            try {
                                Constructor<?> ctor = readerDomainCls.getDeclaredConstructor();
                                ctor.setAccessible(true);
                                readerDomain = ctor.newInstance();
                            } catch (Exception e) {
                                log.debug("readerDomain ctor fallback failed: {}", e.toString());
                                readerDomain = null;
                            }
                        }

                        // populate username/name/id on readerDomain if available
                        if (readerDomain != null) {
                            if (username != null) {
                                try { readerDomainCls.getMethod("setUsername", String.class).invoke(readerDomain, username); }
                                catch (NoSuchMethodException ex) { try { Field f = readerDomainCls.getDeclaredField("username"); f.setAccessible(true); f.set(readerDomain, username); } catch (Exception ignored2) {} }
                                catch (Exception e) { log.debug("setting username failed: {}", e.toString()); }
                            }
                            if (fullName != null) {
                                try { readerDomainCls.getMethod("setName", String.class).invoke(readerDomain, fullName); }
                                catch (NoSuchMethodException ex) { try { Field f = readerDomainCls.getDeclaredField("name"); f.setAccessible(true); f.set(readerDomain, fullName); } catch (Exception ignored2) {} }
                                catch (Exception e) { log.debug("setting name failed: {}", e.toString()); }
                            }

                            // set id if available on data model user id
                            try {
                                Object idv = null;
                                try { Method mid = readerDm.getClass().getMethod("getId"); idv = mid.invoke(readerDm); } catch (NoSuchMethodException e1) {
                                    try { Method mid2 = readerDm.getClass().getMethod("getUserId"); idv = mid2.invoke(readerDm); } catch (NoSuchMethodException ignored2) {}
                                }
                                if (idv instanceof Number) {
                                    Long idLong = ((Number) idv).longValue();
                                    try { readerDomain.getClass().getMethod("setId", Long.class).invoke(readerDomain, idLong); } catch (NoSuchMethodException ex) { try { Field f = readerDomain.getClass().getDeclaredField("id"); f.setAccessible(true); f.set(readerDomain, idLong); } catch (Exception ignored2) {} }
                                }
                            } catch (Exception ignored) {}

                            // attach to ReaderDetails
                            try { ReaderDetails.class.getMethod("setReader", readerDomain.getClass()).invoke(rd, readerDomain); }
                            catch (NoSuchMethodException nm) { Field readerField = ReaderDetails.class.getDeclaredField("reader"); readerField.setAccessible(true); readerField.set(rd, readerDomain); }
                            catch (Exception e) { log.debug("attaching readerDomain failed: {}", e.toString()); }

                            // also ensure top-level fullName/email on ReaderDetails (some serializers/controllers use these fields)
                            try {
                                // obtain name/email from readerDomain (try multiple getters)
                                Object nameFromReader = tryInvoke(readerDomain, "getName", "getFullName", "getDisplayName");
                                Object emailFromReader = tryInvoke(readerDomain, "getUsername", "getEmail", "getUserName");
                                String nameToSet = nameFromReader == null ? (fullName == null ? null : fullName) : nameFromReader.toString();
                                String emailToSet = emailFromReader == null ? (username == null ? null : username) : emailFromReader.toString();

                                // try common setters first
                                boolean setNameDone = false;
                                if (nameToSet != null) {
                                    try { ReaderDetails.class.getMethod("setFullName", String.class).invoke(rd, nameToSet); setNameDone = true; }
                                    catch (NoSuchMethodException ex) { /* try other names */ }
                                    catch (Exception ex) { log.debug("setting rd.fullName failed: {}", ex.toString()); }
                                }
                                if (!setNameDone && nameToSet != null) {
                                    try { ReaderDetails.class.getMethod("setName", String.class).invoke(rd, nameToSet); setNameDone = true; }
                                    catch (Exception ignored) {}
                                }
                                if (!setNameDone && nameToSet != null) {
                                    // try common field names
                                    String[] nameFields = new String[]{"fullName", "name", "full_name", "displayName"};
                                    for (String fn : nameFields) {
                                        try { Field f = ReaderDetails.class.getDeclaredField(fn); f.setAccessible(true); f.set(rd, nameToSet); setNameDone = true; break; } catch (Exception ignored) {}
                                    }
                                }

                                boolean setEmailDone = false;
                                if (emailToSet != null) {
                                    try { ReaderDetails.class.getMethod("setEmail", String.class).invoke(rd, emailToSet); setEmailDone = true; }
                                    catch (NoSuchMethodException ex) { /* try other names */ }
                                    catch (Exception ex) { log.debug("setting rd.email failed: {}", ex.toString()); }
                                }
                                if (!setEmailDone && emailToSet != null) {
                                    try { ReaderDetails.class.getMethod("setUsername", String.class).invoke(rd, emailToSet); setEmailDone = true; } catch (Exception ignored) {}
                                }
                                if (!setEmailDone && emailToSet != null) {
                                    String[] emailFields = new String[]{"email", "username", "userEmail"};
                                    for (String fn : emailFields) {
                                        try { Field f = ReaderDetails.class.getDeclaredField(fn); f.setAccessible(true); f.set(rd, emailToSet); setEmailDone = true; break; } catch (Exception ignored) {}
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                    } catch (ClassNotFoundException cnf) {
                        log.debug("User domain class not present: {}", cnf.toString());
                    } catch (Exception e) {
                        log.debug("unexpected error mapping readerDomain: {}", e.toString());
                    }
                }
            } catch (Exception ignored) {}

            return rd;
        } catch (Exception e) {
            log.error("ReaderDetailsSQLMapper.toDomain failed for ReaderDetailsSQLDataModel pk={}", dataModel == null ? null : dataModel.getPk(), e);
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

    private Object tryInvoke(Object target, String... methods) {
        if (target == null) return null;
        for (String m : methods) {
            try {
                Method mm = target.getClass().getMethod(m);
                Object v = mm.invoke(target);
                if (v != null) return v;
            } catch (NoSuchMethodException ignored) {}
            catch (Exception ignored) {}
        }
        return null;
    }
}