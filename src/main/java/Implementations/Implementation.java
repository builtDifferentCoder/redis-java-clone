package Implementations;

import Storage.Storage;

import java.util.Collections;
import java.util.List;

public class Implementation {
    private final Storage storage = new Storage();

    public int rpush(String key, List<String> values) {
        List<String> arr = storage.getListKey(key);
        for (String val : values) arr.addLast(val);
        storage.setKey(key,arr);
        return arr.size();
    }
    public List<String> lrange(String key,int start,int end){
        List<String>arr=storage.getListKey(key);
        int length=arr.size();
        if(start<0) start=length+start;
        if(end<0)end=length+end;
        if(arr.isEmpty() ||start>=length||start>=end) return Collections.emptyList();
        return arr.subList(start,end+1);
    }
    public int lpush(String key,List<String>values){
        List<String>arr=storage.getListKey(key);
        for(String val:values) arr.addFirst(val);
        storage.setKey(key,arr);
        return arr.size();
    }
    public int llen(String key){
        boolean isKeyNull= storage.isKeyNull(key);
        if(isKeyNull) return 0;
        List<String>arr=storage.getListKey(key);
        return arr.size();
    }
}
