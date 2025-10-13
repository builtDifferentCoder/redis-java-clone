import Implementations.Implementation;
import Storage.Storage;
import Storage.Streams;


import java.io.*;
import java.util.*;


public class Redis {
    private final Storage storage = new Storage();
    private final Implementation implementation = new Implementation();
    private final Streams streams = new Streams();

    public Vector<String> readCommand(BufferedReader in) throws IOException {
        Vector<String> args = new Vector<>();
        while (true) {
            //clear the args command after reading one complete argument
            args.clear();
            String line = in.readLine();
            if (line == null) return null;
            if (line.charAt(0) != '*') throw new InterruptedIOException("The " +
                    "command must start with * followed by array size");
            int argsv = Integer.parseInt(line.substring(1));
            for (int i = 0; i < argsv; i++) {
                line = in.readLine();
                if (line.charAt(0) != '$') throw new InterruptedIOException(
                        "The command must start with $ followed by size");
                int argLen = Integer.parseInt(line.substring(1));
                line = in.readLine();
                if (line.length() != argLen) throw new InterruptedIOException(
                        "The command size must be equal to argLen ");
                args.add(line);
            }
            return args;
        }
    }


    public Object executeCommand(Vector<String> args) throws InterruptedException {
        return switch (args.getFirst().toLowerCase()) {
            case "ping" -> "PONG";
            case "echo" -> args.get(1);
            case "get" -> {
                String res = storage.getKey(args.get(1));
                if (res == null) yield "-1";
                yield res;
            }
            case "set" -> {
                String key = args.get(1);
                String value = args.get(2);
                if (args.size() >= 5 && args.get(3).equalsIgnoreCase("px")) {
                    long expiryTime = Long.parseLong(args.get(4));
                    storage.setKey(key, value, System.currentTimeMillis() + expiryTime);
                } else
                    storage.setKey(key, value);

                yield "OK";
            }
            case "rpush" -> {
                String key = args.get(1);
                List<String> values = new ArrayList<>(args.subList(2, args.size()));
                yield implementation.rpush(key, values);
            }
            case "lrange" -> {
                String key = args.get(1);
                int index1 = Integer.parseInt(args.get(2));
                int index2 = Integer.parseInt(args.get(3));
                yield implementation.lrange(key, index1, index2);
            }
            case "lpush" -> {
                String key = args.get(1);
                List<String> values = new ArrayList<>(args.subList(2, args.size()));
                yield implementation.lpush(key, values);
            }
            case "llen" -> {
                String key = args.get(1);
                yield implementation.llen(key);
            }
            case "lpop" ->
                    implementation.lpop(args.subList(1, args.size()).toArray(new String[0]));
            case "blpop" -> {
                String key = args.get(1);
                Double timeOutSeconds = Double.parseDouble(args.get(2));
                yield implementation.blpop(key, timeOutSeconds);
            }
            case "type" -> {
                String key = args.get(1);
                if (storage.getKey(key) != null) yield "string";
                else if (storage.isKeyNull(key)) yield "streams";
                else yield "none";
            }
            case "xadd" -> {
                String key = args.get(1);
                String streamKey = args.get(2);
                String fieldKey = args.get(3);
                String fieldKeyVal = args.get(4);
                yield implementation.xadd(key, streamKey, fieldKey
                        , fieldKeyVal);
            }
            default -> throw new IllegalArgumentException("Command not " +
                    "supported " + args.get(1));
        };
    }
}
