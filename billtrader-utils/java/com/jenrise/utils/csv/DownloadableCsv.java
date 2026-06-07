package com.jenrise.utils.csv;


import com.jenrise.utils.StringUtils;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Optional;
import java.util.stream.IntStream;

public interface DownloadableCsv {
    static final org.slf4j.Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    default <K> CsvPojo getCsvPojo(CsvFieldDefn[] csvFieldDefns) throws Exception {
        CsvPojo csvPojo = new CsvPojo();
        IntStream.range(0, csvFieldDefns.length)
                .forEach(idx -> {
                    String domainPojoMethodName = csvFieldDefns[idx].methodName();
                    String targetFormat = Optional.ofNullable(csvFieldDefns[idx].targetFormat()).orElse("");
                    String csvPojoFieldName = (idx + 1) < 10 ? "field0" + (idx + 1) : "field" + (idx + 1);

                    try {
                        csvPojo.getClass().getDeclaredField(csvPojoFieldName).setAccessible(true);
                        this.getClass().getDeclaredMethod(domainPojoMethodName).setAccessible(true);
                        BeanUtils.setProperty(
                                csvPojo,
                                csvPojoFieldName,
                                getString(this, this.getClass().getDeclaredMethod(domainPojoMethodName), targetFormat)
                        );
                    } catch (IllegalAccessException ex) {
                        ex.printStackTrace();
                        logger.error(ex.getStackTrace().toString());
                    } catch (InvocationTargetException ex) {
                        ex.printStackTrace();
                        logger.error(ex.getStackTrace().toString());
                    } catch (NoSuchMethodException ex) {
                        ex.printStackTrace();
                        logger.error(ex.getStackTrace().toString());
                    } catch (ParseException ex) {
                        ex.printStackTrace();
                        logger.error(ex.getStackTrace().toString());
                    } catch (NoSuchFieldException ex) {
                        ex.printStackTrace();
                        logger.error(ex.getStackTrace().toString());
                    }
                });
        return csvPojo;
    }

    default <T> T nonNull(T value) {
        if (value instanceof BigDecimal) {
            return Optional.ofNullable(value).orElse((T) BigDecimal.valueOf(0));
        } else if (value instanceof String) {
            return Optional.ofNullable(value).orElse((T) "");
        } else {
            return (T) new Object();
        }
    }

    default <T> String stringify(T value) {
        if (value instanceof BigDecimal) {
            return ((BigDecimal) nonNull(value)).toPlainString();
        } else if (value instanceof String) {
            return nonNull(value).toString();
        } else {
            return "";
        }
    }

    static <K> String getString(K domainPojo, AccessibleObject fieldOrMethod, String targetFormat) throws IllegalAccessException, InvocationTargetException, NoSuchMethodException, ParseException {
        if (fieldOrMethod instanceof Field) {
            String value = Optional.ofNullable(BeanUtils.getProperty(domainPojo, ((Field) fieldOrMethod).getName())).orElse("");
            final boolean isDate = !("").equals(targetFormat) && "java.util.Date".equals(((Field) fieldOrMethod).getType().getName());
            if (isDate && !"".equals(value)) {
                value = StringUtils.formatDate(value.split(" ")[0], "yyyy-mm-dd", targetFormat);
            }
            return value;
        } else if (fieldOrMethod instanceof Method) {
            try {
                Object valueObject = ((Method) fieldOrMethod).invoke(domainPojo, null);
                String value = (String) Optional.ofNullable(valueObject).orElse("").toString();
                final boolean isDate = !("").equals(targetFormat) && "java.util.Date".equals(((Method) fieldOrMethod).getReturnType().getName());
                if (isDate && !"".equals(value)) {
                    value = StringUtils.formatDate(value.split(" ")[0], "yyyy-mm-dd", targetFormat);
                }
                return value;
            } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException | ParseException ex) {
                logger.error(ex.getStackTrace().toString());
            }
        } else {
            return "";
        }
        return "";
    }

}