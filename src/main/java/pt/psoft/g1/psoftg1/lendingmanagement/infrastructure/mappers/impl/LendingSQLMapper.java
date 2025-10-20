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
            try { java.lang.reflect.Field f = Lending.class.getDeclaredField("lendingNumber"); f.setAccessible(true); f.set(lending, dm.getLendingNumber()); } catch (Exception ignored) {}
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
                    try {
                        java.lang.reflect.Field fr = Lending.class.getDeclaredField("readerDetails"); fr.setAccessible(true); fr.set(lending, reader);
                    } catch (Exception ignored) {}
                } catch (ClassNotFoundException ignored) {
                    // reader model class not available — ignore
                }
            }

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
