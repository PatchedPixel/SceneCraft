package net.patchedpixel.scenecraft.scrf;

import java.nio.charset.StandardCharsets;

public enum RecordDataTypes {
    CHUNK("CHUNK"),
    BLOCK("BLOCK"),
    ENTITY("ENTTY"),
    BLOCK_ENTITY("BLENT"),
    EVENT("EVENT"),
    CUSTOM("CUSTM"),
    UNKNOWN("UNKWN");

    private static final RecordDataTypes[] VALUES = values();

    private final String code;
    private final byte[] codeBytes;
    private final long key;

    RecordDataTypes(String code) {
        if(code.length() != 5 || !code.chars().allMatch(c -> c < 128)) {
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

    public static long pack(byte[] bytes) {
        // TODO for do
        return 1000; // TODO this for do too
    }
}
