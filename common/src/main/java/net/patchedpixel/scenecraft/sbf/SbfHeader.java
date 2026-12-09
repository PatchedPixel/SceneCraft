package net.patchedpixel.scenecraft.sbf;

public record SbfHeader(
        int formatVersion,
        int flags,
        String contentType,
        int compression
) {
    public SbfHeader {
        if (formatVersion < 0 || formatVersion > 0xFFFF) {
            throw new IllegalArgumentException("formatVersion out of u16 range: " + formatVersion);
        }
        if (flags < 0 || flags > 0xFFFF) {
            throw new IllegalArgumentException("flags out of u16 range: " + flags);
        }
        if (contentType == null || contentType.length() != 4) {
            throw new IllegalArgumentException("contentType must be 4 characters: " + contentType);
        }
        if (!contentType.chars().allMatch(c -> c < 128)) {
            throw new IllegalArgumentException("contentType must be ASCII: " + contentType);
        }
        if (compression < 0 || compression > SbfFormat.COMPRESSION_ZSTD) {
            throw new IllegalArgumentException("Invalid compression mode: " + compression);
        }
    }
}
