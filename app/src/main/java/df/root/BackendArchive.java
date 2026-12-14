package df.root;

import org.tukaani.xz.XZInputStream;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Reads one byte-identical daemon from the solid XZ archive. */
final class BackendArchive {
    private static final int BLOCK = 512;
    private static final long MAX_ENTRY = 8L * 1024 * 1024;

    private BackendArchive() {}

    static void extract(InputStream source, String entryName, OutputStream output,
                        String expectedSha256) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[65536];
        boolean found = false;
        try (XZInputStream xz = new XZInputStream(source, 131072);
             DataInputStream tar = new DataInputStream(xz)) {
            byte[] header = new byte[BLOCK];
            while (readHeader(tar, header)) {
                if (empty(header)) break;
                String name = field(header, 0, 100);
                long size = octal(header, 124, 12);
                if (size < 0 || size > MAX_ENTRY)
                    throw new IOException("Invalid backend archive entry size");
                boolean selected = (name.equals(entryName) || name.equals("./" + entryName)) &&
                        (header[156] == 0 || header[156] == '0');
                if (selected && found) throw new IOException("Duplicate backend archive entry");
                long remaining = size;
                while (remaining > 0) {
                    int n = tar.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                    if (n < 0) throw new EOFException("Truncated backend archive");
                    if (selected) {
                        output.write(buffer, 0, n);
                        digest.update(buffer, 0, n);
                    }
                    remaining -= n;
                }
                if (selected) found = true;
                long padding = (BLOCK - size % BLOCK) % BLOCK;
                while (padding > 0) {
                    int n = tar.read(buffer, 0, (int) Math.min(buffer.length, padding));
                    if (n < 0) throw new EOFException("Truncated backend archive padding");
                    padding -= n;
                }
            }
            // Reading the XZ footer verifies the compressed stream checksum.
            while (tar.read(buffer) != -1) { }
        }
        if (!found || !hex(digest.digest()).equals(expectedSha256))
            throw new IOException("Backend archive integrity check failed: " + entryName);
    }

    private static boolean readHeader(DataInputStream in, byte[] header) throws IOException {
        int first = in.read();
        if (first < 0) return false;
        header[0] = (byte) first;
        in.readFully(header, 1, BLOCK - 1);
        return true;
    }

    private static boolean empty(byte[] header) {
        for (byte value : header) if (value != 0) return false;
        return true;
    }

    private static String field(byte[] block, int offset, int length) {
        int end = offset;
        while (end < offset + length && block[end] != 0) end++;
        return new String(block, offset, end - offset, StandardCharsets.US_ASCII);
    }

    private static long octal(byte[] block, int offset, int length) throws IOException {
        long value = 0;
        boolean seen = false;
        for (int i = offset; i < offset + length; i++) {
            int b = block[i] & 0xff;
            if (b == 0 || b == ' ') continue;
            if (b < '0' || b > '7') throw new IOException("Invalid tar entry length");
            value = value * 8 + (b - '0');
            seen = true;
        }
        return seen ? value : 0;
    }

    private static String hex(byte[] bytes) {
        StringBuilder value = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) value.append(String.format("%02x", b & 0xff));
        return value.toString();
    }
}
