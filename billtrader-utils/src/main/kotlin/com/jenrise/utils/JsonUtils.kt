package com.jenrise.utils

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.type.TypeFactory
import org.slf4j.LoggerFactory

import java.lang.invoke.MethodHandles
import java.text.SimpleDateFormat
import java.util.Optional

class JsonUtils<T> {

    fun jsonToObjects(jsonString: String, dateFormat: String, elementClass: Class<T>): Optional<List<T>> {
        return jsonToObjects(jsonString, objectMapper(dateFormat), elementClass)
    }

    fun jsonToObjects(jsonString: String, elementClass: Class<T>): Optional<List<T>> {
        return jsonToObjects(jsonString, objectMapper(), elementClass)
    }

    fun jsonToObject(jsonString: String, dateFormat: String, elementClass: Class<T>): Optional<T> {
        return jsonToObject(jsonString, objectMapper(dateFormat), elementClass)
    }

    fun jsonToObject(jsonString: String?, elementClass: Class<T>): Optional<T> {
        jsonString?.let {
            return jsonToObject(jsonString, objectMapper(), elementClass)
        }
        return Optional.empty()
    }


    fun jsonToObjects(jsonString: String, mapper: ObjectMapper, elementClass: Class<T>): Optional<List<T>> {
        var objects = Optional.empty<List<T>>()
        try {
            objects = Optional.of(mapper.readValue(jsonString, TypeFactory.defaultInstance().constructCollectionType(List::class.java, elementClass)))
        } catch (ex: Exception) {
            ex.printStackTrace()
            log.error(ex.toString())
        }

        return objects
    }

    fun jsonToObject(jsonString: String, mapper: ObjectMapper, elementClass: Class<T>): Optional<T> {
        var objects = Optional.empty<T>()
        try {
            objects = Optional.of(mapper.readValue(jsonString, elementClass))
        } catch (ex: Exception) {
            ex.printStackTrace()
            log.error(ex.toString())
        }

        return objects
    }

    @JvmOverloads
    fun objectToJson(`object`: T, mapper: ObjectMapper = objectMapper()): Optional<String> {
        var json = Optional.empty<String>()
        try {
            json = Optional.of(mapper.writeValueAsString(`object`))
        } catch (ex: Exception) {
            ex.printStackTrace()
            log.error(ex.toString())
        }

        return json
    }

    @JvmOverloads
    fun objectsToJson(objects: List<T>, mapper: ObjectMapper = objectMapper()): Optional<String> {
        var json = Optional.empty<String>()
        try {
            json = Optional.of(mapper.writeValueAsString(objects))
        } catch (ex: Exception) {
            ex.printStackTrace()
            log.error(ex.toString())
        }

        return json
    }

    fun objectMapper(dateFormat: String): ObjectMapper {
        val mapper = objectMapper()
        val df = SimpleDateFormat(dateFormat)
        //df.setTimeZone(TimeZone.getTimeZone(DEFAULT_TIMEZONE));
        mapper.dateFormat = df
        return mapper
    }

    fun objectMapper(): ObjectMapper {
        return ObjectMapper()
    }

    companion object {

        private val log = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
    }


}


