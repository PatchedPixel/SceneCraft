package net.patchedpixel.scenecraft.sbf;

public record RecordDataHeader(
        String dataType,
        int compression,
        int length,
        int uncompressedLength
) {
    public static final int HEADER_BODY_SIZE = 5 + 1 + 4 + 4;

    public RecordDataHeader {
        if(dataType == null || dataType.length() != 5) {
            throw new IllegalArgumentException("Invalid type: " + dataType);
        }
        if(!dataType.chars().allMatch(c -> c < 128)) {
            throw new IllegalArgumentException("Type must be ASCII: " + dataType);
        }
        if(compression > SbfFormat.COMPRESSION_ZSTD || compression < 0) {
            throw new IllegalArgumentException("Invalid compression mode: " + compression);
        }
        if(length < 0) {
            throw new IllegalArgumentException("Invalid length: " + length);
        }
        if(uncompressedLength < 0) {
            throw new IllegalArgumentException("Invalid uncompressed length: " + uncompressedLength);
        }
    }
}
