package com.sch.booksalemanagesystem142.Utils;

import com.sch.booksalemanagesystem142.Exception.ValidationException;

public class Preconditions {

    public static void checkNotNull(Object obj, String message) {
        if (obj == null) throw new ValidationException(message);
    }

    public static void checkPositive(int value, String message) {
        if (value <= 0) throw new ValidationException(message);
    }

    public static void checkNotBlank(String str, String msg) {
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException(msg);
        }
    }
}
