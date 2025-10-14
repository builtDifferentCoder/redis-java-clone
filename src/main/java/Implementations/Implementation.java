package Implementations;

import Storage.Storage;
import Storage.Streams;

import java.util.*;


public class Implementation {
    private final Storage storage = new Storage();
    private final Streams streams = new Streams();

    public int rpush(String key, List<String> values) {
        List<String> arr = storage.getListKey(key);
        for (String val : values) arr.addLast(val);
        storage.setKey(key, arr);
        return arr.size();
    }

    public List<String> lrange(String key, int start, int end) {
        List<String> arr = storage.getListKey(key);
        int length = arr.size();
        if (start < 0) start = length + start;
        if (end < 0) end = length + end;
        if (arr.isEmpty() || start >= length || start >= end)
            return Collections.emptyList();
        return arr.subList(start, end + 1);
    }

    public int lpush(String key, List<String> values) {
        List<String> arr = storage.getListKey(key);
        for (String val : values) arr.addFirst(val);
        storage.setKey(key, arr);
        return arr.size();
    }

    public int llen(String key) {
        boolean isKeyNull = storage.isKeyNull(key);
        if (isKeyNull) return 0;
        List<String> arr = storage.getListKey(key);
        return arr.size();
    }

    public List<String> lpop(String... args) {
        String key = args[0];
        boolean isKeyNull = storage.isKeyNull(key);
        if (isKeyNull) return null;
        String count = args[1];
        List<String> values = storage.getListKey(key);
        List<String> res = new LinkedList<>();
        if (count != null) {
            int c = Integer.parseInt(count);
            if (c >= values.size()) return values;
            for (int i = 0; i < c; i++) res.add(values.removeFirst());
        } else
            res.add(values.removeFirst());
        return res;
    }

    public String blpop(String key, Double timeOutSeconds) throws InterruptedException {
        if (timeOutSeconds < 0)
            throw new NumberFormatException("Timeout cannot " +
                    "be negative");
        long timeOutMillis = (long) (timeOutSeconds * 1000);
        long startTime = System.currentTimeMillis();
        while (true) {
            List<String> values = storage.getListKey(key);
            if (values != null && !values.isEmpty()) {
                return values.removeFirst();
            }
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed >= timeOutMillis) {
                return null;
            }
            //polling sleep for some time
            long remaining = timeOutMillis - elapsed;
            Thread.sleep(Math.min(100, remaining));
        }
    }

    private long parseTime(String time) {
        return Long.parseLong(time);
    }

    private int parseStreamId(String id) {
        return Integer.parseInt(id);
    }

    public void addToStream(TreeMap<String, TreeMap<String, String>> entries,
                            String key,
                            String streamKey, String fieldKey, String fieldVal) {
        TreeMap<String, String> fields = entries.getOrDefault(streamKey,
                new TreeMap<>());
        fields.put(fieldKey, fieldVal);
        entries.put(streamKey, fields);
        streams.setKey(key, entries);
    }

    private String[] splitString(String val) {
        return val.split("-");
    }

    private String autoGenerateId(int id) {
        String time = String.valueOf(System.currentTimeMillis());
        return time + "-" + id;
    }

    public String xadd(String key, String streamKey, String fieldKey,
                       String fieldVal) {
        TreeMap<String, TreeMap<String, String>> entries = streams.getKey(key);
        String time = String.valueOf(System.currentTimeMillis());
        if (streamKey.equals("*") && entries.isEmpty()) {
            int streamId = 0;
            String newStreamKeyForNoEntries = autoGenerateId(streamId);
            addToStream(entries, key, newStreamKeyForNoEntries, fieldKey, fieldVal);
            return newStreamKeyForNoEntries;
        } else if (streamKey.equals("*")) {
            String lastKeyEntry = entries.lastKey();
            String[] sp = splitString(lastKeyEntry);
            int sId = parseStreamId(sp[1]);
            String newSid = autoGenerateId(sId + 1);
            addToStream(entries, key, newSid, fieldKey, fieldVal);
            return newSid;
        }
        String[] split = splitString(streamKey);
        if (split[0].equals("*") && entries.isEmpty()) {
            int sid = 0;
            String newSidWithNoTime = autoGenerateId(sid);
            addToStream(entries, key, newSidWithNoTime, fieldKey, fieldVal);
            return newSidWithNoTime;
        } else if (split[0].equals("*")) {
            String lastKey = entries.lastKey();
            String[] sp = splitString(lastKey);
            int sid = parseStreamId(sp[1]);
            String newSidWithEntries = autoGenerateId(sid + 1);
            addToStream(entries, key, newSidWithEntries, fieldKey,
                    fieldVal);
            return newSidWithEntries;
        }
        if (!entries.isEmpty()) {
            String lastKey = entries.lastKey();
            String[] sp = splitString(lastKey);
            long t = parseTime(split[0]);
            int s = parseStreamId(split[1]);
            if (t < parseTime(sp[0]))
                return "ERR the time entered is less last entries time";
            if (s <= parseStreamId(sp[1]))
                return "ERR the ID entered is less than last entry ID";
            addToStream(entries, key, streamKey, fieldKey, fieldVal);
            return streamKey;
        }

        return "ERR Invalid stream id or parameters";
    }

//    public String xadd(String key, String streamKey,
//                       String fieldKey, String fieldKeyVal) {
//        String[] splittedStreamKey = streamKey.split("-");
//        long timeInMillis = Long.parseLong(splittedStreamKey[0]);
//        int streamId = Integer.parseInt(splittedStreamKey[1]);
//        TreeMap<String, TreeMap<String, String>> entries = streams.getKey(key);
//        if (!entries.isEmpty()) {
//            String lastEntryKey = entries.lastKey();
//            String[] parsedLastEntry = lastEntryKey.split("-");
//            long lastEntryKeyTime = Long.parseLong(parsedLastEntry[0]);
//            int lastEntryKeyId = Integer.parseInt(parsedLastEntry[1]);
//            if (timeInMillis < lastEntryKeyTime)
//                return "ERR The time entered is less than last than last entries " +
//                        "time";
//            if (streamId <= lastEntryKeyId)
//                return "ERR the Id entered is less than last entry Id";
//
//        }
//        TreeMap<String, String> fields = entries.getOrDefault(streamKey,
//                new TreeMap<>());
//        fields.put(fieldKey, fieldKeyVal);
//        entries.put(streamKey, fields);
//        streams.setKey(key, entries);
//        return streamKey;
//    }
}
