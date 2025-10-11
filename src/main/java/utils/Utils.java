package utils;

import java.util.List;

public class Utils {

    public String encodeResponse(Object s) {
        if (s instanceof String) {
            int size = ((String) s).length();
            return "$" + size + "\r\n" + s + "\r\n";
        } else if (s instanceof Integer || s instanceof Long) {
            if (((int) s) <= 0) return ":" + s + "\r\n";
            return s + "\r\n";
        } else if (s instanceof List) {
            if (((List<?>) s).isEmpty()) return ":0\r\n";
            List<String> serialized = ((List<?>) s).stream().map(item -> {
                String val = String.valueOf(item);
                return "$" + val.length() + "\r\n" + val + "\r\n";
            }).toList();
            return "*" + serialized.size() + "\r\n" + String.join("", serialized);
        }
        return "$-1\r\n";
    }
}
