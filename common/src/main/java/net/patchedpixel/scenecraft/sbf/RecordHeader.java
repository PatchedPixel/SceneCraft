package net.patchedpixel.scenecraft.sbf;

import net.patchedpixel.scenecraft.scrf.RecordDataTypes;

import java.util.Objects;

public record RecordHeader(
        RecordDataTypes type,
        int compression,
        int length,
        int uncompressedLength
) {
    public RecordHeader {
        Objects.requireNonNull(type, "Record type is null");
        if (compression > SbfFormat.COMPRESSION_ZSTD || compression < 0) {
            throw new IllegalArgumentException("Invalid compression mode: " + compression);
        }
        if (length < 0) {
            throw new IllegalArgumentException("Invalid length: " + length);
        }
        if (uncompressedLength < 0) {
            throw new IllegalArgumentException("Invalid uncompressed length: " + uncompressedLength);
        }
    }
}
