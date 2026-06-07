package com.jenrise.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Created by jw on 17/04/2016.
 */
public class StringUtils extends org.apache.commons.lang3.StringUtils{

    public static List<String> getListFromString(String countries, String delimiter){
        return Arrays.asList(countries.split(delimiter));
    }

    public static String domain(String emailAddress) throws StringUtilsException {
        if (emailAddress.toLowerCase().contains("@")) {
            return emailAddress.toLowerCase().split("@")[1];
        } else {
            throw new StringUtilsException("Invalid email address. Email address does not contain @");
        }
    }

    public static class StringUtilsException  extends Exception {
        public StringUtilsException(String message) {
            super(message);
        }
    }

    public static String formatDate(final String dateText, final String sourceFarmat, final String targetFormat) throws ParseException {
        if (null == dateText || null == sourceFarmat ||  null == targetFormat){
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(sourceFarmat);
        Date date = formatter.parse(dateText);
        SimpleDateFormat sdf = new SimpleDateFormat(targetFormat);
        return sdf.format(date);
    }

    public static String formatDate(final Date date, final String targetFormat) throws ParseException {
        if (null == date ||  null == targetFormat){
          return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(targetFormat);
        return sdf.format(date);
    }

    public static String paramReplace(final String parameterString, final String... individualValues){
        String mainString = parameterString;
        int index=0;
        for (String replaceString:individualValues){
            index++;
            mainString = mainString.replace("$"+index,replaceString);
        }
        return mainString;
    }

}
