package com.issueflow.util;

import java.util.List;
import java.util.Map;

/**
 * JsonUtil – Lightweight JSON serialization without external libraries.
 * Handles String, Number, Boolean, null, List, and Map values.
 */
public class JsonUtil {

    public static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String)  return "\"" + escapeString((String) value) + "\"";
        if (value instanceof Number)  return value.toString();
        if (value instanceof Boolean) return value.toString();
        if (value instanceof List)    return listToJson((List<?>) value);
        if (value instanceof Map)     return mapToJson((Map<?, ?>) value);
        return "\"" + escapeString(value.toString()) + "\"";
    }

    private static String listToJson(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(list.get(i)));
        }
        return sb.append("]").toString();
    }

    private static String mapToJson(Map<?, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(escapeString(entry.getKey().toString())).append("\":");
            sb.append(toJson(entry.getValue()));
            first = false;
        }
        return sb.append("}").toString();
    }

    private static String escapeString(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private JsonUtil() {}
}
