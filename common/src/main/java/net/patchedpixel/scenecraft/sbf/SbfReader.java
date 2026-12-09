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

        byte[] payload = new byte[header.length()];
        crcIn.readFully(payload);

        int storedCrc = in.readInt();
        if((int) crc.getValue() != storedCrc) {
            throw new IOException("Corrupt record data: CRC mismatch");
        }

        return new RecordData(header, payload);
    }
}
