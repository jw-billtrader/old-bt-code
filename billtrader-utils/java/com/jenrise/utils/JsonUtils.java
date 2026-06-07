package com.jenrise.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

public class JsonUtils<T> {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    private String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    private String DEFAULT_TIMEZONE = "Australia/Sydney";


    public Optional<List<T>> jsonToObjects(String jsonString, String dateFormat, Class<T> elementClass) {
        return jsonToObjects(jsonString, objectMapper(dateFormat), elementClass);
    }

    public Optional<List<T>> jsonToObjects(String jsonString, Class<T> elementClass) {
        return jsonToObjects(jsonString, objectMapper(), elementClass);
    }

    public Optional<T> jsonToObject(String jsonString, String dateFormat, Class<T> elementClass) {
        return jsonToObject(jsonString, objectMapper(dateFormat), elementClass);
    }

    public Optional<T> jsonToObject(String jsonString, Class<T> elementClass) {
        return jsonToObject(jsonString, objectMapper(), elementClass);
    }


    //


    public Optional<String> objectToJson(T object) {
        return objectToJson(object, objectMapper());
    }

    public Optional<String> objectsToJson(List<T> objects) {
        return objectsToJson(objects, objectMapper());
    }


    //


    public Optional<List<T>> jsonToObjects(String jsonString, ObjectMapper mapper, Class<T> elementClass) {
        Optional<List<T>> objects = Optional.empty();
        try {
            objects = Optional.of(mapper.readValue(jsonString, TypeFactory.defaultInstance().constructCollectionType(List.class, elementClass)));
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error(ex.toString());
        }
        return objects;
    }

    public Optional<T> jsonToObject(String jsonString, ObjectMapper mapper, Class<T> elementClass) {
        Optional<T> objects = Optional.empty();
        try {
            objects = Optional.of(mapper.readValue(jsonString, elementClass));
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error(ex.toString());
        }
        return objects;
    }

    public Optional<String> objectToJson(T object, ObjectMapper mapper) {
        Optional<String> json = Optional.empty();
        try {
            json = Optional.of(mapper.writeValueAsString(object));
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error(ex.toString());
        }
        return json;
    }

    public Optional<String> objectsToJson(List<T> objects, ObjectMapper mapper) {
        Optional<String> json = Optional.empty();
        try {
            json = Optional.of(mapper.writeValueAsString(objects));
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error(ex.toString());
        }
        return json;
    }

    public ObjectMapper objectMapper(String dateFormat) {
        ObjectMapper mapper = objectMapper();
        DateFormat df = new SimpleDateFormat(dateFormat);
        //df.setTimeZone(TimeZone.getTimeZone(DEFAULT_TIMEZONE));
        mapper.setDateFormat(df);
        return mapper;
    }

    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        return mapper;
    }


}


