// DWR Runner, 2026-12-27. Relocate baked-in paths only in bundled Winlator runtimes.
package com.winlator.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

final class RuntimePaths {
    static final String ORIGINAL = "/data/data/com.winlator";
    static final String LOCAL = "/data/data/io.dwrplayer";
    private static final byte[] FROM = ORIGINAL.getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TO = LOCAL.getBytes(StandardCharsets.US_ASCII);

    private RuntimePaths() {}

    static void copy(InputStream input, OutputStream output, byte[] buffer) throws IOException {
        // ELF offsets must not change. Carry any partial path across read boundaries.
        if (FROM.length != TO.length || buffer.length < FROM.length) throw new IOException("Unexpected path size");
        int carry = 0;
        int read;
        while ((read = input.read(buffer, carry, buffer.length - carry)) != -1) {
            int size = carry + read;
            int i = 0;
            while (i <= size - FROM.length) {
                if (buffer[i] == FROM[0]) {
                    int n = 1;
                    while (n < FROM.length && buffer[i+n] == FROM[n]) n++;
                    if (n == FROM.length) {
                        System.arraycopy(TO, 0, buffer, i, TO.length);
                        i += FROM.length;
                        continue;
                    }
                }
                i++;
            }
            output.write(buffer, 0, i);
            carry = size - i;
            System.arraycopy(buffer, i, buffer, 0, carry);
        }
        output.write(buffer, 0, carry);
    }
}
