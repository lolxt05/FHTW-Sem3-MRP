package org.mrp.model.requests;

import org.json.JSONObject;
import org.mrp.model.exceptions.ValidationException;

import java.util.Collection;
import java.util.Set;

final class RequestFields {

    private RequestFields() {
    }

    static void checkAllowed(JSONObject json, Set<String> allowedFields) {
        for (String key : json.keySet()) {
            if (!allowedFields.contains(key)) {
                throw new ValidationException("Unknown field: " + key);
            }
        }
    }

    static void checkAllowed(Collection<String> keys, Set<String> allowedFields) {
        for (String key : keys) {
            if (!allowedFields.contains(key)) {
                throw new ValidationException("Unknown field: " + key);
            }
        }
    }

    static int parseInt(String value, String key) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(key + " must be an integer");
        }
    }

    static float parseFloat(String value, String key) {
        try {
            float number = Float.parseFloat(value);
            if (Float.isNaN(number) || Float.isInfinite(number))
                throw new ValidationException(key + " must be a number");
            return number;
        } catch (NumberFormatException e) {
            throw new ValidationException(key + " must be a number");
        }
    }

    static String requireString(JSONObject json, String key) {
        if (!json.has(key) || json.isNull(key))
            throw new ValidationException(key + " is required");
        Object value = json.get(key);
        if (!(value instanceof String s))
            throw new ValidationException(key + " must be a string");
        return s;
    }

    static int requireInt(JSONObject json, String key) {
        if (!json.has(key) || json.isNull(key))
            throw new ValidationException(key + " is required");
        Object value = json.get(key);
        if (!(value instanceof Integer i))
            throw new ValidationException(key + " must be an integer");
        return i;
    }
}
