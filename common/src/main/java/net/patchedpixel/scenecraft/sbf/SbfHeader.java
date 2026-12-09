package net.patchedpixel.scenecraft.sbf;

public record SbfHeader(
        int formatVersion,
        int flags,
        String contentType,
        int compression
) {
    public SbfHeader {
        if (formatVersion < 0 || formatVersion > 0xFFFF)
            throw new IllegalArgumentException("formatVersion di luar u16: " + formatVersion);
        if (flags < 0 || flags > 0xFFFF)
            throw new IllegalArgumentException("flags di luar u16: " + flags);
        if (contentType == null || contentType.length() != 4)
            throw new IllegalArgumentException("contentType harus 4 karakter");
        if (compression < 0 || compression > 0xFF)
            throw new IllegalArgumentException("compression di luar u8: " + compression);
    }
}
