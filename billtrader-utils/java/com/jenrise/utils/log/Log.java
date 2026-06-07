package com.jenrise.utils.log;

import java.util.Arrays;
import java.util.stream.Collectors;

public class Log {

    public static void error(final org.slf4j.Logger log, Exception ex){
        log.error(ex.toString());
        log.error(
                Arrays.stream(ex.getStackTrace())
                        .map(element->
                                "\t"+element.getLineNumber() + ":" + element.getClassName() + "." + element.getMethodName()

                        ).limit(20).collect(Collectors.joining("\n")));
        log.error("...");
    }
}
