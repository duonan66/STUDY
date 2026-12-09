package com.learnpath.util;

public class ParamUtil {

    public static Long toLong(Object value) {
        if (value == null) return null;
        try {
            return Long.parseLong(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer toInt(Object value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer toInt(Object value, int defaultValue) {
        Integer result = toInt(value);
        return result != null ? result : defaultValue;
    }
}
