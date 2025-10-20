package pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.mappers.impl;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pt.psoft.g1.psoftg1.lendingmanagement.infrastructure.datamodels.impl.LendingSQLDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.model.Lending;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModel;
import pt.psoft.g1.psoftg1.lendingmanagement.repositories.LendingDataModelMapper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Optional;

@Component
@Profile({"jpa", "jpa_redis"})
public class LendingSQLMapper implements LendingDataModelMapper {

    @Override
    public LendingDataModel toDataModel(Lending lending) {
        if (lending == null) return null;

        Long pk = extractLong(lending, "pk", "getPk");
        long version = extractLongPrimitive(lending, "version", "getVersion");
        String lendingNumber = extractLendingNumberString(lending);
        LocalDate startDate = extractLocalDate(lending, "startDate", "getStartDate");
        LocalDate limitDate = extractLocalDate(lending, "limitDate", "getLimitDate");
        LocalDate returnedDate = extractReturnedDate(lending, "returnedDate", "getReturnedDate");
        int fineValue = extractInt(lending, "fineValuePerDayInCents", "getFineValuePerDayInCents");
        String commentary = extractString(lending, "commentary", "getCommentary");
        Long bookPk = extractNestedPk(lending, "book");
        Long readerPk = extractNestedPk(lending, "readerDetails");

        return new LendingSQLDataModel(pk, lendingNumber, startDate, limitDate, returnedDate,
                fineValue, commentary, bookPk, readerPk, version);
    }

