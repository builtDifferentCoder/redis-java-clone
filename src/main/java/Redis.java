import Storage.Storage;

import java.io.*;
import java.util.Vector;


public class Redis {
    private final Storage storage = new Storage();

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
                args.add(line.toLowerCase());
            }
            return args;
        }
    }

    public String encodeResponse(String s) {
        int size = s.length();
        return "$" + size + "\r\n" + s + "\r\n";
    }

    public String executeCommand(Vector<String> args) {
        return switch (args.getFirst()) {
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
            default -> throw new IllegalArgumentException("Command not " +
                    "supported " + args.get(1));
        };
    }
}
