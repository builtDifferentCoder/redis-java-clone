package Storage;


import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class Storage {

    private final ConcurrentHashMap<String, Value> db = new ConcurrentHashMap<>();

    public void setKey(String key, String value) {
        Value val = new Value(value);
        db.put(key, val);
    }

    public void setKey(String key, String value, Long expiryTimeInMillis) {
        Value val = new Value(value, expiryTimeInMillis);
        db.put(key, val);
    }

    public void setKey(String key, List<String> values) {
        Value val = new Value(values);
        db.put(key, val);
    }

    public boolean isKeyNull(String key) {
        Value val = db.get(key);
        return val == null;
    }

    public List<String> getListKey(String key) {
        List<String> arr = new LinkedList<>();

        Value val = db.get(key);
        if (val != null && val.values != null) {
            arr = new LinkedList<>(val.values);
        }
        return arr;
    }

    public String getKey(String key) {
        if (db.get(key) != null) {
            Value value = db.get(key);
            if (value.expiryTimeInMillis == null) return value.value;
            else {
                if (value.expiryTimeInMillis < System.currentTimeMillis()) {
                    db.remove(key);
                    return null;
                } else
                    return value.value;
            }
        } else
            return null;
    }

    static class Value {
        String value;
        Long expiryTimeInMillis;
        List<String> values;

        public Value(String value) {
            this.value = value;
        }

        public Value(String value, Long expiryTimeInMillis) {
            this.value = value;
            this.expiryTimeInMillis = expiryTimeInMillis;
        }

        public Value(List<String> values) {
            this.values = values;
        }
    }
}

