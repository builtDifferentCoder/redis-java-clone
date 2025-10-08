package Storage;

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

        public Value(String value) {
            this.value = value;
        }

        public Value(String value, Long expiryTimeInMillis) {
            this.value = value;
            this.expiryTimeInMillis = expiryTimeInMillis;
        }
    }
}

