package Storage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Streams {
    private Map<String, HashMap<String, HashMap<String, String>>> streams =
            new ConcurrentHashMap<>();

    public HashMap<String, HashMap<String, String>> getKey(String key) {
        return streams.getOrDefault(key, new HashMap<>());
    }

    public void setKey(String key,
                       HashMap<String, HashMap<String, String>> entries) {
        streams.put(key, entries);
    }

    public boolean isKeyNull(String key) {
        return streams.containsKey(key);
    }
}
