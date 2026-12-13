package net.patchedpixel.scenecraft.sbf;

public record RecordData(
        RecordHeader header,
        byte[] payload
) {
    public RecordData {
        if (header == null) {
            throw new NullPointerException("Record header is null");
        }
        if (payload == null) {
            throw new NullPointerException("Record payload is null");
        }
    }
}
