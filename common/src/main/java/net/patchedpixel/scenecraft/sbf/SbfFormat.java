package net.patchedpixel.scenecraft.sbf;

public final class SbfFormat {
    private SbfFormat() {}

    public static final byte[] MAGIC = {
            (byte) 0x89, 0x53, 0x42, 0x46, 0x0D, 0x0A, 0x1A, 0x0A
    };

    public static final int FORMAT_VERSION = 1;

    public static final int HEADER_BODY_SIZE = MAGIC.length + 2 + 2 + 4 + 1;

    public static final int HEADER_SIZE = HEADER_BODY_SIZE + 4;

    public static final int MAX_RECORD_PAYLOAD_LENGTH = 16 * 1024 * 1024;

    public static final int COMPRESSION_NONE = 0;
    public static final int COMPRESSION_ZSTD = 1;
}
