package net.patchedpixel.scenecraft.sbf;

import net.patchedpixel.scenecraft.scrf.RecordDataTypes;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;

public final class SbfUtils {
    private SbfUtils() {}

    public static void writeFileHeader(DataOutputStream out, SbfHeader header) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream(SbfFormat.HEADER_BODY_SIZE);
        DataOutputStream body = new DataOutputStream(output);

        body.write(SbfFormat.MAGIC);
        body.writeShort(header.formatVersion());
        body.writeShort(header.flags());
        body.write(header.contentType().getBytes(StandardCharsets.US_ASCII));
        body.writeByte(header.compression());

        byte[] bytes = output.toByteArray();
        CRC32 crc = new CRC32();
        crc.update(bytes);

        out.write(bytes);
        out.writeInt((int) crc.getValue());
    }

    public static SbfHeader readFileHeader(DataInputStream in) throws IOException {
        byte[] headerBytes = new byte[SbfFormat.HEADER_BODY_SIZE];
        in.readFully(headerBytes);
        int storedCrc = in.readInt();

        CRC32 crc = new CRC32();
        crc.update(headerBytes);
        if ((int) crc.getValue() != storedCrc) {
            throw new IOException("Corrupt file header: CRC32 mismatch");
        }

        DataInputStream body = new DataInputStream(new ByteArrayInputStream(headerBytes));
        byte[] magic = new byte[SbfFormat.MAGIC.length];
        body.readFully(magic);
        if (!Arrays.equals(magic, SbfFormat.MAGIC)) {
            throw new IOException("Not SBF file");
        }

        int formatVersion = body.readUnsignedShort();
        int flags = body.readUnsignedShort();
        byte[] type = new byte[4];
        body.readFully(type);
        String contentType = new String(type, StandardCharsets.US_ASCII);
        int compression = body.readUnsignedByte();

        return new SbfHeader(formatVersion, flags, contentType, compression);
    }

    public static void writeRecordDataHeader(DataOutputStream out, RecordHeader header) throws IOException {
        if (header.type() == RecordDataTypes.UNKNOWN) {
            throw new IllegalArgumentException("Cannot write UNKNOWN record type");
        }

        out.write(header.type().codeBytes());
        out.writeByte(header.compression());
        out.writeInt(header.length());
        out.writeInt(header.uncompressedLength());
    }

    public static RecordHeader readRecordDataHeader(DataInputStream in) throws IOException {
        byte[] typeBytes = new byte[RecordDataTypes.CODE_LENGTH];
        in.readFully(typeBytes);
        RecordDataTypes type = RecordDataTypes.fromBytes(typeBytes);
        int compression = in.readUnsignedByte();
        int length = in.readInt();
        int uncompressedLength = in.readInt();

        return new RecordHeader(type, compression, length, uncompressedLength);
    }
}
