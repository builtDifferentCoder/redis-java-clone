package Implementations;

import Storage.Storage;

import java.util.List;

public class Implementation {
    private final Storage storage = new Storage();

    public String rpush(String key, List<String> values) {
        List<String> arr = storage.getListKey(key);
        for (String val : values) arr.addLast(val);
        storage.setKey(key,arr);
        return String.valueOf(arr.size());
    }
}