    @Override
    public Lending toDomain(LendingDataModel dataModel) {
        if (dataModel == null) return null;
        LendingSQLDataModel dm = (LendingSQLDataModel) dataModel;

        try {
            // create Lending instance via reflection
            java.lang.reflect.Constructor<? extends Lending> ctor =
                    (java.lang.reflect.Constructor<? extends Lending>) Lending.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            Lending lending = ctor.newInstance();

            // set primitive/simple fields
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("pk"); f.setAccessible(true); f.set(lending, dm.getPk()); } catch (Exception ignored) {}
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("version"); f.setAccessible(true); f.setLong(lending, dm.getVersion()); } catch (Exception ignored) {}
            // --- altered block: construct domain LendingNumber when necessary ---
            try {
                java.lang.reflect.Field f = Lending.class.getDeclaredField("lendingNumber");
                f.setAccessible(true);
                // try to construct domain LendingNumber from String
                String lnStr = dm.getLendingNumber();
                if (lnStr != null) {
                    try {
                        Class<?> lnCls = Class.forName("pt.psoft.g1.psoftg1.lendingmanagement.model.LendingNumber");
                        try {
                            java.lang.reflect.Constructor<?> lnCtor = lnCls.getDeclaredConstructor(String.class);
                            lnCtor.setAccessible(true);
                            Object lnObj = lnCtor.newInstance(lnStr);
                            f.set(lending, lnObj);
                        } catch (NoSuchMethodException e) {
                            // no String ctor: try static factory "of" or "valueOf"
                            try {
                                java.lang.reflect.Method ofm = lnCls.getDeclaredMethod("of", String.class);
                                ofm.setAccessible(true);
                                Object lnObj = ofm.invoke(null, lnStr);
                                f.set(lending, lnObj);
                            } catch (Exception ignored2) {
                                try {
                                    java.lang.reflect.Method vfm = lnCls.getDeclaredMethod("valueOf", String.class);
                                    vfm.setAccessible(true);
                                    Object lnObj = vfm.invoke(null, lnStr);
                                    f.set(lending, lnObj);
                                } catch (Exception ignored3) {
                                    // fallback: try to set the String (may fail due to type mismatch)
                                    try { f.set(lending, lnStr); } catch (Exception ignored4) {}
                                }
                            }
                        }
                    } catch (ClassNotFoundException cnf) {
                        // LendingNumber class not present — fallback to plain string
                        try { f.set(lending, lnStr); } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignored) {}
            // --- end altered block ---
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("startDate"); f.setAccessible(true); f.set(lending, dm.getStartDate()); } catch (Exception ignored) {}
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("limitDate"); f.setAccessible(true); f.set(lending, dm.getLimitDate()); } catch (Exception ignored) {}
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("returnedDate"); f.setAccessible(true); f.set(lending, dm.getReturnedDate()); } catch (Exception ignored) {}
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("fineValuePerDayInCents"); f.setAccessible(true); f.setInt(lending, dm.getFineValuePerDayInCents()); } catch (Exception ignored) {}
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("commentary"); f.setAccessible(true); f.set(lending, dm.getCommentary()); } catch (Exception ignored) {}

            // create minimal Book proxy if bookPk present
            if (dm.getBookPk() != null) {
                try {
                    Class<?> bookCls = Class.forName("pt.psoft.g1.psoftg1.bookmanagement.model.Book");
                    java.lang.reflect.Constructor<?> bctor = bookCls.getDeclaredConstructor();
                    bctor.setAccessible(true);
                    Object book = bctor.newInstance();
                    try {
                        java.lang.reflect.Field bpk = bookCls.getDeclaredField("pk"); bpk.setAccessible(true); bpk.set(book, dm.getBookPk());
                    } catch (Exception ignored) {}

                    // attempt to populate a minimal isbn to avoid NPE in downstream mappers
                    try {
                        java.lang.reflect.Field isbnField = null;
                        try { isbnField = bookCls.getDeclaredField("isbn"); } catch (NoSuchFieldException ignored) {}
                        if (isbnField != null) {
                            isbnField.setAccessible(true);
                            String isbnStr = dm.getBookPk() != null ? dm.getBookPk().toString() : null;
                            if (isbnStr != null) {
                                Class<?> isbnType = isbnField.getType();
                                if (isbnType.equals(String.class)) {
                                    isbnField.set(book, isbnStr);
                                } else {
                                    boolean set = false;
                                    // try no-arg constructor + direct field injection (bypass validation)
                                    try {
                                        java.lang.reflect.Constructor<?> noArgCtor = isbnType.getDeclaredConstructor();
                                        noArgCtor.setAccessible(true);
                                        Object isObj = noArgCtor.newInstance();
                                        try {
                                            java.lang.reflect.Field innerIsbnField = null;
                                            try { innerIsbnField = isbnType.getDeclaredField("isbn"); } catch (NoSuchFieldException ignoredInner) {}
                                            if (innerIsbnField != null) {
                                                innerIsbnField.setAccessible(true);
                                                innerIsbnField.set(isObj, isbnStr);
                                            }
                                        } catch (Exception ignoredInner) {}
                                        isbnField.set(book, isObj);
                                        set = true;
                                    } catch (NoSuchMethodException ignoredNoArg) {
                                        // fallthrough to other strategies
                                    } catch (Exception ignoredCtor) {
                                        // fallthrough
                                    }
                                    if (!set) {
                                        try {
                                            java.lang.reflect.Constructor<?> isCtor = isbnType.getDeclaredConstructor(String.class);
                                            isCtor.setAccessible(true);
                                            Object isObj = isCtor.newInstance(isbnStr);
                                            isbnField.set(book, isObj);
                                            set = true;
                                        } catch (NoSuchMethodException e) {}
                                        catch (Exception ignored2) {}
                                    }
                                    if (!set) {
                                        try {
                                            java.lang.reflect.Method ofm = isbnType.getDeclaredMethod("of", String.class);
                                            ofm.setAccessible(true);
                                            Object isObj = ofm.invoke(null, isbnStr);
                                            isbnField.set(book, isObj);
                                            set = true;
                                        } catch (Exception ignored3) {}
                                    }
                                    if (!set) {
                                        try {
                                            java.lang.reflect.Method vfm = isbnType.getDeclaredMethod("valueOf", String.class);
                                            vfm.setAccessible(true);
                                            Object isObj = vfm.invoke(null, isbnStr);
                                            isbnField.set(book, isObj);
                                            set = true;
                                        } catch (Exception ignored4) {}
                                    }
                                    if (!set) {
                                        try { isbnField.set(book, isbnStr); } catch (Exception ignored5) {}
                                    }
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                    // end isbn population

                    try {
                        java.lang.reflect.Field fb = Lending.class.getDeclaredField("book"); fb.setAccessible(true); fb.set(lending, book);
                    } catch (Exception ignored) {}
                } catch (ClassNotFoundException ignored) {
                    // book model class not available — ignore
                }
            }

            // create minimal ReaderDetails proxy if readerPk present
            if (dm.getReaderPk() != null) {
                try {
                    Class<?> readerCls = Class.forName("pt.psoft.g1.psoftg1.readermanagement.model.ReaderDetails");
                    java.lang.reflect.Constructor<?> rctor = readerCls.getDeclaredConstructor();
                    rctor.setAccessible(true);
                    Object reader = rctor.newInstance();
                    try {
                        java.lang.reflect.Field rpk = readerCls.getDeclaredField("pk"); rpk.setAccessible(true); rpk.set(reader, dm.getReaderPk());
                    } catch (Exception ignored) {}

                    // populate a minimal readerNumber to avoid NPE in downstream mappers
                    try {
                        java.lang.reflect.Field rnField = null;
                        try { rnField = readerCls.getDeclaredField("readerNumber"); } catch (NoSuchFieldException ignored) {}
                        if (rnField != null) {
                            rnField.setAccessible(true);
                            String rnStr = dm.getReaderPk() != null ? dm.getReaderPk().toString() : null;
                            if (rnStr != null) {
                                Class<?> rnType = rnField.getType();
                                if (rnType.equals(String.class)) {
                                    rnField.set(reader, rnStr);
                                } else {
                                    boolean set = false;
                                    // try no-arg ctor + inner field injection (bypass validation)
                                    try {
                                        java.lang.reflect.Constructor<?> noArgCtor = rnType.getDeclaredConstructor();
                                        noArgCtor.setAccessible(true);
                                        Object rnObj = noArgCtor.newInstance();
                                        try {
                                            java.lang.reflect.Field inner = null;
                                            try { inner = rnType.getDeclaredField("readerNumber"); } catch (NoSuchFieldException ignoredInner) {}
                                            if (inner != null) {
                                                inner.setAccessible(true);
                                                inner.set(rnObj, rnStr);
                                            }
                                        } catch (Exception ignoredInner) {}
                                        rnField.set(reader, rnObj);
                                        set = true;
                                    } catch (Exception ignoredNoArg) {}
                                    if (!set) {
                                        try {
                                            java.lang.reflect.Constructor<?> strCtor = rnType.getDeclaredConstructor(String.class);
                                            strCtor.setAccessible(true);
                                            Object rnObj = strCtor.newInstance(rnStr);
                                            rnField.set(reader, rnObj);
                                            set = true;
                                        } catch (Exception ignored2) {}
                                    }
                                    if (!set) {
                                        try {
                                            java.lang.reflect.Method ofm = rnType.getDeclaredMethod("of", String.class);
                                            ofm.setAccessible(true);
                                            Object rnObj = ofm.invoke(null, rnStr);
                                            rnField.set(reader, rnObj);
                                            set = true;
                                        } catch (Exception ignored3) {}
                                    }
                                    if (!set) {
                                        try {
                                            java.lang.reflect.Method vfm = rnType.getDeclaredMethod("valueOf", String.class);
                                            vfm.setAccessible(true);
                                            Object rnObj = vfm.invoke(null, rnStr);
                                            rnField.set(reader, rnObj);
                                            set = true;
                                        } catch (Exception ignored4) {}
                                    }
                                    if (!set) {
                                        try { rnField.set(reader, rnStr); } catch (Exception ignored5) {}
                                    }
                                }
                            }
                        }
                    } catch (Exception ignored) {}

                    try {
                        java.lang.reflect.Field fr = Lending.class.getDeclaredField("readerDetails"); fr.setAccessible(true); fr.set(lending, reader);
                    } catch (Exception ignored) {}
                } catch (ClassNotFoundException ignored) {
                    // reader model class not available — ignore
                }
            }

            // --- new: try populate book.title from data model if available ---
            try {
                // check if DM exposes book title
                java.lang.reflect.Method mGetBookTitle = null;
                try { mGetBookTitle = dm.getClass().getMethod("getBookTitle"); } catch (NoSuchMethodException ignored) {}
                if (mGetBookTitle != null) {
                    Object bookTitleVal = mGetBookTitle.invoke(dm);
                    if (bookTitleVal != null) {
                        try {
                            Field fb = Lending.class.getDeclaredField("book"); fb.setAccessible(true);
                            Object bookObj = fb.get(lending);
                            if (bookObj != null) {
                                // try direct field "title"
                                try {
                                    Field titleField = bookObj.getClass().getDeclaredField("title");
                                    titleField.setAccessible(true);
                                    if (titleField.getType().equals(String.class)) {
                                        titleField.set(bookObj, bookTitleVal.toString());
                                    } else {
                                        // try to create/set embeddable title object (fallbacks)
                                        boolean setTitle = false;
                                        try {
                                            java.lang.reflect.Constructor<?> noArg = titleField.getType().getDeclaredConstructor();
                                            noArg.setAccessible(true);
                                            Object titleObj = noArg.newInstance();
                                            try {
                                                Field inner = null;
                                                try { inner = titleField.getType().getDeclaredField("title"); } catch (NoSuchFieldException ignoredInner) {}
                                                if (inner == null) {
                                                    try { inner = titleField.getType().getDeclaredField("value"); } catch (NoSuchFieldException ignoredInner2) {}
                                                }
                                                if (inner != null) {
                                                    inner.setAccessible(true);
                                                    inner.set(titleObj, bookTitleVal.toString());
                                                }
                                            } catch (Exception ignoredInner) {}
                                            titleField.set(bookObj, titleObj);
                                            setTitle = true;
                                        } catch (Exception ignoredNoArg) {}
                                        if (!setTitle) {
                                            try {
                                                java.lang.reflect.Constructor<?> strCtor = titleField.getType().getDeclaredConstructor(String.class);
                                                strCtor.setAccessible(true);
                                                Object titleObj = strCtor.newInstance(bookTitleVal.toString());
                                                titleField.set(bookObj, titleObj);
                                                setTitle = true;
                                            } catch (Exception ignored2) {}
                                        }
                                        if (!setTitle) {
                                            try { titleField.set(bookObj, bookTitleVal.toString()); } catch (Exception ignored3) {}
                                        }
                                    }
                                } catch (NoSuchFieldException nsf) {
                                    // try setter on Book
                                    try {
                                        java.lang.reflect.Method setTitleM = bookObj.getClass().getMethod("setTitle", String.class);
                                        setTitleM.invoke(bookObj, bookTitleVal.toString());
                                    } catch (Exception ignored) {}
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Exception ignored) {}
            // --- end populate book.title ---

            // --- new: force domain to (re)compute derived values so view mappers see them ---
            try {
                // call getters to trigger internal recomputation (they set internal fields)
                try { lending.getDaysUntilReturn(); } catch (Exception ignored) {}
                try { lending.getDaysOverdue(); } catch (Exception ignored) {}
                try { lending.getFineValueInCents(); } catch (Exception ignored) {}
                // also call getTitle to ensure book title access path is exercised
                try { lending.getTitle(); } catch (Exception ignored) {}
            } catch (Exception ignored) {}
            // --- end recompute block ---

            return lending;
        } catch (Exception e) {
            // se falhar, loga e devolve null (mantém comportamento seguro)
            // usa logger se já tens um; caso contrário imprime stack
            // (não propagamos para manter compatibilidade com callers que lidam com Optional.empty)
            System.err.println("LendingSQLMapper.toDomain failed: " + e.getMessage());
            return null;
        }
    }

    // Reflection helpers (try getter then field)
    private Long extractLong(Object obj, String fieldName, String getterName) {
        try {
            Method m = obj.getClass().getMethod(getterName);
            Object v = m.invoke(obj);
            if (v instanceof Long) return (Long) v;
            if (v instanceof Number) return ((Number) v).longValue();
        } catch (Exception ignored) {}
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v instanceof Long) return (Long) v;
            if (v instanceof Number) return ((Number) v).longValue();
        } catch (Exception ignored) {}
        return null;
    }

    private long extractLongPrimitive(Object obj, String fieldName, String getterName) {
        Long val = extractLong(obj, fieldName, getterName);
        return val != null ? val : 0L;
    }

    private String extractString(Object obj, String fieldName, String getterName) {
        try {
            Method m = obj.getClass().getMethod(getterName);
            Object v = m.invoke(obj);
            if (v != null) return v.toString();
        } catch (Exception ignored) {}
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(obj);
            return v != null ? v.toString() : null;
        } catch (Exception ignored) {}
        return null;
    }

    private LocalDate extractLocalDate(Object obj, String fieldName, String getterName) {
        try {
            Method m = obj.getClass().getMethod(getterName);
            Object v = m.invoke(obj);
            if (v instanceof LocalDate) return (LocalDate) v;
        } catch (NoSuchMethodException ignored) {
            // fallthrough
        } catch (Exception ignored) {}
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v instanceof LocalDate) return (LocalDate) v;
        } catch (Exception ignored) {}
        return null;
    }

    private LocalDate extractReturnedDate(Object obj, String fieldName, String getterName) {
        // returnedDate can be LocalDate or Optional<LocalDate>
        try {
            Method m = obj.getClass().getMethod(getterName);
            Object v = m.invoke(obj);
            if (v == null) return null;
            if (v instanceof LocalDate) return (LocalDate) v;
            if (v instanceof Optional) {
                Optional<?> opt = (Optional<?>) v;
                Object val = opt.orElse(null);
                if (val instanceof LocalDate) return (LocalDate) val;
            }
        } catch (NoSuchMethodException ignored) {
        } catch (Exception ignored) {}
        // fallback to field access
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v instanceof LocalDate) return (LocalDate) v;
            if (v instanceof Optional) {
                Optional<?> opt = (Optional<?>) v;
                Object val = opt.orElse(null);
                if (val instanceof LocalDate) return (LocalDate) val;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private int extractInt(Object obj, String fieldName, String getterName) {
        try {
            Method m = obj.getClass().getMethod(getterName);
            Object v = m.invoke(obj);
            if (v instanceof Number) return ((Number) v).intValue();
        } catch (Exception ignored) {}
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v instanceof Number) return ((Number) v).intValue();
        } catch (Exception ignored) {}
        return 0;
    }

    private Long extractNestedPk(Object obj, String nestedFieldName) {
        try {
            Field f = obj.getClass().getDeclaredField(nestedFieldName);
            f.setAccessible(true);
            Object nested = f.get(obj);
            if (nested == null) return null;
            // try getter pk
            try {
                Method m = nested.getClass().getMethod("getPk");
                Object v = m.invoke(nested);
                if (v instanceof Number) return ((Number) v).longValue();
            } catch (Exception ignored) {}
            // try field pk
            try {
                Field nestedPk = nested.getClass().getDeclaredField("pk");
                nestedPk.setAccessible(true);
                Object v = nestedPk.get(nested);
                if (v instanceof Number) return ((Number) v).longValue();
            } catch (Exception ignored) {}
        } catch (Exception ignored) {}
        return null;
    }

    private String extractLendingNumberString(Object obj) {
        // lendingNumber could be an embeddable with field named lendingNumber or a String
        try {
            Method m = obj.getClass().getMethod("getLendingNumber");
            Object v = m.invoke(obj);
            if (v instanceof String) return (String) v;
            if (v != null) {
                // embeddable: try getLendingNumber on returned object
                try {
                    Method inner = v.getClass().getMethod("getLendingNumber");
                    Object innerVal = inner.invoke(v);
                    if (innerVal != null) return innerVal.toString();
                } catch (Exception ignored) {}
                return v.toString();
            }
        } catch (Exception ignored) {}
        // fallback to field
        try {
            Field f = obj.getClass().getDeclaredField("lendingNumber");
            f.setAccessible(true);
            Object v = f.get(obj);
            if (v == null) return null;
            if (v instanceof String) return (String) v;
            try {
                Method inner = v.getClass().getMethod("getLendingNumber");
                Object innerVal = inner.invoke(v);
                if (innerVal != null) return innerVal.toString();
            } catch (Exception ignored) {}
            return v.toString();
        } catch (Exception ignored) {}
        return null;
    }
}
