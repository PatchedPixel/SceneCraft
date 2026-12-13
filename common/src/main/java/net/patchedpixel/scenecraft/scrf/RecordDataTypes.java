package net.patchedpixel.scenecraft.scrf;

import java.nio.charset.StandardCharsets;

/**
 * List of allowed record data type
 */
public enum RecordDataTypes {
    CHUNK("CHUNK"),
    BLOCK("BLOCK"),
    ENTITY("ENTTY"),
    BLOCK_ENTITY("BLENT"),
    EVENT("EVENT"),
    CUSTOM("CUSTM"),
    UNKNOWN("UNKWN");

    public static final int CODE_LENGTH = 5;

    private static final RecordDataTypes[] VALUES = values();

    private final String code;
    private final byte[] codeBytes;
    private final long key;

    RecordDataTypes(String code) {
        if (code.length() != CODE_LENGTH || !code.chars().allMatch(c -> c < 128)) {
            throw new IllegalArgumentException("Type code must be 5 ASCII chars: " + code);
        }
        this.code = code;
        this.codeBytes = code.getBytes(StandardCharsets.US_ASCII);
        this.key = pack(codeBytes);
    }

    public String code() {
        return code;
    }

    public byte[] codeBytes() {
        return codeBytes;
    }

    // Packs 5 bytes to long
    private static long pack(byte[] bytes) {
        long result = 0;
        for (byte b : bytes) {
            result = (result << 8) | (b & 0xFF);
        }

        return result;
    }

    public static RecordDataTypes fromBytes(byte[] bytes) {
        if (bytes.length != CODE_LENGTH) {
            return UNKNOWN;
        }
        long key = pack(bytes);
        for (RecordDataTypes type : VALUES) {
            if (type.key == key) {
                return type;
            }
        }

        return UNKNOWN;
    }
}
