package com.winlator.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class VerifyPaths {
    public static void main(String[] args) throws Exception {
        String path = RuntimePaths.ORIGINAL;
        String source = "\0elf\0" + path + "/files/rootfs" + path + path + "!" + path.substring(0, 14);
        byte[] bytes = source.getBytes(StandardCharsets.US_ASCII);
        byte[] expected = source.replace(path, RuntimePaths.LOCAL).getBytes(StandardCharsets.US_ASCII);
        for (int n = path.length(); n <= 256; ++n) {
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            RuntimePaths.copy(new ByteArrayInputStream(bytes), result, new byte[n]);
            if (!Arrays.equals(expected, result.toByteArray())) throw new AssertionError("buffer " + n);
        }
        if (args.length == 2) {
            try (InputStream in = new FileInputStream(args[0]); OutputStream out = new FileOutputStream(args[1])) {
                RuntimePaths.copy(in, out, new byte[65536]);
            }
        }
        System.out.println("OK: path relocation, chunk boundaries and partial matches");
    }
}
