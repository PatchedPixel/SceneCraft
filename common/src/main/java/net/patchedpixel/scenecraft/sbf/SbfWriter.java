package net.patchedpixel.scenecraft.sbf;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.zip.CRC32;
import java.util.zip.CheckedOutputStream;

public final class SbfWriter {
    private SbfWriter() {}

    public static void writeRecord(DataOutputStream out, RecordHeader header, byte[] payload) throws IOException {
        if(payload.length != header.length()) {
            throw new IllegalArgumentException("Payload length mismatch");
        }

        CRC32 crc = new CRC32();
        DataOutputStream crcOut = new DataOutputStream(new CheckedOutputStream(out, crc));

        SbfUtils.writeRecordDataHeader(crcOut, header);
        crcOut.write(payload);
        crcOut.flush();

        out.writeInt((int) crc.getValue());
    }
}
