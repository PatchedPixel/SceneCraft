package net.patchedpixel.scenecraft.sbf;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;

public final class SbfReader {
    private SbfReader() {}

    public static RecordData readRecord(DataInputStream in) throws IOException {
        CRC32 crc = new CRC32();
        DataInputStream crcIn = new DataInputStream(new CheckedInputStream(in, crc));

        RecordHeader header = SbfUtils.readRecordDataHeader(crcIn);
        if (header.length() > SbfFormat.MAX_RECORD_PAYLOAD_LENGTH) {
            throw new IOException("Record payload payload too large: " + header.length());
        }

        byte[] payload = new byte[header.length()];
        crcIn.readFully(payload);

        int storedCrc = in.readInt();
        if ((int) crc.getValue() != storedCrc) {
            throw new IOException("Corrupt record payload: CRC mismatch");
        }

        return new RecordData(header, payload);
    }
}
