package Storage;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public class Streams {
    private Map<String, TreeMap<String, TreeMap<String, String>>> streams =
            new ConcurrentHashMap<>();

    public TreeMap<String, TreeMap<String, String>> getKey(String key) {
        return streams.getOrDefault(key, new TreeMap<>());
    }

    public void setKey(String key,
                       TreeMap<String, TreeMap<String, String>> entries) {
        streams.put(key, entries);
    }

}
