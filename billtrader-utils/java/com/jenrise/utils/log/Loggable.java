package com.jenrise.utils.log;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;

/**
 * Created by jw on 21/11/16.
 */
public interface Loggable<T> {
    static void error(String message, String className) {
        Logger logger =  LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
        logger.error(message);
    }

    static void info(String message, String className) {
        Logger logger =  LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
        logger.info(message);
    }

    static void warn(String message, String className) {
        Logger logger =  LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
        logger.warn(message);
    }

    static void error(String message, Class className) {
        error(message, className.getName());
    }

    static void info(String message, Class className) {
        info(message, className.getName());
    }

    static void warn(String message, Class className) {
        warn(message, className.getName());
    }
}
