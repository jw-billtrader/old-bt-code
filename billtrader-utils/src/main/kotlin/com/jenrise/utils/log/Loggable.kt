package com.jenrise.utils.log


import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.lang.invoke.MethodHandles

/**
 * Created by jw on 21/11/16.
 */
interface Loggable<T> {
    companion object {
        fun error(message: String, className: String) {
            val logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
            logger.error(message)
        }

        fun info(message: String, className: String) {
            val logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
            logger.info(message)
        }

        fun warn(message: String, className: String) {
            val logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
            logger.warn(message)
        }

        fun error(message: String, className: Class<*>) {
            error(message, className.name)
        }

        fun info(message: String, className: Class<*>) {
            info(message, className.name)
        }

        fun warn(message: String, className: Class<*>) {
            warn(message, className.name)
        }
    }
}
